package com.maletych.expensetracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.maletych.expensetracker.ExpenseTrackerApp
import com.maletych.expensetracker.data.repository.ExpenseRepository
import com.maletych.expensetracker.model.Expense
import com.maletych.expensetracker.model.ExpenseCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val items: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null
)

/**
 * Пагінація історії витрат (Infinite Scroll, згенеровано AI):
 * дані підвантажуються сторінками по [pageSize] під час прокрутки.
 */
class HistoryViewModel(
    private val repository: ExpenseRepository,
    val category: ExpenseCategory?,
    private val pageSize: Int = PAGE_SIZE
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryUiState())
    val state: StateFlow<HistoryUiState> = _state.asStateFlow()

    init {
        loadNextPage()
    }

    fun loadNextPage() {
        val current = _state.value
        if (current.isLoading || current.endReached) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val page = repository.page(category, pageSize, current.items.size)
                _state.update {
                    it.copy(
                        items = it.items + page,
                        isLoading = false,
                        endReached = page.size < pageSize
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Помилка завантаження") }
            }
        }
    }

    companion object {
        const val PAGE_SIZE = 15

        fun factory(category: ExpenseCategory?): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ExpenseTrackerApp
                HistoryViewModel(app.container.expenseRepository, category)
            }
        }
    }
}
