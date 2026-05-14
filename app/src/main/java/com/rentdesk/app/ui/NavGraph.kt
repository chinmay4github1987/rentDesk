package com.rentdesk.app.ui

//import android.os.Build
//import androidx.annotation.RequiresApi
//import androidx.compose.runtime.Composable
//import androidx.navigation.NavType
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//import androidx.navigation.navArgument
//import com.google.gson.Gson
//import com.rentdesk.app.data.model.Tenant
//import com.rentdesk.app.ui.screens.chat.ChatScreen
//import com.rentdesk.app.ui.screens.dashboard.DashboardScreen
//import com.rentdesk.app.ui.screens.details.TenantDetailsScreen
//import com.rentdesk.app.ui.screens.email.EmailComposeScreen
//import com.rentdesk.app.ui.screens.monitor.MonitorScreen
//
//object Routes {
//
//    const val LOGIN    = "login"
//    const val REGISTER = "register"
//    const val DASHBOARD = "dashboard"
//    const val DETAIL    = "detail/{tenantJson}"
//    const val CHAT      = "chat/{tenantJson}"
//    const val EMAIL     = "email/{tenantJson}"
//    const val MONITOR   = "monitor"
//
//    fun detail(tenant: Tenant) = "detail/${Gson().toJson(tenant).encode()}"
//    fun chat(tenant: Tenant)   = "chat/${Gson().toJson(tenant).encode()}"
//    fun email(tenant: Tenant)  = "email/${Gson().toJson(tenant).encode()}"
//
//    private fun String.encode() =
//        java.net.URLEncoder.encode(this, "UTF-8")
//}
//
//@RequiresApi(Build.VERSION_CODES.O)
//@Composable
//fun RentDeskNavGraph(brokerId: String, brokerName: String) {
//    val navController = rememberNavController()
//
//    NavHost(navController = navController, startDestination = Routes.DASHBOARD) {
//
//        composable(Routes.DASHBOARD) {
//            DashboardScreen(
//                onTenantClick  = { navController.navigate(Routes.detail(it)) },
//                onMonitorClick = { navController.navigate(Routes.MONITOR) }
//            )
//        }
//
//        composable(
//            route = Routes.DETAIL,
//            arguments = listOf(navArgument("tenantJson") { type = NavType.StringType })
//        ) { backStack ->
//            val json = backStack.arguments?.getString("tenantJson")?.let {
//                java.net.URLDecoder.decode(it, "UTF-8")
//            } ?: return@composable
//            val tenant = Gson().fromJson(json, Tenant::class.java)
//            TenantDetailsScreen(
//                tenant      = tenant,
//                onBack      = { navController.popBackStack() },
//                onChatClick = { navController.navigate(Routes.chat(tenant)) },
//                onEmailClick = { navController.navigate(Routes.email(tenant)) }
//            )
//        }
//
//        composable(
//            route = Routes.CHAT,
//            arguments = listOf(navArgument("tenantJson") { type = NavType.StringType })
//        ) { backStack ->
//            val json = backStack.arguments?.getString("tenantJson")?.let {
//                java.net.URLDecoder.decode(it, "UTF-8")
//            } ?: return@composable
//            val tenant = Gson().fromJson(json, Tenant::class.java)
//            ChatScreen(
//                tenant   = tenant,
//                brokerId = brokerId,
//                onBack   = { navController.popBackStack() }
//            )
//        }
//
//        composable(
//            route = Routes.EMAIL,
//            arguments = listOf(navArgument("tenantJson") { type = NavType.StringType })
//        ) { backStack ->
//            val json = backStack.arguments?.getString("tenantJson")?.let {
//                java.net.URLDecoder.decode(it, "UTF-8")
//            } ?: return@composable
//            val tenant = Gson().fromJson(json, Tenant::class.java)
//            EmailComposeScreen(
//                tenant     = tenant,
//                brokerName = brokerName,
//                onBack     = { navController.popBackStack() }
//            )
//        }
//
//        composable(Routes.MONITOR) {
//            MonitorScreen(
//                onBack       = { navController.popBackStack() },
//                onChatClick  = { navController.navigate(Routes.chat(it)) },
//                onEmailClick = { navController.navigate(Routes.email(it)) }
//            )
//        }
//    }
//}