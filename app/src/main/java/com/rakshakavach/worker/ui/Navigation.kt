package com.rakshakavach.worker.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.rakshakavach.worker.ui.screens.*
import com.rakshakavach.worker.viewmodel.MainViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object LanguageSelection : Screen("language_selection")
    object Home : Screen("home")
    object Checklist : Screen("checklist/{taskId}") {
        fun createRoute(taskId: String) = "checklist/$taskId"
    }
    object Quiz : Screen("quiz/{taskId}") {
        fun createRoute(taskId: String) = "quiz/$taskId"
    }
    object IncidentLog : Screen("incident_log")
}

@Composable
fun RakshaNavGraph(
    navController: NavHostController,
    viewModel: MainViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController)
        }
        composable(Screen.LanguageSelection.route) {
            LanguageSelectionScreen(navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController, viewModel)
        }
        composable(Screen.Checklist.route) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            ChecklistScreen(navController, viewModel, taskId)
        }
        composable(Screen.Quiz.route) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            QuizScreen(navController, viewModel, taskId)
        }
        composable(Screen.IncidentLog.route) {
            IncidentLogScreen(navController, viewModel)
        }
    }
}
