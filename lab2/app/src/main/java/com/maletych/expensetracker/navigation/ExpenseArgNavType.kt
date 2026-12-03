package com.maletych.expensetracker.navigation

import android.net.Uri
import android.os.Bundle
import androidx.navigation.NavType
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Custom NavType (згенеровано AI): дозволяє передавати [ExpenseArg]
 * як аргумент Type-Safe маршруту. Об'єкт серіалізується в JSON-рядок.
 */
val ExpenseArgNavType = object : NavType<ExpenseArg>(isNullableAllowed = false) {
    override fun get(bundle: Bundle, key: String): ExpenseArg? =
        bundle.getString(key)?.let { Json.decodeFromString<ExpenseArg>(it) }

    override fun put(bundle: Bundle, key: String, value: ExpenseArg) {
        bundle.putString(key, Json.encodeToString(value))
    }

    override fun parseValue(value: String): ExpenseArg =
        Json.decodeFromString(Uri.decode(value))

    override fun serializeAsValue(value: ExpenseArg): String =
        Uri.encode(Json.encodeToString(value))
}

fun Expense.toArg() = ExpenseArg(id, amount, category.name, timestamp, note)

fun ExpenseArg.toExpense() = Expense(
    id = id,
    amount = amount,
    category = ExpenseCategory.fromName(category) ?: ExpenseCategory.OTHER,
    timestamp = timestamp,
    note = note
)
