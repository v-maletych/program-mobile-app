package com.maletych.expensetracker.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyConverterTest {

    private val rates = mapOf("USD" to 41.5, "EUR" to 45.0, "BAD" to 0.0)

    @Test
    fun `UAH is returned unchanged`() {
        assertEquals(ConversionResult.Success(100.0), CurrencyConverter.toUah(100.0, "UAH", rates))
        assertEquals(ConversionResult.Success(100.0), CurrencyConverter.fromUah(100.0, "UAH", emptyMap()))
    }

    @Test
    fun `converts foreign currency to UAH and rounds to cents`() {
        val result = CurrencyConverter.toUah(12.34, "USD", rates) as ConversionResult.Success
        assertEquals(512.11, result.value, 0.0001)
    }

    @Test
    fun `converts UAH balance to foreign currency`() {
        val result = CurrencyConverter.fromUah(900.0, "EUR", rates) as ConversionResult.Success
        assertEquals(20.0, result.value, 0.0001)
    }

    @Test
    fun `zero rate is rejected instead of dividing by zero`() {
        assertTrue(CurrencyConverter.toUah(10.0, "BAD", rates) is ConversionResult.Failure)
        assertTrue(CurrencyConverter.fromUah(10.0, "BAD", rates) is ConversionResult.Failure)
    }

    @Test
    fun `missing rate (offline without cache) fails gracefully`() {
        val result = CurrencyConverter.toUah(10.0, "USD", emptyMap())
        assertEquals(ConversionResult.Failure("Курс USD недоступний"), result)
    }

    @Test
    fun `negative and NaN amounts are rejected`() {
        assertTrue(CurrencyConverter.toUah(-1.0, "USD", rates) is ConversionResult.Failure)
        assertTrue(CurrencyConverter.toUah(Double.NaN, "USD", rates) is ConversionResult.Failure)
    }

    @Test
    fun `negative balance converts with sign preserved`() {
        val result = CurrencyConverter.fromUah(-415.0, "USD", rates) as ConversionResult.Success
        assertEquals(-10.0, result.value, 0.0001)
    }
}
