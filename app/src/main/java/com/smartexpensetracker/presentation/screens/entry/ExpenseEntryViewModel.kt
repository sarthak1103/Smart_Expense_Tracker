package com.smartexpensetracker.presentation.screens.entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.entities.ExpenseCategory
import com.smartexpensetracker.domain.usecases.AddExpenseUseCase
import com.smartexpensetracker.domain.usecases.GetTotalSpentTodayUseCase
import com.smartexpensetracker.presentation.states.ExpenseEntryErrors
import com.smartexpensetracker.presentation.states.ExpenseEntryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * ViewModel for the Expense Entry Screen.
 * Manages UI state and handles business logic for adding expenses.
 */
@HiltViewModel
class ExpenseEntryViewModel @Inject constructor(
    private val addExpenseUseCase: AddExpenseUseCase,
    private val getTotalSpentTodayUseCase: GetTotalSpentTodayUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseEntryUiState())
    val uiState: StateFlow<ExpenseEntryUiState> = _uiState.asStateFlow()

    init {
        loadTotalSpentToday()
    }

    /**
     * Updates the title field
     */
    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(
            title = title,
            errors = _uiState.value.errors.copy(titleError = null)
        )
    }

    /**
     * Updates the amount field
     */
    fun updateAmount(amount: String) {
        // Only allow valid decimal numbers
        val filteredAmount = amount.filter { it.isDigit() || it == '.' }
        _uiState.value = _uiState.value.copy(
            amount = filteredAmount,
            errors = _uiState.value.errors.copy(amountError = null)
        )
    }

    /**
     * Updates the selected category
     */
    fun updateCategory(category: ExpenseCategory) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    /**
     * Updates the notes field
     */
    fun updateNotes(notes: String) {
        _uiState.value = _uiState.value.copy(
            notes = notes,
            errors = _uiState.value.errors.copy(notesError = null)
        )
    }

    /**
     * Updates the receipt image path
     */
    fun updateReceiptImage(imagePath: String?) {
        _uiState.value = _uiState.value.copy(receiptImagePath = imagePath)
    }

    /**
     * Submits the expense after validation
     */
    fun submitExpense() {
        val currentState = _uiState.value
        
        // Clear any previous errors
        _uiState.value = currentState.copy(errors = ExpenseEntryErrors())
        
        // Validate form
        val validationErrors = validateForm(currentState)
        if (validationErrors.hasErrors()) {
            _uiState.value = currentState.copy(errors = validationErrors)
            return
        }

        // Set loading state
        _uiState.value = currentState.copy(isLoading = true)

        viewModelScope.launch {
            try {
                val expense = Expense(
                    title = currentState.title.trim(),
                    amount = currentState.amount.toDouble(),
                    category = currentState.selectedCategory,
                    notes = currentState.notes.trim().takeIf { it.isNotEmpty() },
                    receiptImagePath = currentState.receiptImagePath,
                    timestamp = LocalDateTime.now()
                )

                val result = addExpenseUseCase(expense)
                
                if (result.isSuccess) {
                    // Success - clear form and show success message
                    _uiState.value = ExpenseEntryUiState(
                        showSuccessMessage = true,
                        totalSpentToday = getTotalSpentTodayUseCase()
                    )
                    
                    // Clear success message after a delay
                    viewModelScope.launch {
                        kotlinx.coroutines.delay(2000)
                        _uiState.value = _uiState.value.copy(showSuccessMessage = false)
                    }
                } else {
                    // Error occurred
                    val errorMessage = result.exceptionOrNull()?.message ?: "Failed to add expense"
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        errors = ExpenseEntryErrors(generalError = errorMessage)
                    )
                }
            } catch (e: Exception) {
                _uiState.value = currentState.copy(
                    isLoading = false,
                    errors = ExpenseEntryErrors(generalError = "An unexpected error occurred")
                )
            }
        }
    }

    /**
     * Clears all form fields
     */
    fun clearForm() {
        _uiState.value = ExpenseEntryUiState(totalSpentToday = _uiState.value.totalSpentToday)
        loadTotalSpentToday()
    }

    /**
     * Dismisses the success message
     */
    fun dismissSuccessMessage() {
        _uiState.value = _uiState.value.copy(showSuccessMessage = false)
    }

    /**
     * Loads the total spent today
     */
    private fun loadTotalSpentToday() {
        viewModelScope.launch {
            try {
                val total = getTotalSpentTodayUseCase()
                _uiState.value = _uiState.value.copy(totalSpentToday = total)
            } catch (e: Exception) {
                // Ignore error for total spent today
            }
        }
    }

    /**
     * Validates the form fields
     */
    private fun validateForm(state: ExpenseEntryUiState): ExpenseEntryErrors {
        var titleError: String? = null
        var amountError: String? = null
        var notesError: String? = null

        // Validate title
        when {
            state.title.isBlank() -> titleError = "Title is required"
            state.title.length > 50 -> titleError = "Title cannot exceed 50 characters"
        }

        // Validate amount
        when {
            state.amount.isBlank() -> amountError = "Amount is required"
            else -> {
                try {
                    val amount = state.amount.toDouble()
                    when {
                        amount <= 0 -> amountError = "Amount must be greater than 0"
                        amount > 1000000 -> amountError = "Amount cannot exceed ₹10,00,000"
                    }
                } catch (e: NumberFormatException) {
                    amountError = "Please enter a valid amount"
                }
            }
        }

        // Validate notes
        if (state.notes.length > 100) {
            notesError = "Notes cannot exceed 100 characters"
        }

        return ExpenseEntryErrors(
            titleError = titleError,
            amountError = amountError,
            notesError = notesError
        )
    }
}
