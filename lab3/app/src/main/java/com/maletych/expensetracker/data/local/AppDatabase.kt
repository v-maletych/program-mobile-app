package com.maletych.expensetracker.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.maletych.expensetracker.data.MockData

@Database(entities = [ExpenseEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Міграція 1 -> 2 (згенеровано AI): додаємо валюту та оригінальну суму.
         * NOT NULL колонка обов'язково з DEFAULT, інакше SQLite не додасть її
         * до таблиці з наявними рядками.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN currency TEXT NOT NULL DEFAULT 'UAH'")
                db.execSQL("ALTER TABLE expenses ADD COLUMN originalAmount REAL")
            }
        }

        /** Демо-дані при першому створенні БД, щоб застосунок не був порожнім. */
        private val seedCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                MockData.expenses.forEach { e ->
                    val values = ContentValues().apply {
                        put("amount", e.amount)
                        put("category", e.category.name)
                        put("timestamp", e.timestamp)
                        put("note", e.note)
                        put("currency", "UAH")
                    }
                    db.insert("expenses", SQLiteDatabase.CONFLICT_REPLACE, values)
                }
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expense_tracker.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(seedCallback)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
