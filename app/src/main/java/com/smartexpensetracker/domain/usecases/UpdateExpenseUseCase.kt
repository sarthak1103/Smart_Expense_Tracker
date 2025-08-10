package com.smartexpensetracker.domain.usecases

import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject

/**
 * Use case for updating an existing expense.
 */
class UpdateExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    
    /**
     * Updates an existing expense after validation
     * @param expense The expense to update
     * @return Result indicating success or failure
     */
    suspend operator fun invoke(expense: Expense): Result<Unit> {
        // Validate expense data
        val validationResult = validateExpense(expense)
        if (validationResult.isFailure) {
            return validationResult
        }
        
        // Check if expense exists
        val existingExpense = repository.getExpenseById(expense.id)
        if (existingExpense == null) {
            return Result.failure(Exception("Expense not found"))
        }
        
        // Update the expense
        return repository.updateExpense(expense)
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
}
