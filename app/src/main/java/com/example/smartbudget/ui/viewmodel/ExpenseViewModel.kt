package com.example.smartbudget.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.local.AppDatabase
import com.example.smartbudget.data.local.dao.CategoryTotal
import com.example.smartbudget.data.local.entity.*
import com.example.smartbudget.data.repository.BudgetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = BudgetRepository(
        db.expenseDao(),
        db.categoryDao(),
        db.monthlyBudgetDao(),
        db.recurringExpenseDao()
    )

    // ── Month navigation ──────────────────────────────────────────────────────
    private val _currentMonth = MutableStateFlow(
        LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
    )
    val currentMonth: StateFlow<String> = _currentMonth.asStateFlow()

    // ── Expenses ──────────────────────────────────────────────────────────────
    val expenses: StateFlow<List<ExpenseEntity>> = _currentMonth
        .flatMapLatest { repository.getExpensesByMonth(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthTotal: StateFlow<Double> = _currentMonth
        .flatMapLatest { repository.getTotalByMonth(it) }
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val categoryTotals: StateFlow<List<CategoryTotal>> = _currentMonth
        .flatMapLatest { repository.getTotalByCategoryForMonth(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Previous month total (for N vs N-1 comparison) ────────────────────────
    val prevMonthTotal: StateFlow<Double> = _currentMonth
        .flatMapLatest { month ->
            val prev = LocalDate.parse("$month-01").minusMonths(1)
                .format(DateTimeFormatter.ofPattern("yyyy-MM"))
            repository.getTotalByMonth(prev)
        }
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val prevMonthCategoryTotals: StateFlow<List<CategoryTotal>> = _currentMonth
        .flatMapLatest { month ->
            val prev = LocalDate.parse("$month-01").minusMonths(1)
                .format(DateTimeFormatter.ofPattern("yyyy-MM"))
            repository.getTotalByCategoryForMonth(prev)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Categories ────────────────────────────────────────────────────────────
    val categories: StateFlow<List<CategoryEntity>> = repository.getActiveCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategories: StateFlow<List<CategoryEntity>> = repository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Filter ────────────────────────────────────────────────────────────────
    private val _filterCategoryId = MutableStateFlow<Long?>(null)
    val filterCategoryId: StateFlow<Long?> = _filterCategoryId.asStateFlow()

    val filteredExpenses: StateFlow<List<ExpenseEntity>> =
        combine(expenses, _filterCategoryId) { list, catId ->
            if (catId == null) list else list.filter { it.categoryId == catId }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Monthly Budgets ───────────────────────────────────────────────────────
    val monthlyBudgets: StateFlow<List<MonthlyBudgetEntity>> = _currentMonth
        .flatMapLatest { repository.getBudgetsForMonth(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Recurring Expenses ────────────────────────────────────────────────────
    val recurringExpenses: StateFlow<List<RecurringExpenseEntity>> =
        repository.getAllRecurring()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Navigation ────────────────────────────────────────────────────────────
    fun goToPreviousMonth() {
        _currentMonth.value = LocalDate.parse("${_currentMonth.value}-01")
            .minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"))
    }

    fun goToNextMonth() {
        _currentMonth.value = LocalDate.parse("${_currentMonth.value}-01")
            .plusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"))
    }

    fun setFilterCategory(categoryId: Long?) { _filterCategoryId.value = categoryId }

    // ── Expense CRUD ──────────────────────────────────────────────────────────
    fun addExpense(expense: ExpenseEntity) = viewModelScope.launch {
        repository.insertExpense(expense)
    }

    fun updateExpense(expense: ExpenseEntity) = viewModelScope.launch {
        repository.updateExpense(expense.copy(updatedAt = LocalDate.now().toString()))
    }

    fun deleteExpense(expense: ExpenseEntity) = viewModelScope.launch {
        repository.deleteExpense(expense)
    }

    suspend fun getExpenseById(id: Long): ExpenseEntity? =
        repository.getExpenseById(id)

    // ── Category CRUD ─────────────────────────────────────────────────────────
    fun addCategory(category: CategoryEntity) = viewModelScope.launch {
        repository.insertCategory(category)
    }

    fun updateCategory(category: CategoryEntity) = viewModelScope.launch {
        repository.updateCategory(category)
    }

    fun toggleCategory(category: CategoryEntity) = viewModelScope.launch {
        repository.updateCategory(category.copy(isActive = !category.isActive))
    }

    fun deleteCategoryIfPossible(category: CategoryEntity, onError: () -> Unit) =
        viewModelScope.launch {
            if (repository.canDeleteCategory(category.id)) repository.deleteCategory(category)
            else onError()
        }

    // ── Monthly Budget CRUD ───────────────────────────────────────────────────
    fun upsertBudget(categoryId: Long, amount: Double) = viewModelScope.launch {
        repository.upsertBudget(
            MonthlyBudgetEntity(
                month = _currentMonth.value,
                categoryId = categoryId,
                limitAmount = amount
            )
        )
    }

    fun removeBudget(categoryId: Long) = viewModelScope.launch {
        repository.deleteBudgetForCategory(_currentMonth.value, categoryId)
    }

    // ── Recurring CRUD ────────────────────────────────────────────────────────
    fun addRecurring(r: RecurringExpenseEntity) = viewModelScope.launch {
        repository.insertRecurring(r)
    }

    fun updateRecurring(r: RecurringExpenseEntity) = viewModelScope.launch {
        repository.updateRecurring(r)
    }

    fun deleteRecurring(r: RecurringExpenseEntity) = viewModelScope.launch {
        repository.deleteRecurring(r)
    }

    fun toggleRecurring(r: RecurringExpenseEntity) = viewModelScope.launch {
        repository.updateRecurring(r.copy(isActive = !r.isActive))
    }

    /** Génère les dépenses récurrentes actives pour le mois courant si elles n'existent pas déjà. */
    fun applyRecurringToCurrentMonth() = viewModelScope.launch {
        val month = _currentMonth.value
        val actives = repository.getActiveRecurring()
        val existing = repository.getExpensesByMonth(month).first()
        actives.forEach { rec ->
            val day = rec.dayOfMonth.coerceIn(1, 28)
            val date = "$month-${day.toString().padStart(2, '0')}"
            val alreadyExists = existing.any {
                it.categoryId == rec.categoryId &&
                        it.amount == rec.amount &&
                        it.date == date &&
                        it.note == rec.label
            }
            if (!alreadyExists) {
                repository.insertExpense(
                    ExpenseEntity(
                        amount = rec.amount,
                        date = date,
                        categoryId = rec.categoryId,
                        note = rec.label
                    )
                )
            }
        }
    }

    // ── Export CSV ────────────────────────────────────────────────────────────
    fun exportCsvForMonth(context: Context): String {
        val month = _currentMonth.value
        val expList = expenses.value
        val catMap = allCategories.value.associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine("Date,Montant,Devise,Catégorie,Note,Méthode")
        expList.forEach { e ->
            val cat = catMap[e.categoryId]?.name ?: "Autre"
            val note = e.note.replace(",", ";")
            sb.appendLine("${e.date},${e.amount},${e.currency},$cat,$note,${e.paymentMethod}")
        }
        return sb.toString()
    }

    /** Importe des dépenses depuis un contenu CSV (format identique à l'export). */
    fun importCsv(csvContent: String, onResult: (imported: Int, errors: Int) -> Unit) =
        viewModelScope.launch {
            val catMap = allCategories.value.associateBy { it.name }
            var imported = 0
            var errors = 0
            csvContent.lines()
                .drop(1)  // skip header
                .filter { it.isNotBlank() }
                .forEach { line ->
                    try {
                        val parts = line.split(",")
                        if (parts.size < 3) { errors++; return@forEach }
                        val date = parts[0].trim()
                        val amount = parts[1].trim().toDoubleOrNull() ?: run { errors++; return@forEach }
                        val currency = parts.getOrNull(2)?.trim() ?: "MAD"
                        val catName = parts.getOrNull(3)?.trim() ?: "Autre"
                        val note = parts.getOrNull(4)?.trim()?.replace(";", ",") ?: ""
                        val payment = parts.getOrNull(5)?.trim() ?: "Espèce"
                        // Valider la date
                        LocalDate.parse(date)
                        val categoryId = catMap[catName]?.id ?: 7L
                        repository.insertExpense(
                            ExpenseEntity(
                                amount = amount,
                                currency = currency,
                                date = date,
                                categoryId = categoryId,
                                note = note,
                                paymentMethod = payment
                            )
                        )
                        imported++
                    } catch (e: Exception) {
                        errors++
                    }
                }
            onResult(imported, errors)
        }
}