package com.example.smartbudget.data.repository

import com.example.smartbudget.data.local.dao.*
import com.example.smartbudget.data.local.entity.*
import kotlinx.coroutines.flow.Flow

class BudgetRepository(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
    private val monthlyBudgetDao: MonthlyBudgetDao,
    private val recurringExpenseDao: RecurringExpenseDao
) {
    // ── Expenses ─────────────────────────────────────────────────────────────
    fun getExpensesByMonth(yearMonth: String): Flow<List<ExpenseEntity>> =
        expenseDao.getExpensesByMonth(yearMonth)

    fun getTotalByMonth(yearMonth: String): Flow<Double?> =
        expenseDao.getTotalByMonth(yearMonth)

    fun getTotalByCategoryForMonth(yearMonth: String): Flow<List<CategoryTotal>> =
        expenseDao.getTotalByCategoryForMonth(yearMonth)

    suspend fun getExpenseById(id: Long): ExpenseEntity? =
        expenseDao.getExpenseById(id)

    suspend fun insertExpense(expense: ExpenseEntity) =
        expenseDao.insert(expense)

    suspend fun updateExpense(expense: ExpenseEntity) =
        expenseDao.update(expense)

    suspend fun deleteExpense(expense: ExpenseEntity) =
        expenseDao.delete(expense)

    // ── Categories ────────────────────────────────────────────────────────────
    fun getActiveCategories(): Flow<List<CategoryEntity>> =
        categoryDao.getActiveCategories()

    fun getAllCategories(): Flow<List<CategoryEntity>> =
        categoryDao.getAllCategories()

    suspend fun insertCategory(category: CategoryEntity) =
        categoryDao.insert(category)

    suspend fun updateCategory(category: CategoryEntity) =
        categoryDao.update(category)

    suspend fun canDeleteCategory(categoryId: Long): Boolean =
        expenseDao.countExpensesByCategory(categoryId) == 0

    suspend fun deleteCategory(category: CategoryEntity) =
        categoryDao.delete(category)

    // ── Monthly Budgets ───────────────────────────────────────────────────────
    fun getBudgetsForMonth(month: String): Flow<List<MonthlyBudgetEntity>> =
        monthlyBudgetDao.getBudgetsForMonth(month)

    suspend fun upsertBudget(budget: MonthlyBudgetEntity) =
        monthlyBudgetDao.insert(budget)

    suspend fun deleteBudgetForCategory(month: String, categoryId: Long) =
        monthlyBudgetDao.deleteByMonthAndCategory(month, categoryId)

    // ── Recurring Expenses ────────────────────────────────────────────────────
    fun getAllRecurring(): Flow<List<RecurringExpenseEntity>> =
        recurringExpenseDao.getAll()

    suspend fun getActiveRecurring(): List<RecurringExpenseEntity> =
        recurringExpenseDao.getActive()

    suspend fun insertRecurring(r: RecurringExpenseEntity) =
        recurringExpenseDao.insert(r)

    suspend fun updateRecurring(r: RecurringExpenseEntity) =
        recurringExpenseDao.update(r)

    suspend fun deleteRecurring(r: RecurringExpenseEntity) =
        recurringExpenseDao.delete(r)
}