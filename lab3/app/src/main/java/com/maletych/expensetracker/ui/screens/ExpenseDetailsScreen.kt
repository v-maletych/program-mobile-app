package com.maletych.expensetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.ui.components.CategoryBadge
import com.maletych.expensetracker.ui.components.formatDateTime
import com.maletych.expensetracker.ui.components.formatMoney

/** Детальна інформація про витрату (дані прийшли через Custom NavType). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailsScreen(expense: Expense, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Деталі витрати") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CategoryBadge(expense.category, size = 72)
            Spacer(Modifier.height(16.dp))
            Text(
                "−" + formatMoney(expense.amount),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.error
            )
            Text(expense.category.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(24.dp))
            DetailLine("Дата", formatDateTime(expense.timestamp))
            DetailLine("Нотатка", expense.note.ifBlank { "—" })
            DetailLine("ID транзакції", "#${expense.id}")
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
    HorizontalDivider()
}
