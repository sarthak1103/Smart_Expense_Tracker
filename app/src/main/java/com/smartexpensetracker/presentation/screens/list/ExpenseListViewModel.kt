package com.smartexpensetracker.presentation.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.entities.ExpenseCategory
import com.smartexpensetracker.domain.usecases.DeleteExpenseUseCase
import com.smartexpensetracker.domain.usecases.GetExpensesUseCase
import com.smartexpensetracker.presentation.states.ExpenseListUiState
import com.smartexpensetracker.presentation.states.GroupBy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * ViewModel for the Expense List Screen.
 * Manages UI state and handles business logic for viewing and managing expenses.
 */
@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val getExpensesUseCase: GetExpensesUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseListUiState())
    val uiState: StateFlow<ExpenseListUiState> = _uiState.asStateFlow()

    // Internal state for managing filters and search
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _groupBy = MutableStateFlow(GroupBy.TIME)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<ExpenseCategory?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val expensesFlow = _selectedDate.flatMapLatest { date ->
        getExpensesUseCase.getExpensesByDate(date)
    }

    init {
        observeExpenses()
    }

    /**
     * Observes expenses and combines them with filters to update UI state
     */
    private fun observeExpenses() {
        viewModelScope.launch {
            combine(
                expensesFlow,
                _selectedDate,
                _groupBy,
                _searchQuery,
                _selectedCategory
            ) { expenses, date, groupBy, query, category ->
                
                val filteredExpenses = applyFilters(expenses, query, category)
                val totalAmount = filteredExpenses.sumOf { it.amount }
                val totalCount = filteredExpenses.size

                ExpenseListUiState(
                    expenses = filteredExpenses,
                    selectedDate = date,
                    groupBy = groupBy,
                    searchQuery = query,
                    selectedCategory = category,
                    totalCount = totalCount,
                    totalAmount = totalAmount,
                    isLoading = false
                )
            }.catch { exception ->
                _uiState.value = _uiState.value.copy(
                    error = exception.message ?: "An error occurred",
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    /**
     * Updates the selected date for filtering expenses
     */
    fun updateSelectedDate(date: LocalDate) {
        _selectedDate.value = date
        _uiState.value = _uiState.value.copy(selectedDate = date, isLoading = true)
    }

    /**
     * Updates the grouping preference
     */
    fun updateGroupBy(groupBy: GroupBy) {
        _groupBy.value = groupBy
    }

    /**
     * Updates the search query
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Updates the selected category filter
     */
    fun updateSelectedCategory(category: ExpenseCategory?) {
        _selectedCategory.value = category
    }

    /**
     * Clears all filters
     */
    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _groupBy.value = GroupBy.TIME
    }

    /**
     * Refreshes the expense list
     */
    fun refreshExpenses() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        // The flow will automatically refresh when we update the date
        _selectedDate.value = _selectedDate.value
    }

    /**
     * Deletes an expense
     */
    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                val result = deleteExpenseUseCase(expense)
                if (result.isFailure) {
                    _uiState.value = _uiState.value.copy(
                        error = result.exceptionOrNull()?.message ?: "Failed to delete expense"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "An error occurred while deleting expense"
                )
            }
        }
    }

    /**
     * Dismisses error message
     */
    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Applies search and category filters to the expense list
     */
    private fun applyFilters(
        expenses: List<Expense>,
        query: String,
        category: ExpenseCategory?
    ): List<Expense> {
        var filtered = expenses

        // Apply search filter
        if (query.isNotBlank()) {
            filtered = filtered.filter { expense ->
                expense.title.contains(query, ignoreCase = true) ||
                expense.notes?.contains(query, ignoreCase = true) == true
            }
        }

        // Apply category filter
        category?.let { selectedCategory ->
            filtered = filtered.filter { it.category == selectedCategory }
        }

        // Apply sorting based on groupBy
        return when (_groupBy.value) {
            GroupBy.TIME -> filtered.sortedByDescending { it.timestamp }
            GroupBy.CATEGORY -> filtered.sortedBy { it.category.displayName }
        }
    }

    /**
     * Gets grouped expenses for display
     */
    fun getGroupedExpenses(): Map<String, List<Expense>> {
        val filteredExpenses = applyFilters(
            _uiState.value.expenses,
            _uiState.value.searchQuery,
            _uiState.value.selectedCategory
        )

        return when (_uiState.value.groupBy) {
            GroupBy.TIME -> {
                filteredExpenses.groupBy { expense ->
                    expense.timestamp.toLocalDate().toString()
                }.toSortedMap(reverseOrder())
            }
            GroupBy.CATEGORY -> {
                filteredExpenses.groupBy { expense ->
                    "${expense.category.emoji} ${expense.category.displayName}"
                }.toSortedMap()
            }
        }
    }
}
