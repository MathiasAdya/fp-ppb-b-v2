package com.example.fp_ppb_b_v_xedoc.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fp_ppb_b_v_xedoc.ui.screen.LoginScreen
import com.example.fp_ppb_b_v_xedoc.ui.screen.MainScaffold
import com.example.fp_ppb_b_v_xedoc.ui.screen.PlanEditorScreen
import com.example.fp_ppb_b_v_xedoc.ui.screen.RegisterScreen
import com.example.fp_ppb_b_v_xedoc.ui.screen.WorkoutScreen
import com.example.fp_ppb_b_v_xedoc.ui.viewmodel.GymViewModel
import com.example.fp_ppb_b_v_xedoc.ui.viewmodel.GymViewModelFactory

@Composable
fun GymApp(factory: GymViewModelFactory) {
    val viewModel: GymViewModel = viewModel(factory = factory)
    val navController = rememberNavController()
    val user by viewModel.activeUser.collectAsState()
    val start = if (user == null) "login" else "main"

    NavHost(navController = navController, startDestination = start) {

        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLogin = { identity, password ->
                    viewModel.login(identity, password) {
                        navController.navigate("main") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                onRegister = { navController.navigate("register") }
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = viewModel,
                onRegister = { email, username, password, dob ->
                    viewModel.register(email, username, password, dob) {
                        navController.navigate("main") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Main scaffold hosts Home / History / Profile tabs internally
        composable("main") {
            MainScaffold(
                viewModel = viewModel,
                onAddPlan = {
                    viewModel.newPlan()
                    navController.navigate("plan/new")
                },
                onEditPlan = { planId ->
                    navController.navigate("plan/$planId")
                },
                onStartWorkout = { planId ->
                    navController.navigate("workout/$planId")
                },
                onLogout = {
                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                }
            )
        }

        composable("plan/new") {
            PlanEditorScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = "plan/{planId}",
            arguments = listOf(navArgument("planId") { type = NavType.StringType })
        ) { entry ->
            val planId = entry.arguments?.getString("planId").orEmpty()
            LaunchedEffect(planId) { viewModel.loadPlan(planId) }
            PlanEditorScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = "workout/{planId}",
            arguments = listOf(navArgument("planId") { type = NavType.StringType })
        ) { entry ->
            val planId = entry.arguments?.getString("planId").orEmpty()

            // Start/reset the session only when entering a different plan.
            // WorkoutScreen handles page 1 → page 2 internally via local state,
            // so there is no second navigation and no risk of resetting progress.
            LaunchedEffect(planId) {
                viewModel.startWorkout(planId)
            }

            WorkoutScreen(
                viewModel  = viewModel,
                onFinished = {
                    navController.navigate("main") {
                        popUpTo("main") { inclusive = true }
                    }
                }
            )
        }
    }
}
