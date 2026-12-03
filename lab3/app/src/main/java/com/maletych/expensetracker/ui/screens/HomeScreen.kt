package com.maletych.expensetracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.CategoryTotal
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.model.ExpenseStats
import com.maletych.expensetracker.ui.components.CategoryBadge
import com.maletych.expensetracker.ui.components.ExpenseRow
import com.maletych.expensetracker.ui.components.formatMoney

/** Головний екран балансу: сума за місяць, категорії, останні витрати. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    expenses: List<Expense>,
    recentExpenses: List<Expense>,
    onAddExpense: () -> Unit,
    onOpenHistory: (ExpenseCategory?) -> Unit,
    onExpenseClick: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    val monthExpenses = ExpenseStats.thisMonth(expenses)
    val monthTotal = ExpenseStats.total(monthExpenses)
    val totals = ExpenseStats.totalsByCategory(monthExpenses)

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("💰 Трекер витрат") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddExpense,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Витрата") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                BalanceCard(monthTotal = monthTotal, count = monthExpenses.size)
            }
            if (totals.isNotEmpty()) {
                item {
                    Text(
                        "Категорії цього місяця",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(totals, key = { it.category.name }) { total ->
                            CategoryTotalChip(total) { onOpenHistory(total.category) }
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Останні витрати",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { onOpenHistory(null) }) { Text("Усі") }
                }
            }
            if (recentExpenses.isEmpty()) {
                item {
                    Text(
                        "Поки що немає витрат. Додайте першу!",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(recentExpenses, key = { it.id }) { expense ->
                ExpenseRow(expense, onClick = { onExpenseClick(expense) })
            }
        }
    }
}

@Composable
fun BalanceCard(monthTotal: Double, count: Int) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "Витрачено цього місяця",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                formatMoney(monthTotal),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                "Транзакцій: $count",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun CategoryTotalChip(total: CategoryTotal, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(12.dp)) {
            CategoryBadge(total.category, size = 32)
            Spacer(Modifier.height(6.dp))
            Text(total.category.title, style = MaterialTheme.typography.bodySmall)
            Text(formatMoney(total.total), style = MaterialTheme.typography.titleMedium)
        }
    }
}
