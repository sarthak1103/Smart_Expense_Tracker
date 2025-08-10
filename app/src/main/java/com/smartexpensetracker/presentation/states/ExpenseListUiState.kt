package com.smartexpensetracker.presentation.states

import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.entities.ExpenseCategory
import java.time.LocalDate

/**
 * Represents the UI state for the Expense List Screen
 */
data class ExpenseListUiState(
    val expenses: List<Expense> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val isLoading: Boolean = false,
    val groupBy: GroupBy = GroupBy.TIME,
    val searchQuery: String = "",
    val selectedCategory: ExpenseCategory? = null,
    val totalCount: Int = 0,
    val totalAmount: Double = 0.0,
    val error: String? = null,
    val isRefreshing: Boolean = false
) {
    /**
     * Returns filtered expenses based on current filters
     */
    fun getFilteredExpenses(): List<Expense> {
        var filtered = expenses
        
        // Apply search filter
        if (searchQuery.isNotBlank()) {
            filtered = filtered.filter { 
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.notes?.contains(searchQuery, ignoreCase = true) == true
            }
        }
        
        // Apply category filter
        selectedCategory?.let { category ->
            filtered = filtered.filter { it.category == category }
        }
        
        return when (groupBy) {
            GroupBy.TIME -> filtered.sortedByDescending { it.timestamp }
            GroupBy.CATEGORY -> filtered.sortedBy { it.category.displayName }
        }
    }

    /**
     * Returns grouped expenses based on groupBy setting
     */
    fun getGroupedExpenses(): Map<String, List<Expense>> {
        val filteredExpenses = getFilteredExpenses()
        
        return when (groupBy) {
            GroupBy.TIME -> {
                filteredExpenses.groupBy { 
                    it.timestamp.toLocalDate().toString() 
                }.toSortedMap(reverseOrder())
            }
            GroupBy.CATEGORY -> {
                filteredExpenses.groupBy { 
                    it.category.displayName 
                }.toSortedMap()
            }
        }
    }

    /**
     * Checks if the list is empty (no expenses)
     */
    fun isEmpty(): Boolean = expenses.isEmpty()
}

/**
 * Enum for grouping options
 */
enum class GroupBy(val displayName: String) {
    TIME("Time"),
    CATEGORY("Category")
}
