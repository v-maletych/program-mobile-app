package com.maletych.expensetracker.data

import com.maletych.expensetracker.data.remote.NbuRateDto
import com.maletych.expensetracker.data.remote.toEntities
import com.maletych.expensetracker.data.remote.toEntityOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RateMapperTest {

    private fun dto(code: String? = "USD", rate: Double? = 41.5, name: String? = "Долар США") =
        NbuRateDto(840, name, rate, code, "03.12.2026")

    @Test
    fun `valid dto is mapped to entity`() {
        val entity = dto(code = " usd ").toEntityOrNull(now = 42L)!!
        assertEquals("USD", entity.code)
        assertEquals(41.5, entity.rate, 0.0)
        assertEquals("03.12.2026", entity.exchangeDate)
        assertEquals(42L, entity.cachedAt)
    }

    @Test
    fun `invalid records are skipped`() {
        assertNull(dto(code = null).toEntityOrNull())
        assertNull(dto(code = "US").toEntityOrNull())
        assertNull(dto(rate = null).toEntityOrNull())
        assertNull(dto(rate = 0.0).toEntityOrNull())
        assertNull(dto(rate = -1.0).toEntityOrNull())
    }

    @Test
    fun `missing name falls back to code`() {
        assertEquals("USD", dto(name = null).toEntityOrNull()!!.name)
    }

    @Test
    fun `list mapping drops broken items`() {
        assertEquals(1, listOf(dto(), dto(rate = 0.0)).toEntities().size)
    }
}
