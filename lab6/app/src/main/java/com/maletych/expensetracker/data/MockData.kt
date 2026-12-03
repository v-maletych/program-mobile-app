package com.maletych.expensetracker.data

import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory

/** Mock-дані витрат (згенеровано AI) для попереднього перегляду та розробки UI. */
object MockData {
    private const val DAY = 24 * 60 * 60 * 1000L
    private val now = System.currentTimeMillis()

    val expenses: List<Expense> = listOf(
        Expense(1, 185.50, ExpenseCategory.FOOD, now - 2 * 60 * 60 * 1000L, "Сільпо, продукти"),
        Expense(2, 30.0, ExpenseCategory.TRANSPORT, now - 5 * 60 * 60 * 1000L, "Трамвай"),
        Expense(3, 8500.0, ExpenseCategory.HOUSING, now - 1 * DAY, "Оренда квартири"),
        Expense(4, 420.0, ExpenseCategory.ENTERTAINMENT, now - 2 * DAY, "Кіно з друзями"),
        Expense(5, 640.75, ExpenseCategory.HEALTH, now - 3 * DAY, "Аптека"),
        Expense(6, 1299.0, ExpenseCategory.SHOPPING, now - 4 * DAY, "Кросівки"),
        Expense(7, 95.0, ExpenseCategory.FOOD, now - 4 * DAY, "Кава та круасан"),
        Expense(8, 250.0, ExpenseCategory.TRANSPORT, now - 6 * DAY, "Таксі"),
        Expense(9, 1450.0, ExpenseCategory.HOUSING, now - 8 * DAY, "Комунальні послуги"),
        Expense(10, 199.0, ExpenseCategory.OTHER, now - 9 * DAY, "Підписка на хмару")
    )

    /** Історичні витрати за попередні ~2 місяці (для демонстрації пагінації). */
    val history: List<Expense> = (1..45).map { i ->
        val category = ExpenseCategory.entries[i % ExpenseCategory.entries.size]
        Expense(
            id = 100L + i,
            amount = 50.0 + (i * 37) % 900,
            category = category,
            timestamp = now - (35 + i) * DAY,
            note = "Архівний запис #$i"
        )
    }
}
