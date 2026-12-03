package com.maletych.expensetracker.data.security

/** Абстракція сховища місячного бюджету (легко замокати в тестах). */
interface BudgetStore {
    fun getMonthlyBudget(): Double
    fun saveMonthlyBudget(amount: Double)
}
