package com.maletych.expensetracker.viewmodel

import com.maletych.expensetracker.MainDispatcherRule
import com.maletych.expensetracker.data.repository.CurrencyRepository
import com.maletych.expensetracker.data.repository.ExpenseRepository
import com.maletych.expensetracker.data.repository.SyncResult
import com.maletych.expensetracker.data.security.BudgetStore
import com.maletych.expensetracker.model.CurrencyRate
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.ui.viewmodel.HomeUiState
import com.maletych.expensetracker.ui.viewmodel.HomeViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val now = System.currentTimeMillis()
    private val expenses = listOf(
        Expense(1, 600.0, ExpenseCategory.FOOD, now),
        Expense(2, 400.0, ExpenseCategory.TRANSPORT, now)
    )
    private val rates = listOf(
        CurrencyRate("USD", "Долар США", 40.0, "03.12.2026", now),
        CurrencyRate("EUR", "Євро", 50.0, "03.12.2026", now)
    )

    private val expenseRepository = mockk<ExpenseRepository> {
        every { this@mockk.expenses } returns flowOf(this@HomeViewModelTest.expenses)
        every { recent(5) } returns flowOf(this@HomeViewModelTest.expenses)
    }
    private val currencyRepository = mockk<CurrencyRepository>()
    private val budgetStore = mockk<BudgetStore>(relaxed = true) {
        every { getMonthlyBudget() } returns 5000.0
    }

    private fun createViewModel(sync: SyncResult = SyncResult.Success(2)): HomeViewModel {
        every { currencyRepository.rates } returns MutableStateFlow(rates)
        coEvery { currencyRepository.syncRates() } returns sync
        return HomeViewModel(expenseRepository, currencyRepository, budgetStore)
    }

    @Test
    fun `initial state is Loading`() {
        val vm = createViewModel()
        assertEquals(HomeUiState.Loading, vm.uiState.value)
    }

    @Test
    fun `emits Success with budget remaining converted to currencies`() = runTest {
        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value as HomeUiState.Success
        assertEquals(1000.0, state.budget.spent, 0.001)
        assertEquals(4000.0, state.budget.remaining, 0.001)
        assertEquals(100.0, state.remainingInCurrencies["USD"]!!, 0.001)
        assertEquals(80.0, state.remainingInCurrencies["EUR"]!!, 0.001)
        assertFalse(state.isOffline)
        coVerify(exactly = 1) { currencyRepository.syncRates() }
    }

    @Test
    fun `network failure marks state offline but keeps cached data`() = runTest {
        val vm = createViewModel(sync = SyncResult.Failure("No internet"))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        val state = vm.uiState.value as HomeUiState.Success
        assertTrue(state.isOffline)
        assertEquals(2, state.rates.size)
        assertEquals("03.12.2026", state.ratesDate)
    }

    @Test
    fun `setMonthlyBudget persists value and recalculates state`() = runTest {
        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        vm.setMonthlyBudget(800.0)
        advanceUntilIdle()

        verify { budgetStore.saveMonthlyBudget(800.0) }
        val state = vm.uiState.value as HomeUiState.Success
        assertTrue(state.budget.isOverBudget)
        assertEquals(-200.0, state.budget.remaining, 0.001)
    }

    @Test
    fun `repository error is exposed as Error state`() = runTest {
        every { expenseRepository.expenses } returns kotlinx.coroutines.flow.flow { throw IllegalStateException("DB corrupted") }
        val vm = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(HomeUiState.Error("DB corrupted"), vm.uiState.value)
    }
}
