package com.maletych.expensetracker.data.repository

import com.maletych.expensetracker.data.local.ExpenseDao
import com.maletych.expensetracker.data.local.ExpenseEntity
import com.maletych.expensetracker.model.CategoryTotal
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Репозиторій витрат: єдиний вхід до таблиці expenses для ViewModel. */
class ExpenseRepository(private val dao: ExpenseDao) {

    val expenses: Flow<List<Expense>> = dao.getAll().map { list -> list.map { it.toDomain() } }

    fun recent(limit: Int = 5): Flow<List<Expense>> =
        dao.getRecent(limit).map { list -> list.map { it.toDomain() } }

    fun byCategory(category: ExpenseCategory): Flow<List<Expense>> =
        dao.getByCategory(category.name).map { list -> list.map { it.toDomain() } }

    fun totalsByCategory(from: Long, to: Long): Flow<List<CategoryTotal>> =
        dao.getTotalsByCategory(from, to).map { rows ->
            rows.map { CategoryTotal(ExpenseCategory.fromName(it.category) ?: ExpenseCategory.OTHER, it.total) }
        }

    suspend fun add(
        amountUah: Double,
        category: ExpenseCategory,
        note: String,
        currency: String = "UAH",
        originalAmount: Double? = null
    ): Long = dao.insert(
        ExpenseEntity(
            amount = amountUah,
            category = category.name,
            note = note,
            currency = currency,
            originalAmount = originalAmount
        )
    )

    /** Одна сторінка історії (для Infinite Scroll). */
    suspend fun page(category: ExpenseCategory?, limit: Int, offset: Int): List<Expense> =
        dao.getPage(category?.name, limit, offset).map { it.toDomain() }

    suspend fun delete(expense: Expense) = dao.delete(expense.toEntity())
}

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    amount = amount,
    category = ExpenseCategory.fromName(category) ?: ExpenseCategory.OTHER,
    timestamp = timestamp,
    note = note,
    currency = currency,
    originalAmount = originalAmount
)

fun Expense.toEntity() = ExpenseEntity(
    id = id,
    amount = amount,
    category = category.name,
    timestamp = timestamp,
    note = note,
    currency = currency,
    originalAmount = originalAmount
)
