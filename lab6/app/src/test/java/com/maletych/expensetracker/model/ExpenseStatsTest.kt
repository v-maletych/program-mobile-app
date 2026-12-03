package com.maletych.expensetracker.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class ExpenseStatsTest {

    @Test
    fun `totals are grouped by category and sorted descending`() {
        val expenses = listOf(
            Expense(1, 100.0, ExpenseCategory.FOOD, 0),
            Expense(2, 50.0, ExpenseCategory.FOOD, 0),
            Expense(3, 400.0, ExpenseCategory.HOUSING, 0)
        )
        val totals = ExpenseStats.totalsByCategory(expenses)
        assertEquals(listOf(ExpenseCategory.HOUSING, ExpenseCategory.FOOD), totals.map { it.category })
        assertEquals(150.0, totals[1].total, 0.001)
    }

    @Test
    fun `thisMonth filters out previous month`() {
        val now = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 15, 12, 0) }.timeInMillis
        val prev = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 30, 23, 59) }.timeInMillis
        val list = listOf(Expense(1, 10.0, ExpenseCategory.OTHER, now), Expense(2, 20.0, ExpenseCategory.OTHER, prev))
        assertEquals(listOf(1L), ExpenseStats.thisMonth(list, now).map { it.id })
    }
}
