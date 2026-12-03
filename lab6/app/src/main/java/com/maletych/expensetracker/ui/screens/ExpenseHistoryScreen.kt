package com.maletych.expensetracker.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.ui.components.ExpenseRow
import com.maletych.expensetracker.ui.viewmodel.HistoryUiState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

/** Історія витрат з Infinite Scroll та необов'язковим фільтром за категорією. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseHistoryScreen(
    category: ExpenseCategory?,
    state: HistoryUiState,
    onLoadMore: () -> Unit,
    onExpenseClick: (Expense) -> Unit,
    onBack: () -> Unit
) {
    val listState = rememberLazyListState()

    // Коли до кінця списку лишається <= 3 елементи — просимо наступну сторінку.
    // У ключ входить кількість елементів: після підвантаження сторінки умова
    // перевіряється заново, навіть якщо ми досі «біля кінця».
    LaunchedEffect(listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            (last >= info.totalItemsCount - 3) to info.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (nearEnd, _) -> nearEnd }
            .collect { onLoadMore() }
    }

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
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .animateContentSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item {
                Text(
                    "Завантажено записів: ${state.items.size}" +
                        if (state.endReached) " (усі)" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            itemsIndexed(state.items, key = { _, e -> e.id }) { _, expense ->
                ExpenseRow(
                    expense,
                    modifier = Modifier.animateItem(),
                    onClick = { onExpenseClick(expense) }
                )
                HorizontalDivider()
            }
            if (state.isLoading) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }
                }
            }
            state.error?.let { msg ->
                item {
                    TextButton(onClick = onLoadMore) { Text("Помилка: $msg. Повторити") }
                }
            }
        }
    }
}
