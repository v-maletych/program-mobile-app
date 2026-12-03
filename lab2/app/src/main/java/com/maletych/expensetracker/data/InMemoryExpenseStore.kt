package com.maletych.expensetracker.data

import androidx.compose.runtime.mutableStateListOf
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory

/**
 * Тимчасове сховище витрат у пам'яті (Лаб 2). Спостережуваний список Compose,
 * тому всі екрани автоматично оновлюються після додавання витрати.
 * У Лаб 3 буде замінене на Room.
 */
object InMemoryExpenseStore {
    val expenses = mutableStateListOf<Expense>().apply { addAll(MockData.expenses) }

    fun add(amount: Double, category: ExpenseCategory, note: String) {
        val nextId = (expenses.maxOfOrNull { it.id } ?: 0L) + 1
        expenses.add(0, Expense(nextId, amount, category, System.currentTimeMillis(), note))
    }
}
