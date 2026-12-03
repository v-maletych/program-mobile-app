package com.maletych.expensetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.model.ExpenseStats
import com.maletych.expensetracker.ui.components.ExpenseRow
import com.maletych.expensetracker.ui.components.formatMoney

/** Історія витрат з необов'язковим фільтром за категорією. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseHistoryScreen(
    category: ExpenseCategory?,
    expenses: List<Expense>,
    onExpenseClick: (Expense) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category?.let { "Історія: ${it.title}" } ?: "Історія витрат") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item {
                Text(
                    "Разом: ${formatMoney(ExpenseStats.total(expenses))} · ${expenses.size} шт.",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(expenses, key = { it.id }) { expense ->
                ExpenseRow(expense, onClick = { onExpenseClick(expense) })
                HorizontalDivider()
            }
        }
    }
}
