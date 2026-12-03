package com.maletych.expensetracker.workers

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class ReminderSchedulerTest {

    private fun at(hour: Int, minute: Int) = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 3, hour, minute, 0)
        set(Calendar.MILLISECOND, 0)
    }

    @Test
    fun `before 20_00 reminder fires the same day`() {
        assertEquals(2 * 60 * 60 * 1000L, ReminderScheduler.delayUntil(20, at(18, 0)))
    }

    @Test
    fun `after 20_00 reminder moves to next day`() {
        assertEquals(23 * 60 * 60 * 1000L, ReminderScheduler.delayUntil(20, at(21, 0)))
    }

    @Test
    fun `exactly at 20_00 schedules for tomorrow`() {
        assertEquals(24 * 60 * 60 * 1000L, ReminderScheduler.delayUntil(20, at(20, 0)))
    }
}
