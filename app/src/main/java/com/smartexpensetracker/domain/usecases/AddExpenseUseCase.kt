package com.smartexpensetracker.domain.usecases

import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject

/**
 * Use case for adding a new expense.
 * Handles validation and business logic for expense creation.
 */
class AddExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    
    /**
     * Adds a new expense after validation
     * @param expense The expense to add
     * @return Result indicating success or failure with error message
     */
    suspend operator fun invoke(expense: Expense): Result<Unit> {
        // Validate expense data
        val validationResult = validateExpense(expense)
        if (validationResult.isFailure) {
            return validationResult
        }
        
        // Check for potential duplicate
        val duplicateCheck = checkForDuplicate(expense)
        if (duplicateCheck.isFailure) {
            return duplicateCheck
        }
        
        // Add the expense
        return repository.insertExpense(expense)
    }
    
    /**
     * Validates the expense data
     */
    private fun validateExpense(expense: Expense): Result<Unit> {
        when {
            expense.title.isBlank() -> {
                return Result.failure(Exception("Title cannot be empty"))
            }
            expense.title.length > 50 -> {
                return Result.failure(Exception("Title cannot exceed 50 characters"))
            }
            expense.amount <= 0 -> {
                return Result.failure(Exception("Amount must be greater than 0"))
            }
            expense.amount > 1000000 -> {
                return Result.failure(Exception("Amount cannot exceed ₹10,00,000"))
            }
            expense.notes != null && expense.notes.length > 100 -> {
                return Result.failure(Exception("Notes cannot exceed 100 characters"))
            }
        }
        return Result.success(Unit)
    }
    
    /**
     * Checks for potential duplicate expenses (same title, amount, and category within last hour)
     */
    private suspend fun checkForDuplicate(expense: Expense): Result<Unit> {
        try {
            val latestExpense = repository.getLatestExpense()
            latestExpense?.let { latest ->
                val timeDiff = java.time.Duration.between(latest.timestamp, expense.timestamp)
                val isSimilar = latest.title == expense.title && 
                               latest.amount == expense.amount && 
                               latest.category == expense.category &&
                               timeDiff.toMinutes() < 60
                
                if (isSimilar) {
                    return Result.failure(Exception("Similar expense was added recently. Are you sure you want to add this duplicate?"))
                }
            }
            return Result.success(Unit)
        } catch (e: Exception) {
            // If duplicate check fails, don't block the insertion
            return Result.success(Unit)
        }
    }
}
