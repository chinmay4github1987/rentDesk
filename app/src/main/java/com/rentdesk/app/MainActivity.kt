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