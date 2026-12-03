package com.maletych.expensetracker.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseValidatorTest {

    private fun valid(input: String) = ExpenseValidator.validateAmount(input) as AmountValidation.Valid

    @Test
    fun `accepts dot and comma as decimal separator`() {
        assertEquals(125.5, valid("125.5").amount, 0.0001)
        assertEquals(125.5, valid("125,5").amount, 0.0001)
        assertEquals(1000.0, valid(" 1 000 ").amount, 0.0001)
    }

    @Test
    fun `rejects zero and negative amounts`() {
        assertTrue(ExpenseValidator.validateAmount("0") is AmountValidation.Invalid)
        assertTrue(ExpenseValidator.validateAmount("0,00") is AmountValidation.Invalid)
        assertTrue(ExpenseValidator.validateAmount("-50") is AmountValidation.Invalid)
    }

    @Test
    fun `rejects empty and non numeric input`() {
        assertEquals(AmountValidation.Invalid("Введіть суму"), ExpenseValidator.validateAmount("   "))
        assertTrue(ExpenseValidator.validateAmount("abc") is AmountValidation.Invalid)
        assertTrue(ExpenseValidator.validateAmount("1.2.3") is AmountValidation.Invalid)
        assertTrue(ExpenseValidator.validateAmount("NaN") is AmountValidation.Invalid)
    }

    @Test
    fun `rejects amount above maximum`() {
        assertTrue(ExpenseValidator.validateAmount("1000000.01") is AmountValidation.Invalid)
        assertTrue(ExpenseValidator.validateAmount("1000000") is AmountValidation.Valid)
    }
}
