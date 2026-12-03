package com.maletych.expensetracker.model

/** Стан місячного бюджету. */
data class BudgetStatus(
    val budget: Double,
    val spent: Double,
    val remaining: Double,
    val usedFraction: Float,
    val isOverBudget: Boolean
)

object BudgetCalculator {

    /** Рахує залишок бюджету. Від'ємні витрати не враховуються (захист від некоректних даних). */
    fun calculate(budget: Double, expenses: List<Expense>): BudgetStatus {
        val spent = expenses.filter { it.amount > 0 }.sumOf { it.amount }
        val safeBudget = budget.coerceAtLeast(0.0)
        val remaining = safeBudget - spent
        val used = if (safeBudget > 0) (spent / safeBudget).toFloat() else if (spent > 0) 1f else 0f
        return BudgetStatus(
            budget = safeBudget,
            spent = spent,
            remaining = remaining,
            usedFraction = used.coerceIn(0f, 1f),
            isOverBudget = spent > safeBudget
        )
    }

    /** Валідація нового ліміту бюджету. */
    fun validateLimit(input: String): AmountValidation = ExpenseValidator.validateAmount(input)

    /** Чи перевищить нова витрата бюджет. */
    fun wouldExceed(status: BudgetStatus, newAmount: Double): Boolean =
        status.spent + newAmount > status.budget
}
