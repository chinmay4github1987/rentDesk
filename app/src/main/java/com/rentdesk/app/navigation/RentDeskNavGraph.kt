package com.rentdesk.app.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.google.gson.Gson
import com.rentdesk.app.data.model.Tenant
import com.rentdesk.app.ui.Routes
import com.rentdesk.app.ui.screens.auth.AuthViewModel
import com.rentdesk.app.ui.screens.auth.LoginScreen
import com.rentdesk.app.ui.screens.auth.RegisterScreen
import com.rentdesk.app.ui.screens.chat.ChatScreen
import com.rentdesk.app.ui.screens.dashboard.DashboardScreen
import com.rentdesk.app.ui.screens.dashboard.DashboardViewModel
import com.rentdesk.app.ui.screens.details.TenantDetailsScreen
import com.rentdesk.app.ui.screens.email.EmailComposeScreen
import com.rentdesk.app.ui.screens.monitor.MonitorScreen
import com.rentdesk.app.ui.screens.auth.LoginScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.google.gson.Gson
import com.rentdesk.app.data.model.Tenant
import com.rentdesk.app.ui.screens.auth.AuthViewModel
import com.rentdesk.app.ui.screens.auth.LoginScreen
import com.rentdesk.app.ui.screens.auth.RegisterScreen
import com.rentdesk.app.ui.screens.chat.ChatScreen
import com.rentdesk.app.ui.screens.dashboard.DashboardScreen
import com.rentdesk.app.ui.screens.dashboard.DashboardViewModel
import com.rentdesk.app.ui.screens.details.TenantDetailsScreen
import com.rentdesk.app.ui.screens.email.EmailComposeScreen
import com.rentdesk.app.ui.screens.monitor.MonitorScreen

object Routes {
    // ── Auth ──────────────────────────────────────────────
    const val LOGIN    = "login"
    const val REGISTER = "register"

    // ── Main ──────────────────────────────────────────────
    const val DASHBOARD_ROUTE = "dashboard/{brokerId}/{brokerName}"
    const val DETAIL          = "detail/{tenantJson}"
    const val CHAT            = "chat/{tenantJson}"
    const val EMAIL           = "email/{tenantJson}"
    const val MONITOR         = "monitor"

    // ── Builders ──────────────────────────────────────────
    fun dashboard(brokerId: String, brokerName: String) =
        "dashboard/${brokerId.encode()}/${brokerName.encode()}"

    fun detail(tenant: Tenant) = "detail/${Gson().toJson(tenant).encode()}"
    fun chat(tenant: Tenant)   = "chat/${Gson().toJson(tenant).encode()}"
    fun email(tenant: Tenant)  = "email/${Gson().toJson(tenant).encode()}"

    private fun String.encode() =
        java.net.URLEncoder.encode(this, "UTF-8")
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RentDeskNavGraph() {
    val navController = rememberNavController()

    // Shared AuthViewModel scoped to entire NavGraph lifetime
    val authViewModel: AuthViewModel = hiltViewModel()

    NavHost(
        navController    = navController,
        startDestination = Routes.LOGIN
    ) {

        // ── LOGIN ──────────────────────────────────────────────────────────────
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { userId, brokerName ->
                    navController.navigate(Routes.dashboard(userId, brokerName)) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                viewModel = authViewModel
            )
        }

        // ── REGISTER ───────────────────────────────────────────────────────────
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { userId, brokerName ->
                    navController.navigate(Routes.dashboard(userId, brokerName)) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() },
                viewModel = authViewModel
            )
        }

        // ── DASHBOARD ──────────────────────────────────────────────────────────
        composable(
            route = Routes.DASHBOARD_ROUTE,
            arguments = listOf(
                navArgument("brokerId")   { type = NavType.StringType },
                navArgument("brokerName") { type = NavType.StringType }
            )
        ) { backStack ->
            val brokerId   = backStack.arguments?.getString("brokerId")
                ?.let { java.net.URLDecoder.decode(it, "UTF-8") } ?: ""
            val brokerName = backStack.arguments?.getString("brokerName")
                ?.let { java.net.URLDecoder.decode(it, "UTF-8") } ?: ""

            val dashboardVm: DashboardViewModel = hiltViewModel()

            LaunchedEffect(brokerId) {
                if (brokerId.isNotBlank()) dashboardVm.setUser(brokerId)
            }

            DashboardScreen(
                brokerName     = brokerName,
                onTenantClick  = { tenant ->
                    navController.navigate(Routes.detail(tenant))
                },
                onMonitorClick = {
                    navController.navigate(Routes.MONITOR)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                viewModel = dashboardVm
            )
        }

        // ── TENANT DETAIL ──────────────────────────────────────────────────────
        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("tenantJson") { type = NavType.StringType }
            )
        ) { backStack ->
            val tenant = backStack.decodeTenant() ?: return@composable

            TenantDetailsScreen(
                tenant       = tenant,
                onBack       = { navController.popBackStack() },
                onChatClick  = { navController.navigate(Routes.chat(tenant)) },
                onEmailClick = { navController.navigate(Routes.email(tenant)) }
            )
        }

        // ── CHAT ───────────────────────────────────────────────────────────────
        composable(
            route = Routes.CHAT,
            arguments = listOf(
                navArgument("tenantJson") { type = NavType.StringType }
            )
        ) { backStack ->
            val tenant = backStack.decodeTenant() ?: return@composable

            ChatScreen(
                tenant = tenant,
                onBack = { navController.popBackStack() }
            )
        }

        // ── EMAIL ──────────────────────────────────────────────────────────────
        composable(
            route = Routes.EMAIL,
            arguments = listOf(
                navArgument("tenantJson") { type = NavType.StringType }
            )
        ) { backStack ->
            val tenant = backStack.decodeTenant() ?: return@composable

            EmailComposeScreen(
                tenant = tenant,
                onBack = { navController.popBackStack() }
            )
        }

        // ── MONITOR ────────────────────────────────────────────────────────────
        composable(Routes.MONITOR) {
            MonitorScreen(
                onBack       = { navController.popBackStack() },
                onChatClick  = { tenant ->
                    navController.navigate(Routes.chat(tenant))
                },
                onEmailClick = { tenant ->
                    navController.navigate(Routes.email(tenant))
                }
            )
        }
    }
}

// ── Extension: safely decode Tenant from NavBackStackEntry ────────────────────
private fun NavBackStackEntry.decodeTenant(): Tenant? {
    val json = arguments
        ?.getString("tenantJson")
        ?.let { java.net.URLDecoder.decode(it, "UTF-8") }
        ?: return null
    return runCatching {
        Gson().fromJson(json, Tenant::class.java)
    }.getOrNull()
}