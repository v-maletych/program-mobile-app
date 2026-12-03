package com.maletych.expensetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.maletych.expensetracker.ExpenseTrackerApp
import com.maletych.expensetracker.data.repository.CurrencyRepository
import com.maletych.expensetracker.data.repository.ExpenseRepository
import com.maletych.expensetracker.data.repository.SyncResult
import com.maletych.expensetracker.data.security.BudgetStore
import com.maletych.expensetracker.model.BudgetCalculator
import com.maletych.expensetracker.model.BudgetStatus
import com.maletych.expensetracker.model.ConversionResult
import com.maletych.expensetracker.model.CurrencyConverter
import com.maletych.expensetracker.model.CurrencyRate
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseStats
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** Стан мережевої синхронізації курсів. */
data class SyncState(
    val isRefreshing: Boolean = false,
    val lastError: String? = null
)

/** UiState головного екрана (Unidirectional Data Flow). */
sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Success(
        val budget: BudgetStatus,
        val monthExpenseCount: Int,
        val recentExpenses: List<Expense>,
        val rates: List<CurrencyRate>,
        /** Залишок бюджету, перерахований у валюти за кешованим курсом (працює офлайн). */
        val remainingInCurrencies: Map<String, Double>,
        val isOffline: Boolean,
        val isRefreshing: Boolean
    ) : HomeUiState {
        val ratesDate: String? get() = rates.firstOrNull()?.exchangeDate
    }

    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(
    private val expenseRepository: ExpenseRepository,
    private val currencyRepository: CurrencyRepository,
    private val budgetStore: BudgetStore
) : ViewModel() {

    private val budget = MutableStateFlow(budgetStore.getMonthlyBudget())
    private val syncState = MutableStateFlow(SyncState())

    /** Усі курси з кешу Room — для вкладки «Курси». */
    val rates: StateFlow<List<CurrencyRate>> = currencyRepository.rates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val sync: StateFlow<SyncState> = syncState

    val uiState: StateFlow<HomeUiState> = combine(
        expenseRepository.expenses,
        expenseRepository.recent(5),
        currencyRepository.rates,
        budget,
        syncState
    ) { expenses, recent, rates, budgetLimit, sync ->
        buildState(expenses, recent, rates, budgetLimit, sync)
    }
        .catch { e -> emit(HomeUiState.Error(e.message ?: "Помилка читання даних")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading
        )

    init {
        refreshRates()
    }

    /** Фонова синхронізація курсів: мережа -> Room -> (Flow) -> UI. */
    fun refreshRates() {
        if (syncState.value.isRefreshing) return
        viewModelScope.launch {
            syncState.value = syncState.value.copy(isRefreshing = true)
            val result = currencyRepository.syncRates()
            syncState.value = SyncState(
                isRefreshing = false,
                lastError = (result as? SyncResult.Failure)?.message
            )
        }
    }

    fun setMonthlyBudget(amount: Double) {
        budgetStore.saveMonthlyBudget(amount)
        budget.value = amount
    }

    private fun buildState(
        expenses: List<Expense>,
        recent: List<Expense>,
        rates: List<CurrencyRate>,
        budgetLimit: Double,
        sync: SyncState
    ): HomeUiState {
        val month = ExpenseStats.thisMonth(expenses)
        val status = BudgetCalculator.calculate(budgetLimit, month)
        val rateMap = CurrencyConverter.ratesMap(rates)
        val converted = listOf("USD", "EUR").mapNotNull { code ->
            (CurrencyConverter.fromUah(status.remaining, code, rateMap) as? ConversionResult.Success)
                ?.let { code to it.value }
        }.toMap()
        val featured = listOf("USD", "EUR", "PLN", "GBP")
        return HomeUiState.Success(
            budget = status,
            monthExpenseCount = month.size,
            recentExpenses = recent,
            rates = rates.filter { it.code in featured }.sortedBy { featured.indexOf(it.code) },
            remainingInCurrencies = converted,
            isOffline = sync.lastError != null,
            isRefreshing = sync.isRefreshing
        )
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ExpenseTrackerApp).container
                HomeViewModel(
                    container.expenseRepository,
                    container.currencyRepository,
                    container.secureStorage
                )
            }
        }
    }
}
