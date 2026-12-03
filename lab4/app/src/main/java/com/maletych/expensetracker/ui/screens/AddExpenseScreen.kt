package com.maletych.expensetracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.AmountValidation
import com.maletych.expensetracker.model.ConversionResult
import com.maletych.expensetracker.model.CurrencyConverter
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.model.ExpenseValidator
import com.maletych.expensetracker.ui.components.color
import com.maletych.expensetracker.ui.components.icon

/** Екран додавання витрати. Після валідації викликає [onSave] і повертається назад. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddExpenseScreen(
    preselectedCategory: ExpenseCategory?,
    rates: Map<String, Double>,
    onSave: (amountUah: Double, category: ExpenseCategory, note: String, currency: String, originalAmount: Double?) -> Unit,
    onBack: () -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable {
        mutableStateOf(preselectedCategory ?: ExpenseCategory.FOOD)
    }
    var note by rememberSaveable { mutableStateOf("") }
    var amountError by rememberSaveable { mutableStateOf<String?>(null) }
    var currency by rememberSaveable { mutableStateOf(CurrencyConverter.UAH) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Нова витрата") },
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { it.isDigit() || it == '.' || it == ',' }
                    amountError = null
                },
                label = { Text("Сума, $currency") },
                placeholder = { Text("0,00") },
                isError = amountError != null,
                supportingText = { amountError?.let { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                textStyle = MaterialTheme.typography.headlineSmall,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Вибір валюти: іноземна сума перераховується в UAH за кешованим курсом НБУ
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                CurrencyConverter.SUPPORTED.forEachIndexed { index, code ->
                    SegmentedButton(
                        selected = currency == code,
                        onClick = { currency = code; amountError = null },
                        shape = SegmentedButtonDefaults.itemShape(index, CurrencyConverter.SUPPORTED.size)
                    ) { Text(code) }
                }
            }
            if (currency != CurrencyConverter.UAH) {
                Text(
                    rates[currency]?.let { "Курс НБУ: 1 $currency = ${"%.2f".format(it)} ₴" }
                        ?: "Курс $currency ще не завантажено",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(top = 4.dp)
                )
            }

            Text(
                "Категорія",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(vertical = 8.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExpenseCategory.entries.forEach { category ->
                    FilterChip(
                        selected = category == selectedCategory,
                        onClick = { selectedCategory = category },
                        label = { Text(category.title) },
                        leadingIcon = {
                            Icon(
                                category.icon,
                                contentDescription = null,
                                tint = category.color,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Нотатка (необов'язково)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    when (val result = ExpenseValidator.validateAmount(amountText)) {
                        is AmountValidation.Invalid -> amountError = result.message
                        is AmountValidation.Valid ->
                            when (val uah = CurrencyConverter.toUah(result.amount, currency, rates)) {
                                is ConversionResult.Failure -> amountError = uah.reason
                                is ConversionResult.Success -> onSave(
                                    uah.value,
                                    selectedCategory,
                                    note.trim(),
                                    currency,
                                    if (currency == CurrencyConverter.UAH) null else result.amount
                                )
                            }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Зберегти витрату", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
