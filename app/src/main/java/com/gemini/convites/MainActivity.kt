package com.gemini.convites

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gemini.convites.ui.DashboardScreen
import com.gemini.convites.ui.InvitesListScreen
import com.gemini.convites.ui.LoginScreen
import com.gemini.convites.viewmodels.AuthViewModel
import com.gemini.convites.viewmodels.InvitesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GeminiApp()
        }
    }
}

@Composable
fun GeminiApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val invitesViewModel: InvitesViewModel = viewModel()

    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0f172a)
    ) {
        if (isAuthenticated) {
            AuthenticatedApp(
                navController = navController,
                authViewModel = authViewModel,
                invitesViewModel = invitesViewModel
            )
        } else {
            LoginApp(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
fun LoginApp(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit
) {
    val isLoading by authViewModel.isLoading.collectAsState()
    val error by authViewModel.error.collectAsState()

    LoginScreen(
        onLoginSuccess = onLoginSuccess,
        onLogin = { email, password ->
            authViewModel.login(email, password)
        },
        isLoading = isLoading,
        error = error
    )
}

@Composable
fun AuthenticatedApp(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    invitesViewModel: InvitesViewModel
) {
    val stats by invitesViewModel.stats.collectAsState()
    val invites by invitesViewModel.invites.collectAsState()
    val isLoading by invitesViewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        invitesViewModel.loadStats()
        invitesViewModel.loadInvites()
    }

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            DashboardScreen(
                stats = stats,
                isLoading = isLoading,
                onRefresh = {
                    invitesViewModel.loadStats()
                },
                onNavigateToInvites = {
                    navController.navigate("invites")
                }
            )
        }

        composable("invites") {
            InvitesListScreen(
                invites = invites,
                isLoading = isLoading,
                onRefresh = {
                    invitesViewModel.loadInvites()
                },
                onCreateInvite = {
                    navController.navigate("create_invite")
                },
                onEditInvite = { invite ->
                    navController.navigate("edit_invite/${invite.id}")
                },
                onDeleteInvite = { inviteId ->
                    invitesViewModel.deleteInvite(inviteId)
                },
                onRenewInvite = { inviteId ->
                    invitesViewModel.renewInvite(inviteId)
                }
            )
        }

        composable("create_invite") {
            // Placeholder for create invite screen
        }

        composable("edit_invite/{inviteId}") { backStackEntry ->
            val inviteId = backStackEntry.arguments?.getString("inviteId")?.toIntOrNull()
            // Placeholder for edit invite screen
        }
    }
}
