package com.maletych.expensetracker.data.repository

import com.maletych.expensetracker.data.local.RateDao
import com.maletych.expensetracker.data.local.RateEntity
import com.maletych.expensetracker.data.remote.NbuApiService
import com.maletych.expensetracker.data.remote.toEntities
import com.maletych.expensetracker.model.CurrencyRate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Результат синхронізації з мережею. */
sealed interface SyncResult {
    data class Success(val count: Int) : SyncResult
    data class Failure(val message: String) : SyncResult
}

/**
 * Offline-First репозиторій курсів валют.
 * UI читає ТІЛЬКИ з Room ([rates]); мережа лише оновлює кеш ([syncRates]).
 */
class CurrencyRepository(
    private val api: NbuApiService,
    private val dao: RateDao
) {
    /** Єдине джерело правди для UI — таблиця rates. */
    val rates: Flow<List<CurrencyRate>> = dao.getAll().map { list -> list.map { it.toDomain() } }

    /** Завантажує свіжі курси та записує їх у кеш. Без інтернету кеш лишається як є. */
    suspend fun syncRates(): SyncResult = try {
        val entities = api.getRates().toEntities()
        if (entities.isEmpty()) {
            SyncResult.Failure("Сервер повернув порожній список курсів")
        } else {
            dao.insertAll(entities)
            SyncResult.Success(entities.size)
        }
    } catch (e: Exception) {
        SyncResult.Failure(e.message ?: "Немає з'єднання з мережею")
    }
}

fun RateEntity.toDomain() = CurrencyRate(code, name, rate, exchangeDate, cachedAt)
