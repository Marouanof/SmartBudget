package com.example.smartbudget.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.smartbudget.data.local.entity.CategoryEntity
import com.example.smartbudget.data.local.entity.RecurringExpenseEntity
import com.example.smartbudget.ui.viewmodel.ExpenseViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: ExpenseViewModel) {
    val context = LocalContext.current
    val allCategories by viewModel.allCategories.collectAsState()
    val recurringExpenses by viewModel.recurringExpenses.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val currentMonth by viewModel.currentMonth.collectAsState()
    val monthlyBudgets by viewModel.monthlyBudgets.collectAsState()

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showAddRecurringDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf<CategoryEntity?>(null) }
    var categoryToDelete by remember { mutableStateOf<CategoryEntity?>(null) }
    var recurringToDelete by remember { mutableStateOf<RecurringExpenseEntity?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding)
        ) {
            // ── Export / Import CSV ──────────────────────────────────────────
            item {
                Text("Export / Import", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val csv = viewModel.exportCsvForMonth(context)
                            shareOrSaveCsv(context, csv, currentMonth)
                            snackbarMessage = "CSV exporté pour $currentMonth"
                        },
                        modifier = Modifier.weight(1f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.FileDownload, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export CSV")
                    }
                    OutlinedButton(
                        onClick = {
                            // Lancer un import depuis un CSV de démonstration (en vrai : ouvrir un file picker)
                            val demoCsv = """Date,Montant,Devise,Catégorie,Note,Méthode
${currentMonth}-28,99.0,MAD,Alimentation,Import test,Carte"""
                            viewModel.importCsv(demoCsv) { imported, errors ->
                                snackbarMessage = "$imported ligne(s) importée(s), $errors erreur(s)"
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.FileUpload, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Import CSV")
                    }
                }
                Text(
                    "L'export CSV partage le fichier du mois courant. L'import ajoute les lignes CSV.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // ── Budgets par catégorie ────────────────────────────────────────
            item {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(4.dp))
                Text("Budgets mensuels ($currentMonth)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Définissez une limite de dépense par catégorie pour ce mois.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            items(categories) { cat ->
                val budget = monthlyBudgets.find { it.categoryId == cat.id }
                BudgetRow(
                    category = cat,
                    budgetAmount = budget?.limitAmount,
                    onEdit = { showBudgetDialog = cat },
                    onRemove = { viewModel.removeBudget(cat.id) }
                )
            }

            // ── Dépenses récurrentes ─────────────────────────────────────────
            item {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dépenses récurrentes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = { showAddRecurringDialog = true },
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ajouter")
                    }
                }
            }
            item {
                Button(
                    onClick = { viewModel.applyRecurringToCurrentMonth() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Générer les récurrentes pour $currentMonth")
                }
            }
            items(recurringExpenses) { rec ->
                val cat = allCategories.find { it.id == rec.categoryId }
                RecurringItem(
                    recurring = rec,
                    categoryName = cat?.name ?: "Autre",
                    categoryIcon = cat?.icon ?: "💰",
                    onToggle = { viewModel.toggleRecurring(rec) },
                    onDelete = { recurringToDelete = rec }
                )
            }

            // ── Catégories ───────────────────────────────────────────────────
            item {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Catégories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = { showAddCategoryDialog = true },
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ajouter")
                    }
                }
                Text(
                    "Une catégorie ayant des dépenses ne peut pas être supprimée.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            errorMessage?.let { msg ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Text(msg, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
            items(allCategories, key = { it.id }) { category ->
                CategorySettingsItem(
                    category = category,
                    onToggle = { viewModel.toggleCategory(category) },
                    onDelete = { categoryToDelete = category }
                )
            }
        }
    }

    // Dialogs
    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { name, icon, color ->
                viewModel.addCategory(CategoryEntity(name = name, icon = icon, color = color))
                showAddCategoryDialog = false
            }
        )
    }

    if (showAddRecurringDialog) {
        AddRecurringDialog(
            categories = categories,
            onDismiss = { showAddRecurringDialog = false },
            onConfirm = { label, amount, catId, day ->
                viewModel.addRecurring(
                    RecurringExpenseEntity(label = label, amount = amount, categoryId = catId, dayOfMonth = day)
                )
                showAddRecurringDialog = false
            }
        )
    }

    showBudgetDialog?.let { cat ->
        val current = monthlyBudgets.find { it.categoryId == cat.id }
        BudgetEditDialog(
            category = cat,
            currentAmount = current?.limitAmount,
            onDismiss = { showBudgetDialog = null },
            onConfirm = { amount ->
                viewModel.upsertBudget(cat.id, amount)
                showBudgetDialog = null
            }
        )
    }

    categoryToDelete?.let { cat ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Supprimer ${cat.name} ?") },
            text = { Text("Impossible si des dépenses utilisent cette catégorie.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCategoryIfPossible(cat) {
                        errorMessage = "Impossible : des dépenses utilisent « ${cat.name} »"
                    }
                    categoryToDelete = null
                }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { categoryToDelete = null }) { Text("Annuler") } }
        )
    }

    recurringToDelete?.let { rec ->
        AlertDialog(
            onDismissRequest = { recurringToDelete = null },
            title = { Text("Supprimer « ${rec.label} » ?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteRecurring(rec)
                    recurringToDelete = null
                }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { recurringToDelete = null }) { Text("Annuler") } }
        )
    }
}

