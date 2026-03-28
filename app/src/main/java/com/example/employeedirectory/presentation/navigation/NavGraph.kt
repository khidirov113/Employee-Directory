package com.example.employeedirectory.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.employeedirectory.presentation.screens.auth.AuthScreen
import com.example.employeedirectory.presentation.screens.employee.employeebyid.EmployeeProfileScreen
import com.example.employeedirectory.presentation.screens.employee.employeelist.EmployeeScreen

@Composable
fun NavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screens.AuthScreen.route
    ) {
        composable(
            Screens.AuthScreen.route
        ) {
            AuthScreen(
                onClick = {
                    navController.navigate(Screens.EmployeeScreenList.route) {
                        popUpTo(Screens.AuthScreen.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable(
            Screens.EmployeeScreenList.route
        ) {
            EmployeeScreen(
                onLogout = {
                    navController.navigate(Screens.AuthScreen.route) {
                        popUpTo(Screens.EmployeeScreenList.route) {
                            inclusive = true
                        }
                    }
                },
                onClickCard = { emplId ->
                    navController.navigate(Screens.EmployeeProfile.createRoute(emplId))
                }
            )
        }

        composable(
            Screens.EmployeeProfile.route
        ) { backStackEntry ->
            val employeeId = backStackEntry.arguments?.getString("employeeId") ?: ""
            EmployeeProfileScreen(
                employeeId = employeeId,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

sealed class Screens(val route: String) {
    data object AuthScreen : Screens("auth_screen")
    data object EmployeeScreenList : Screens("employee_screen")

    data object EmployeeProfile : Screens("employee_profile/{employeeId}") {
        fun createRoute(employeeId: String) = "employee_profile/$employeeId"
    }

}