package com.maletych.expensetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.CurrencyRate
import com.maletych.expensetracker.ui.components.RateRow
import com.maletych.expensetracker.ui.components.RateRowPlaceholder
import com.maletych.expensetracker.ui.viewmodel.SyncState

/** Повний список курсів НБУ з локального кешу Room. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatesScreen(
    rates: List<CurrencyRate>,
    sync: SyncState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Курси валют НБУ") },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Оновити")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (sync.isRefreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (sync.lastError != null) {
                Text(
                    "Немає з'єднання — дані з кешу" +
                        (rates.firstOrNull()?.let { " від ${it.exchangeDate}" } ?: ""),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                if (rates.isEmpty()) {
                    items(8) { RateRowPlaceholder() }
                } else {
                    items(rates, key = { it.code }) { rate ->
                        RateRow(rate)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
