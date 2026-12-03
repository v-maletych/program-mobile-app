package com.maletych.expensetracker.data

import com.maletych.expensetracker.data.local.RateDao
import com.maletych.expensetracker.data.remote.NbuApiService
import com.maletych.expensetracker.data.remote.NbuRateDto
import com.maletych.expensetracker.data.repository.CurrencyRepository
import com.maletych.expensetracker.data.repository.SyncResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class CurrencyRepositoryTest {

    private val api = mockk<NbuApiService>()
    private val dao = mockk<RateDao>(relaxed = true) {
        every { getAll() } returns flowOf(emptyList())
    }
    private val repository = CurrencyRepository(api, dao)

    @Test
    fun `successful sync writes rates to cache`() = runTest {
        coEvery { api.getRates() } returns listOf(
            NbuRateDto(840, "Долар США", 41.5, "USD", "03.12.2026"),
            NbuRateDto(978, "Євро", 45.0, "EUR", "03.12.2026")
        )

        val result = repository.syncRates()

        assertEquals(SyncResult.Success(2), result)
        coVerify(exactly = 1) { dao.insertAll(match { it.map { r -> r.code } == listOf("USD", "EUR") }) }
    }

    @Test
    fun `no internet keeps cache untouched and returns failure`() = runTest {
        coEvery { api.getRates() } throws IOException("Unable to resolve host")

        val result = repository.syncRates()

        assertTrue(result is SyncResult.Failure)
        coVerify(exactly = 0) { dao.insertAll(any()) }
    }

    @Test
    fun `empty server response is not written to cache`() = runTest {
        coEvery { api.getRates() } returns listOf(NbuRateDto(0, null, 0.0, null, null))

        val result = repository.syncRates()

        assertTrue(result is SyncResult.Failure)
        coVerify(exactly = 0) { dao.insertAll(any()) }
    }
}
