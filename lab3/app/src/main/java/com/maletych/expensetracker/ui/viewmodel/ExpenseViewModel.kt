package com.maletych.expensetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.maletych.expensetracker.ExpenseTrackerApp
import com.maletych.expensetracker.data.repository.ExpenseRepository
import com.maletych.expensetracker.model.CategoryTotal
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory
import com.maletych.expensetracker.model.ExpenseStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel витрат: реактивні потоки з Room перетворені на StateFlow для Compose. */
class ExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {

    val expenses: StateFlow<List<Expense>> = repository.expenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Останні 5 витрат — оновлюються автоматично після кожного insert. */
    val recentExpenses: StateFlow<List<Expense>> = repository.recent(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Агрегація за поточний місяць (SUM ... GROUP BY category у SQLite). */
    val monthlyTotals: StateFlow<List<CategoryTotal>> = repository
        .totalsByCategory(ExpenseStats.startOfMonth(), ExpenseStats.startOfNextMonth())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addExpense(amount: Double, category: ExpenseCategory, note: String) {
        viewModelScope.launch { repository.add(amount, category, note) }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { repository.delete(expense) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ExpenseTrackerApp
                ExpenseViewModel(app.container.expenseRepository)
            }
        }
    }
}
