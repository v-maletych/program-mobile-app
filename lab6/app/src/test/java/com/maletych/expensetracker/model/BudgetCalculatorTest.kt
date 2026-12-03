package com.maletych.expensetracker.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetCalculatorTest {

    private fun expense(amount: Double, id: Long = amount.toLong()) =
        Expense(id, amount, ExpenseCategory.FOOD, 0L)

    @Test
    fun `remaining is budget minus spent`() {
        val status = BudgetCalculator.calculate(1000.0, listOf(expense(200.0), expense(300.0)))
        assertEquals(500.0, status.spent, 0.001)
        assertEquals(500.0, status.remaining, 0.001)
        assertEquals(0.5f, status.usedFraction, 0.001f)
        assertFalse(status.isOverBudget)
    }

    @Test
    fun `over budget gives negative remaining and capped progress`() {
        val status = BudgetCalculator.calculate(100.0, listOf(expense(150.0)))
        assertEquals(-50.0, status.remaining, 0.001)
        assertEquals(1f, status.usedFraction, 0.001f)
        assertTrue(status.isOverBudget)
    }

    @Test
    fun `negative expenses are ignored`() {
        val status = BudgetCalculator.calculate(1000.0, listOf(expense(-500.0, 1), expense(100.0, 2)))
        assertEquals(100.0, status.spent, 0.001)
    }

    @Test
    fun `zero budget does not divide by zero`() {
        val empty = BudgetCalculator.calculate(0.0, emptyList())
        assertEquals(0f, empty.usedFraction, 0.001f)
        assertFalse(empty.isOverBudget)

        val spent = BudgetCalculator.calculate(0.0, listOf(expense(10.0)))
        assertEquals(1f, spent.usedFraction, 0.001f)
        assertTrue(spent.isOverBudget)
    }

    @Test
    fun `negative budget is treated as zero`() {
        assertEquals(0.0, BudgetCalculator.calculate(-100.0, emptyList()).budget, 0.001)
    }

    @Test
    fun `wouldExceed detects limit violation`() {
        val status = BudgetCalculator.calculate(1000.0, listOf(expense(900.0)))
        assertFalse(BudgetCalculator.wouldExceed(status, 100.0))
        assertTrue(BudgetCalculator.wouldExceed(status, 100.01))
    }

    @Test
    fun `budget limit validation reuses amount rules`() {
        assertTrue(BudgetCalculator.validateLimit("0") is AmountValidation.Invalid)
        assertTrue(BudgetCalculator.validateLimit("15000") is AmountValidation.Valid)
    }
}
