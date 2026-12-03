package com.maletych.expensetracker.model

/** Доменна модель однієї витрати (сума у гривнях). */
data class Expense(
    val id: Long,
    val amount: Double,
    val category: ExpenseCategory,
    val timestamp: Long,
    val note: String = ""
)
