package com.maletych.expensetracker.model

/** Фінансові категорії витрат. */
enum class ExpenseCategory(val title: String) {
    FOOD("Їжа"),
    TRANSPORT("Транспорт"),
    HOUSING("Житло"),
    ENTERTAINMENT("Розваги"),
    HEALTH("Здоров'я"),
    SHOPPING("Покупки"),
    OTHER("Інше");

    companion object {
        fun fromName(name: String?): ExpenseCategory? =
            entries.firstOrNull { it.name == name }
    }
}
