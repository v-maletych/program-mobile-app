package com.maletych.expensetracker.model

/**
 * Доменна модель однієї витрати.
 * [amount] — сума у гривнях (UAH), за якою рахується баланс;
 * [currency] / [originalAmount] — валюта та сума, введені користувачем.
 */
data class Expense(
    val id: Long,
    val amount: Double,
    val category: ExpenseCategory,
    val timestamp: Long,
    val note: String = "",
    val currency: String = "UAH",
    val originalAmount: Double? = null
)
