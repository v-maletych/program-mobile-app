package com.maletych.expensetracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE category = :category ORDER BY timestamp DESC")
    fun getByCategory(category: String): Flow<List<ExpenseEntity>>

    /** Останні N витрат з реактивним оновленням UI. */
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC LIMIT :limit")
    fun getRecent(limit: Int = 5): Flow<List<ExpenseEntity>>

    /**
     * Агрегація витрат за період (поточний місяць) з групуванням за категоріями.
     * Запит складено за допомогою AI: фільтр по індексованому timestamp,
     * SUM + GROUP BY виконуються на боці SQLite, а не в Kotlin.
     */
    @Query(
        """
        SELECT category, SUM(amount) AS total
        FROM expenses
        WHERE timestamp >= :from AND timestamp < :to
        GROUP BY category
        ORDER BY total DESC
        """
    )
    fun getTotalsByCategory(from: Long, to: Long): Flow<List<CategoryTotalRow>>

    /** Сторінка історії для пагінації (Infinite Scroll). */
    @Query(
        """
        SELECT * FROM expenses
        WHERE (:category IS NULL OR category = :category)
        ORDER BY timestamp DESC, id DESC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getPage(category: String?, limit: Int, offset: Int): List<ExpenseEntity>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE timestamp >= :from AND timestamp < :to")
    fun getTotalForPeriod(from: Long, to: Long): Flow<Double>
}
