package com.maletych.expensetracker.viewmodel

import com.maletych.expensetracker.MainDispatcherRule
import com.maletych.expensetracker.data.repository.ExpenseRepository
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.ui.viewmodel.HistoryViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<ExpenseRepository>()
    private val all = (1L..12L).map { Expense(it, it * 10.0, ExpenseCategory.FOOD, 0L) }

    private fun stubPages() {
        coEvery { repository.page(any(), any(), any()) } answers {
            val limit = secondArg<Int>()
            val offset = thirdArg<Int>()
            all.drop(offset).take(limit)
        }
    }

    @Test
    fun `first page is loaded on init`() = runTest {
        stubPages()
        val vm = HistoryViewModel(repository, null, pageSize = 5)
        advanceUntilIdle()

        assertEquals(5, vm.state.value.items.size)
        assertFalse(vm.state.value.endReached)
        coVerify { repository.page(null, 5, 0) }
    }

    @Test
    fun `loadNextPage appends items until end is reached`() = runTest {
        stubPages()
        val vm = HistoryViewModel(repository, ExpenseCategory.FOOD, pageSize = 5)
        advanceUntilIdle()
        vm.loadNextPage(); advanceUntilIdle()
        vm.loadNextPage(); advanceUntilIdle()

        assertEquals(12, vm.state.value.items.size)
        assertTrue(vm.state.value.endReached)
        coVerify { repository.page(ExpenseCategory.FOOD, 5, 10) }

        // Після кінця списку нових запитів немає
        vm.loadNextPage(); advanceUntilIdle()
        coVerify(exactly = 3) { repository.page(any(), any(), any()) }
    }

    @Test
    fun `duplicate load requests while loading are ignored`() = runTest {
        stubPages()
        val vm = HistoryViewModel(repository, null, pageSize = 5)
        vm.loadNextPage() // init ще виконується -> ігнорується
        advanceUntilIdle()

        assertEquals(5, vm.state.value.items.size)
        coVerify(exactly = 1) { repository.page(any(), any(), any()) }
    }

    @Test
    fun `database error is shown and can be retried`() = runTest {
        coEvery { repository.page(any(), any(), any()) } throws RuntimeException("disk I/O error")
        val vm = HistoryViewModel(repository, null, pageSize = 5)
        advanceUntilIdle()
        assertEquals("disk I/O error", vm.state.value.error)

        stubPages()
        vm.loadNextPage(); advanceUntilIdle()
        assertEquals(5, vm.state.value.items.size)
        assertEquals(null, vm.state.value.error)
    }
}
