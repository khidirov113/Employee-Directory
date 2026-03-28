package com.example.employeedirectory.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.employeedirectory.presentation.screens.auth.AuthScreen
import com.example.employeedirectory.presentation.screens.employee.employeebyid.EmployeeProfileScreen
import com.example.employeedirectory.presentation.screens.employee.employeelist.EmployeesScreen

@Composable
fun NavGraph(
    navController: NavHostController
) {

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
            EmployeesScreen(
                onLogout = {
                    navController.navigate(Screens.AuthScreen.route)
                },
                onClickCard = {
                    navController.navigate(Screens.EmployeeProfile.createRoute(it))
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