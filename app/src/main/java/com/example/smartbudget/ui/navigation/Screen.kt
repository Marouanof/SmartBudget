package com.example.smartbudget.ui.navigation

sealed class Screen(val route: String) {
    object Expenses : Screen("expenses")
    object Stats : Screen("stats")
    object Settings : Screen("settings")
    object AddExpense : Screen("add_expense")
    object EditExpense : Screen("edit_expense/{expenseId}") {
        fun createRoute(expenseId: Long) = "edit_expense/$expenseId"
    }
}