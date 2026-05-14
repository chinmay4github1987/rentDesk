package com.rentdesk.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.rentdesk.app.network.AppwriteClient
import com.rentdesk.app.ui.RentDeskNavGraph
import com.rentdesk.app.ui.theme.RentDeskTheme
import com.rentdesk.app.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import io.appwrite.services.Account
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var session: SessionManager

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Init Appwrite
        AppwriteClient.init(applicationContext)


//        CoroutineScope(Dispatchers.IO).launch {
//            try {
//                val account = Account(AppwriteClient.getClient())
//                val result = account.get()
//                android.util.Log.d("Appwrite", "✅ Connected! $result")
//            } catch (e: Exception) {
//                android.util.Log.e("Appwrite", "❌ Failed: ${e.message}")
//            }
//        }


        CoroutineScope(Dispatchers.IO).launch {
            try {
                val account = Account(AppwriteClient.getClient())

                // Create a test user to verify connection
                val user = account.create(
                    userId = io.appwrite.ID.unique(),
                    email = "test@rentdesk.app",
                    password = "Test@12345",
                    name = "Test User"
                )
                android.util.Log.d("Appwrite", "✅ Connected! User: ${user.name}")

            } catch (e: io.appwrite.exceptions.AppwriteException) {
                android.util.Log.e("Appwrite", "Code: ${e.code}")
                android.util.Log.e("Appwrite", "Message: ${e.message}")
            }
        }

        setContent {
            RentDeskTheme {
                RentDeskNavGraph(
                    brokerId   = session.getBrokerId(),
                    brokerName = session.getBrokerName()
                )
            }
        }
    }
}