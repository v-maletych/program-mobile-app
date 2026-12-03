package com.maletych.expensetracker.model

import java.util.Calendar

/** Сума витрат по одній категорії. */
data class CategoryTotal(val category: ExpenseCategory, val total: Double)

object ExpenseStats {

    fun total(expenses: List<Expense>): Double = expenses.sumOf { it.amount }

    /** Групування витрат за категоріями, від найбільшої суми до найменшої. */
    fun totalsByCategory(expenses: List<Expense>): List<CategoryTotal> =
        expenses.groupBy { it.category }
            .map { (category, items) -> CategoryTotal(category, items.sumOf { it.amount }) }
            .sortedByDescending { it.total }

    /** Початок поточного місяця (мілісекунди). */
    fun startOfMonth(now: Long = System.currentTimeMillis()): Long =
        Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    /** Початок наступного місяця (мілісекунди). */
    fun startOfNextMonth(now: Long = System.currentTimeMillis()): Long =
        Calendar.getInstance().apply {
            timeInMillis = startOfMonth(now)
            add(Calendar.MONTH, 1)
        }.timeInMillis

    fun thisMonth(expenses: List<Expense>, now: Long = System.currentTimeMillis()): List<Expense> {
        val start = startOfMonth(now)
        return expenses.filter { it.timestamp >= start }
    }
}
