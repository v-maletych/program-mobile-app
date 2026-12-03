package com.maletych.expensetracker.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Таблиця expenses (id, amount, category, timestamp, note) + поля версії 2. */
@Entity(tableName = "expenses", indices = [Index("timestamp"), Index("category")])
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,                        // сума в UAH
    val category: String,                      // ExpenseCategory.name
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = "",
    // Додано міграцією 1 -> 2
    @ColumnInfo(defaultValue = "UAH") val currency: String = "UAH",
    val originalAmount: Double? = null
)

/** Результат агрегаційного запиту SUM(amount) GROUP BY category. */
data class CategoryTotalRow(
    val category: String,
    val total: Double
)
