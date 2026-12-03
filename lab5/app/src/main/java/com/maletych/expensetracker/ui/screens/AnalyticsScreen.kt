package com.maletych.expensetracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.CategoryTotal
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.ui.components.CategoryBadge
import com.maletych.expensetracker.ui.components.ExpensePieChart
import com.maletych.expensetracker.ui.components.color
import com.maletych.expensetracker.ui.components.formatMoney

/** Аналітика: розподіл витрат поточного місяця за категоріями. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    totals: List<CategoryTotal>,
    onCategoryClick: (ExpenseCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val sum = totals.sumOf { it.total }
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Аналітика за місяць") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (totals.isNotEmpty()) {
                item {
                    ExpensePieChart(totals, modifier = Modifier.fillMaxWidth())
                }
            }
            if (totals.isEmpty()) {
                item { Text("Цього місяця витрат ще немає") }
            }
            items(totals, key = { it.category.name }) { total ->
                val share = if (sum > 0) (total.total / sum).toFloat() else 0f
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCategoryClick(total.category) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryBadge(total.category)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row {
                            Text(total.category.title, modifier = Modifier.weight(1f))
                            Text(formatMoney(total.total), style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { share },
                            color = total.category.color,
                            trackColor = total.category.color.copy(alpha = 0.15f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                        Text(
                            "${(share * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
