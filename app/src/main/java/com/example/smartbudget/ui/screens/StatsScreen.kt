package com.example.smartbudget.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbudget.data.local.entity.CategoryEntity
import com.example.smartbudget.ui.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatsScreen(viewModel: ExpenseViewModel) {
    val currentMonth by viewModel.currentMonth.collectAsState()
    val monthTotal by viewModel.monthTotal.collectAsState()
    val prevMonthTotal by viewModel.prevMonthTotal.collectAsState()
    val categoryTotals by viewModel.categoryTotals.collectAsState()
    val prevCategoryTotals by viewModel.prevMonthCategoryTotals.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val monthlyBudgets by viewModel.monthlyBudgets.collectAsState()

    val monthLabel = remember(currentMonth) {
        val d = LocalDate.parse("$currentMonth-01")
        d.month.getDisplayName(TextStyle.FULL, Locale.FRENCH).replaceFirstChar { it.uppercase() } + " ${d.year}"
    }
    val prevMonthLabel = remember(currentMonth) {
        LocalDate.parse("$currentMonth-01").minusMonths(1)
            .month.getDisplayName(TextStyle.SHORT, Locale.FRENCH).replaceFirstChar { it.uppercase() }
    }

    val diff = monthTotal - prevMonthTotal
    val diffPct = if (prevMonthTotal > 0) (diff / prevMonthTotal * 100) else 0.0

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.goToPreviousMonth() }) {
                    Icon(Icons.Default.ArrowBackIosNew, null)
                }
                Text(monthLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = { viewModel.goToNextMonth() }) {
                    Icon(Icons.Default.ArrowForwardIos, null)
                }
            }
        }

        // Total card + comparaison N vs N-1
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Total dépensé", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "%.2f MAD".format(monthTotal),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (prevMonthTotal > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(8.dp))
                        val arrowIcon = when {
                            diff > 0 -> Icons.Default.ArrowUpward
                            diff < 0 -> Icons.Default.ArrowDownward
                            else     -> Icons.Default.Remove
                        }
                        val arrowColor = when {
                            diff > 0 -> MaterialTheme.colorScheme.error
                            diff < 0 -> Color(0xFF2E7D32)
                            else     -> MaterialTheme.colorScheme.outline
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(arrowIcon, null, modifier = Modifier.size(16.dp), tint = arrowColor)
                            Text(
                                "%+.0f MAD (%.0f%%) vs %s".format(diff, diffPct, prevMonthLabel),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        if (categoryTotals.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aucune donnée ce mois", color = MaterialTheme.colorScheme.outline)
                }
            }
        } else {
            item {
                Text(
                    "Répartition par catégorie",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(categoryTotals) { catTotal ->
                val category = categories.find { it.id == catTotal.categoryId }
                val percentage = if (monthTotal > 0) (catTotal.total / monthTotal * 100).toFloat() else 0f
                val budget = monthlyBudgets.find { it.categoryId == catTotal.categoryId }
                val prevTotal = prevCategoryTotals.find { it.categoryId == catTotal.categoryId }?.total
                CategoryStatRow(
                    category = category,
                    total = catTotal.total,
                    percentage = percentage,
                    budgetLimit = budget?.limitAmount,
                    prevTotal = prevTotal
                )
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("🏆 Top catégorie", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                val top = categoryTotals.firstOrNull()
                val topCat = categories.find { it.id == top?.categoryId }
                if (top != null && topCat != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(topCat.icon, fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(topCat.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                            Text(
                                "%.2f MAD".format(top.total),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryStatRow(
    category: CategoryEntity?,
    total: Double,
    percentage: Float,
    budgetLimit: Double?,
    prevTotal: Double?
) {
    val catColor = remember(category?.color) {
        try { Color(android.graphics.Color.parseColor(category?.color ?: "#607D8B")) }
        catch (e: Exception) { Color.Gray }
    }
    val overBudget = budgetLimit != null && total > budgetLimit

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = if (overBudget)
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        else CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(catColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(category?.icon ?: "💰", fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(category?.name ?: "Autre", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        if (budgetLimit != null) {
                            Text(
                                if (overBudget) "⚠ Dépassé : %.0f MAD".format(budgetLimit)
                                else "Budget : %.0f MAD".format(budgetLimit),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (overBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("%.2f MAD".format(total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("%.1f%%".format(percentage), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                    if (prevTotal != null && prevTotal > 0) {
                        val delta = total - prevTotal
                        val (arrow, color) = if (delta >= 0)
                            "▲ %+.0f".format(delta) to MaterialTheme.colorScheme.error
                        else
                            "▼ %.0f".format(-delta) to Color(0xFF2E7D32)
                        Text(arrow, style = MaterialTheme.typography.labelSmall, color = color)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier.fillMaxWidth().height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = (percentage / 100f).coerceIn(0f, 1f))
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (overBudget) MaterialTheme.colorScheme.error else catColor)
                )
            }
        }
    }
}