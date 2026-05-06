package com.example.smartbudget.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.smartbudget.data.local.entity.ExpenseEntity
import com.example.smartbudget.ui.viewmodel.ExpenseViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    viewModel: ExpenseViewModel,
    expenseId: Long?,
    onBack: () -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    val isEdit = expenseId != null

    var existingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    // Load existing expense if editing
    LaunchedEffect(expenseId) {
        if (expenseId != null) {
            existingExpense = viewModel.getExpenseById(expenseId)
        }
    }

    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var paymentMethod by remember { mutableStateOf("Espèce") }
    var expandedCategoryDropdown by remember { mutableStateOf(false) }
    var expandedPaymentDropdown by remember { mutableStateOf(false) }

    // Pre-fill form when editing
    LaunchedEffect(existingExpense) {
        existingExpense?.let { expense ->
            amount = expense.amount.toString()
            note = expense.note
            date = expense.date
            selectedCategoryId = expense.categoryId
            paymentMethod = expense.paymentMethod
        }
    }

    // Auto-select first category
    LaunchedEffect(categories) {
        if (selectedCategoryId == null && categories.isNotEmpty()) {
            selectedCategoryId = categories.first().id
        }
    }

    // Validation state
    var amountError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

    val paymentMethods = listOf("Espèce", "Carte", "Virement")
    val selectedCategory = categories.find { it.id == selectedCategoryId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Modifier la dépense" else "Nouvelle dépense") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Amount field
            OutlinedTextField(
                value = amount,
                onValueChange = {
                    amount = it
                    amountError = null
                },
                label = { Text("Montant (MAD) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = amountError != null,
                supportingText = amountError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            )

            // Category dropdown
            ExposedDropdownMenuBox(
                expanded = expandedCategoryDropdown,
                onExpandedChange = { expandedCategoryDropdown = it }
            ) {
                OutlinedTextField(
                    value = selectedCategory?.let { "${it.icon} ${it.name}" } ?: "Sélectionner",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Catégorie *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategoryDropdown) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedCategoryDropdown,
                    onDismissRequest = { expandedCategoryDropdown = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text("${cat.icon} ${cat.name}") },
                            onClick = {
                                selectedCategoryId = cat.id
                                expandedCategoryDropdown = false
                            }
                        )
                    }
                }
            }

            // Date field
            OutlinedTextField(
                value = date,
                onValueChange = {
                    date = it
                    dateError = null
                },
                label = { Text("Date (YYYY-MM-DD) *") },
                isError = dateError != null,
                supportingText = dateError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            )

            // Payment method dropdown
            ExposedDropdownMenuBox(
                expanded = expandedPaymentDropdown,
                onExpandedChange = { expandedPaymentDropdown = it }
            ) {
                OutlinedTextField(
                    value = paymentMethod,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Méthode de paiement") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPaymentDropdown) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedPaymentDropdown,
                    onDismissRequest = { expandedPaymentDropdown = false }
                ) {
                    paymentMethods.forEach { method ->
                        DropdownMenuItem(
                            text = { Text(method) },
                            onClick = {
                                paymentMethod = method
                                expandedPaymentDropdown = false
                            }
                        )
                    }
                }
            }

            // Note field
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (facultatif)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Save button
            Button(
                onClick = {
                    // Validate
                    val parsedAmount = amount.toDoubleOrNull()
                    if (parsedAmount == null || parsedAmount <= 0) {
                        amountError = "Montant invalide (doit être > 0)"
                        return@Button
                    }
                    val parsedDate = try {
                        LocalDate.parse(date)
                        date
                    } catch (e: Exception) {
                        dateError = "Format invalide. Utilisez YYYY-MM-DD"
                        return@Button
                    }
                    val catId = selectedCategoryId ?: return@Button

                    val expense = ExpenseEntity(
                        id = existingExpense?.id ?: 0,
                        amount = parsedAmount,
                        date = parsedDate,
                        categoryId = catId,
                        note = note.trim(),
                        paymentMethod = paymentMethod,
                        createdAt = existingExpense?.createdAt ?: LocalDate.now().toString(),
                        updatedAt = LocalDate.now().toString()
                    )
                    if (isEdit) viewModel.updateExpense(expense) else viewModel.addExpense(expense)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = if (isEdit) "Enregistrer les modifications" else "Ajouter la dépense",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
        }
    }
}