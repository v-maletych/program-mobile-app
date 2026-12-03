package com.maletych.expensetracker.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Кеш офіційного курсу НБУ: 1 одиниця валюти [code] = [rate] гривень. */
@Entity(tableName = "rates")
data class RateEntity(
    @PrimaryKey val code: String,
    val name: String,
    val rate: Double,
    val exchangeDate: String,
    val cachedAt: Long
)

@Dao
interface RateDao {
    @Query("SELECT * FROM rates ORDER BY code")
    fun getAll(): Flow<List<RateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rates: List<RateEntity>)
}
