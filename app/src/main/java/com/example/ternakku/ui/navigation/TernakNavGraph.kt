package com.example.ternakku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.auth.LoginScreen
import com.example.ternakku.ui.screen.auth.RegisterScreen
import com.example.ternakku.ui.screen.detail.DetailScreen
import com.example.ternakku.ui.screen.form.FormScreen
import com.example.ternakku.ui.screen.home.HomeScreen
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.AuthViewModel

@Composable
fun TernakNavGraph(navController: NavHostController = rememberNavController()) {
    // AuthViewModel dipakai bersama oleh Login, Register, dan Home
    val authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val username by authViewModel.username.collectAsState()

    // Tunggu sampai status login terbaca dari DataStore
    if (isLoggedIn == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Sudah pernah login (token tersimpan) -> langsung ke Home
    val startDestination = remember { if (isLoggedIn == true) Routes.HOME else Routes.LOGIN }

    // Token dihapus (logout atau sesi kedaluwarsa) -> kembali ke Login
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn == false) {
            val current = navController.currentDestination?.route
            if (current != null && current != Routes.LOGIN && current != Routes.REGISTER) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                username = username,
                onAddClick = { navController.navigate(Routes.form()) },
                onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                onLogout = { authViewModel.logout() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.ARG_ID) ?: -1
            DetailScreen(
                hewanId = id,
                onBack = { navController.popBackStack() },
                onEdit = { hewanId -> navController.navigate(Routes.form(hewanId)) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument(Routes.ARG_ID) {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.ARG_ID)?.takeIf { it > 0 }
            FormScreen(
                hewanId = id,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
