package com.smartexpensetracker.presentation.states

import com.smartexpensetracker.domain.entities.ExpenseCategory

/**
 * Represents the UI state for the Expense Entry Screen
 */
data class ExpenseEntryUiState(
    val title: String = "",
    val amount: String = "",
    val selectedCategory: ExpenseCategory = ExpenseCategory.FOOD,
    val notes: String = "",
    val receiptImagePath: String? = null,
    val isLoading: Boolean = false,
    val totalSpentToday: Double = 0.0,
    val errors: ExpenseEntryErrors = ExpenseEntryErrors(),
    val showSuccessMessage: Boolean = false
)

/**
 * Represents validation errors for expense entry form
 */
data class ExpenseEntryErrors(
    val titleError: String? = null,
    val amountError: String? = null,
    val notesError: String? = null,
    val generalError: String? = null
) {
    fun hasErrors(): Boolean {
        return titleError != null || amountError != null || 
               notesError != null || generalError != null
    }
}
