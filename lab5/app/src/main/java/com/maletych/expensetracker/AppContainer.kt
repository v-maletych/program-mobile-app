package com.maletych.expensetracker

import android.content.Context
import com.maletych.expensetracker.data.local.AppDatabase
import com.maletych.expensetracker.data.remote.NetworkClient
import com.maletych.expensetracker.data.repository.CurrencyRepository
import com.maletych.expensetracker.data.repository.ExpenseRepository
import com.maletych.expensetracker.data.security.SecureStorage

/** Простий ручний DI-контейнер застосунку. */
class AppContainer(context: Context) {
    private val database = AppDatabase.getInstance(context)
    val secureStorage = SecureStorage(context)
    val expenseRepository = ExpenseRepository(database.expenseDao())
    val currencyRepository = CurrencyRepository(NetworkClient.api, database.rateDao())
}
