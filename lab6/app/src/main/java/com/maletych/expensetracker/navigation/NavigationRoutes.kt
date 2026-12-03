package com.maletych.expensetracker.navigation

import kotlinx.serialization.Serializable

/** Екран PIN-коду (стартовий). */
@Serializable
object PinRoute

/** Головний екран балансу (вкладка «Огляд»). */
@Serializable
object HomeRoute

/** Вкладка «Аналітика». */
@Serializable
object AnalyticsRoute

/** Вкладка «Курси». */
@Serializable
object RatesRoute

/** Екран додавання витрати; категорію можна передати заздалегідь. */
@Serializable
data class AddExpenseRoute(val preselectedCategory: String? = null)

/** Історія витрат; category == null — усі категорії. */
@Serializable
data class ExpenseHistoryRoute(val category: String? = null)

/** Деталі витрати: передаємо кастомний data-клас через власний NavType. */
@Serializable
data class ExpenseDetailsRoute(val expense: ExpenseArg)

/** Серіалізований «знімок» витрати для передачі між екранами. */
@Serializable
data class ExpenseArg(
    val id: Long,
    val amount: Double,
    val category: String,
    val timestamp: Long,
    val note: String
)
