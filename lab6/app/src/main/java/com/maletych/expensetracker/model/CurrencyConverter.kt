package com.maletych.expensetracker.model

/** Результат конвертації. */
sealed interface ConversionResult {
    data class Success(val value: Double) : ConversionResult
    data class Failure(val reason: String) : ConversionResult
}

/** Конвертація сум між гривнею та іноземними валютами за курсом НБУ. */
object CurrencyConverter {
    const val UAH = "UAH"
    /** Валюти, які можна обрати під час введення витрати. */
    val SUPPORTED = listOf(UAH, "USD", "EUR")

    /** Сума в іноземній валюті -> гривні. */
    fun toUah(amount: Double, currency: String, rates: Map<String, Double>): ConversionResult {
        if (amount.isNaN() || amount.isInfinite()) return ConversionResult.Failure("Некоректна сума")
        if (amount < 0) return ConversionResult.Failure("Сума не може бути від'ємною")
        if (currency == UAH) return ConversionResult.Success(amount)
        val rate = rates[currency] ?: return ConversionResult.Failure("Курс $currency недоступний")
        if (rate <= 0.0 || rate.isNaN()) return ConversionResult.Failure("Некоректний курс $currency")
        return ConversionResult.Success(round2(amount * rate))
    }

    /** Гривні -> іноземна валюта (для показу балансу в USD/EUR). */
    fun fromUah(amountUah: Double, currency: String, rates: Map<String, Double>): ConversionResult {
        if (amountUah.isNaN() || amountUah.isInfinite()) return ConversionResult.Failure("Некоректна сума")
        if (currency == UAH) return ConversionResult.Success(amountUah)
        val rate = rates[currency] ?: return ConversionResult.Failure("Курс $currency недоступний")
        if (rate <= 0.0 || rate.isNaN()) return ConversionResult.Failure("Некоректний курс $currency")
        return ConversionResult.Success(round2(amountUah / rate))
    }

    fun ratesMap(rates: List<CurrencyRate>): Map<String, Double> = rates.associate { it.code to it.rate }

    private fun round2(v: Double) = Math.round(v * 100.0) / 100.0
}
