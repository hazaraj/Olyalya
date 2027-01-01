package com.olyalya.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.olyalya.presentation.chart.ChartScreen
import com.olyalya.presentation.chart.ChartViewModel
import com.olyalya.presentation.chart.FiftyYearChartScreen
import com.olyalya.presentation.main.MainScreen
import com.olyalya.presentation.main.MainViewModel

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    androidx.navigation.compose.NavHost(navController, startDestination = "main") {
        composable("main") {
            MainScreen(navController = navController)
        }
        composable("chart") {
            ChartScreen()
        }
        composable(
            route = "fifty_year_chart/{month}/{dayOfMonth}",
            arguments = listOf(
                androidx.navigation.navArgument("month") { type = androidx.navigation.NavType.IntType },
                androidx.navigation.navArgument("dayOfMonth") { type = androidx.navigation.NavType.IntType }
            )
        ) { backStackEntry ->
            val month = backStackEntry.arguments?.getInt("month", 1) ?: 1
            val dayOfMonth = backStackEntry.arguments?.getInt("dayOfMonth", 1) ?: 1
            FiftyYearChartScreen(month = month, dayOfMonth = dayOfMonth)
        }
    }
}