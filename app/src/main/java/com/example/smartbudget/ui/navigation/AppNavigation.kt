package com.example.smartbudget.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.smartbudget.ui.screens.ExpenseFormScreen
import com.example.smartbudget.ui.screens.ExpensesScreen
import com.example.smartbudget.ui.screens.SettingsScreen
import com.example.smartbudget.ui.screens.StatsScreen
import com.example.smartbudget.ui.viewmodel.ExpenseViewModel

data class BottomNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val screen: Screen
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: ExpenseViewModel = viewModel()

    val bottomItems = listOf(
        BottomNavItem("Dépenses", Icons.Default.List, Screen.Expenses),
        BottomNavItem("Stats", Icons.Default.BarChart, Screen.Stats),
        BottomNavItem("Paramètres", Icons.Default.Settings, Screen.Settings)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.route in listOf(
        Screen.Expenses.route, Screen.Stats.route, Screen.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier.shadow(16.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Expenses.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() + scaleIn(initialScale = 0.95f) },
            exitTransition = { fadeOut() + scaleOut(targetScale = 1.05f) },
            popEnterTransition = { fadeIn() + scaleIn(initialScale = 1.05f) },
            popExitTransition = { fadeOut() + scaleOut(targetScale = 0.95f) }
        ) {
            composable(Screen.Expenses.route) {
                ExpensesScreen(
                    viewModel = viewModel,
                    onAddExpense = { navController.navigate(Screen.AddExpense.route) },
                    onEditExpense = { id -> navController.navigate(Screen.EditExpense.createRoute(id)) }
                )
            }
            composable(Screen.Stats.route) {
                StatsScreen(viewModel = viewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
            composable(Screen.AddExpense.route) {
                ExpenseFormScreen(
                    viewModel = viewModel,
                    expenseId = null,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.EditExpense.route,
                arguments = listOf(navArgument("expenseId") { type = NavType.LongType })
            ) { backStackEntry ->
                val expenseId = backStackEntry.arguments?.getLong("expenseId")
                ExpenseFormScreen(
                    viewModel = viewModel,
                    expenseId = expenseId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}