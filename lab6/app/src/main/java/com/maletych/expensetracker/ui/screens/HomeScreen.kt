package com.maletych.expensetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.AmountValidation
import com.maletych.expensetracker.model.BudgetCalculator
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.ui.components.ExpenseRow
import com.maletych.expensetracker.ui.components.RateRow
import com.maletych.expensetracker.ui.components.RateRowPlaceholder
import com.maletych.expensetracker.ui.components.formatMoney
import com.maletych.expensetracker.ui.viewmodel.HomeUiState

/** Головний екран балансу: бюджет, залишок у валютах, курси НБУ, останні витрати. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onAddExpense: () -> Unit,
    onOpenHistory: () -> Unit,
    onExpenseClick: (Expense) -> Unit,
    onRefresh: () -> Unit,
    onBudgetChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    extraActions: @Composable RowScope.() -> Unit = {}
) {
    var showBudgetDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("💰 Трекер витрат") },
                actions = {
                    extraActions()
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Оновити курси")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddExpense,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Витрата") }
            )
        }
    ) { padding ->
        when (state) {
            is HomeUiState.Loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is HomeUiState.Error -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { Text("Помилка: ${state.message}", color = MaterialTheme.colorScheme.error) }

            is HomeUiState.Success -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.isOffline) {
                    item { OfflineBanner(state.ratesDate) }
                }
                item {
                    BudgetCard(state, onEditBudget = { showBudgetDialog = true })
                }
                item {
                    Text(
                        "Курси НБУ" + (state.ratesDate?.let { " на $it" } ?: ""),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (state.rates.isEmpty()) {
                    // Кешу ще немає — показуємо Shimmer-плейсхолдери
                    items(3) { RateRowPlaceholder() }
                } else {
                    items(state.rates, key = { it.code }) { RateRow(it) }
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
                        TextButton(onClick = onOpenHistory) { Text("Усі") }
                    }
                }
                if (state.recentExpenses.isEmpty()) {
                    item { Text("Поки що немає витрат. Додайте першу!") }
                }
                items(state.recentExpenses, key = { it.id }) { expense ->
                    ExpenseRow(expense, onClick = { onExpenseClick(expense) })
                }
            }
        }
    }

    if (showBudgetDialog && state is HomeUiState.Success) {
        BudgetDialog(
            current = state.budget.budget,
            onDismiss = { showBudgetDialog = false },
            onSave = { onBudgetChange(it); showBudgetDialog = false }
        )
    }
}

@Composable
private fun OfflineBanner(ratesDate: String?) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CloudOff, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                "Офлайн-режим: показано кешовані курси" + (ratesDate?.let { " від $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun BudgetCard(state: HomeUiState.Success, onEditBudget: () -> Unit) {
    val b = state.budget
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Залишок бюджету", modifier = Modifier.weight(1f))
                IconButton(onClick = onEditBudget) {
                    Icon(Icons.Filled.Edit, contentDescription = "Змінити бюджет")
                }
            }
            Text(
                formatMoney(b.remaining),
                style = MaterialTheme.typography.displaySmall,
                color = if (b.isOverBudget) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onPrimaryContainer
            )
            val usd = state.remainingInCurrencies["USD"]
            val eur = state.remainingInCurrencies["EUR"]
            if (usd != null || eur != null) {
                Text(
                    listOfNotNull(usd?.let { "≈ ${formatMoney(it, "$")}" }, eur?.let { formatMoney(it, "€") })
                        .joinToString("  ·  "),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { b.usedFraction },
                color = if (b.isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Витрачено ${formatMoney(b.spent)} з ${formatMoney(b.budget)} · транзакцій: ${state.monthExpenseCount}",
                style = MaterialTheme.typography.bodySmall
            )
            if (b.isOverBudget) {
                Text(
                    "⚠ Бюджет перевищено!",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun BudgetDialog(current: Double, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var text by rememberSaveable { mutableStateOf(current.toLong().toString()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Місячний бюджет") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it; error = null },
                label = { Text("Ліміт, ₴") },
                isError = error != null,
                supportingText = { error?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        },
        confirmButton = {
            TextButton(onClick = {
                when (val r = BudgetCalculator.validateLimit(text)) {
                    is AmountValidation.Valid -> onSave(r.amount)
                    is AmountValidation.Invalid -> error = r.message
                }
            }) { Text("Зберегти") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}
