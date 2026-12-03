package com.maletych.expensetracker.model

/** Результат валідації введеної суми. */
sealed interface AmountValidation {
    data class Valid(val amount: Double) : AmountValidation
    data class Invalid(val message: String) : AmountValidation
}

object ExpenseValidator {
    const val MAX_AMOUNT = 1_000_000.0

    /**
     * Перевіряє текст з поля суми: допускає кому або крапку як роздільник,
     * сума має бути > 0 та не більше [MAX_AMOUNT].
     */
    fun validateAmount(input: String): AmountValidation {
        val normalized = input.trim().replace(',', '.').replace(" ", "")
        if (normalized.isEmpty()) return AmountValidation.Invalid("Введіть суму")
        val value = normalized.toDoubleOrNull()
            ?: return AmountValidation.Invalid("Некоректне число")
        if (value.isNaN() || value.isInfinite()) return AmountValidation.Invalid("Некоректне число")
        if (value <= 0.0) return AmountValidation.Invalid("Сума має бути більшою за 0")
        if (value > MAX_AMOUNT) return AmountValidation.Invalid("Занадто велика сума")
        return AmountValidation.Valid(value)
    }
}