// ── Composables locaux ──────────────────────────────────────────────────────

@Composable
fun BudgetRow(
    category: CategoryEntity,
    budgetAmount: Double?,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(category.icon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(category.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Text(
                        if (budgetAmount != null) "%.0f MAD".format(budgetAmount) else "Aucun budget",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (budgetAmount != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
            }
            Row {
                TextButton(onClick = onEdit) { Text("Définir", color = MaterialTheme.colorScheme.primary) }
                if (budgetAmount != null) {
                    TextButton(onClick = onRemove) {
                        Text("Retirer", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun RecurringItem(
    recurring: RecurringExpenseEntity,
    categoryName: String,
    categoryIcon: String,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(categoryIcon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(recurring.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Text(
                        "%.2f MAD — le %d — %s".format(recurring.amount, recurring.dayOfMonth, categoryName),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
            Switch(
                checked = recurring.isActive,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun CategorySettingsItem(
    category: CategoryEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(category.icon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Text(category.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = category.isActive,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("💰") }
    var color by remember { mutableStateOf("#607D8B") }
    var nameError by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouvelle catégorie") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it; nameError = false },
                    label = { Text("Nom *") }, isError = nameError,
                    supportingText = if (nameError) ({ Text("Requis") }) else null,
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = icon, onValueChange = { icon = it },
                    label = { Text("Icône (emoji)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = color, onValueChange = { color = it },
                    label = { Text("Couleur hex (ex: #E91E63)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) { nameError = true; return@TextButton }
                onConfirm(name.trim(), icon.ifEmpty { "💰" }, color.ifEmpty { "#607D8B" })
            }) { Text("Ajouter") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecurringDialog(
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Long, Int) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedCatId by remember { mutableStateOf(categories.firstOrNull()?.id ?: 1L) }
    var day by remember { mutableStateOf("1") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dépense récurrente") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = label, onValueChange = { label = it },
                    label = { Text("Libellé *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it },
                    label = { Text("Montant (MAD) *") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = day, onValueChange = { day = it },
                    label = { Text("Jour du mois (1-28)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth())
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    val selCat = categories.find { it.id == selectedCatId }
                    OutlinedTextField(
                        value = selCat?.let { "${it.icon} ${it.name}" } ?: "",
                        onValueChange = {}, readOnly = true,
                        label = { Text("Catégorie") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text("${cat.icon} ${cat.name}") },
                                onClick = { selectedCatId = cat.id; expanded = false }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val a = amount.toDoubleOrNull() ?: return@TextButton
                val d = day.toIntOrNull()?.coerceIn(1, 28) ?: 1
                if (label.isBlank()) return@TextButton
                onConfirm(label.trim(), a, selectedCatId, d)
            }) { Text("Ajouter") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetEditDialog(
    category: CategoryEntity,
    currentAmount: Double?,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var amount by remember { mutableStateOf(currentAmount?.toString() ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Budget — ${category.name}") },
        text = {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Limite mensuelle (MAD)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val a = amount.toDoubleOrNull() ?: return@TextButton
                if (a > 0) onConfirm(a)
            }) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

// ── Utilitaire export CSV ──────────────────────────────────────────────────
fun shareOrSaveCsv(context: Context, csv: String, month: String) {
    try {
        val file = File(context.cacheDir, "smartbudget_$month.csv")
        file.writeText(csv)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Exporter CSV"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
