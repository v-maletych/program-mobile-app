package com.maletych.expensetracker.viewmodel

import com.maletych.expensetracker.MainDispatcherRule
import com.maletych.expensetracker.data.repository.ExpenseRepository
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.ui.viewmodel.ExpenseViewModel
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<ExpenseRepository>(relaxed = true) {
        every { expenses } returns flowOf(emptyList())
        every { totalsByCategory(any(), any()) } returns flowOf(emptyList())
    }

    @Test
    fun `addExpense stores converted amount with original currency`() = runTest {
        val vm = ExpenseViewModel(repository)

        vm.addExpense(415.0, ExpenseCategory.SHOPPING, "Книга", "USD", 10.0)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.add(415.0, ExpenseCategory.SHOPPING, "Книга", "USD", 10.0) }
    }
}
