package com.smartexpensetracker.domain.usecases

import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.repository.ExpenseRepository
import javax.inject.Inject

/**
 * Use case for deleting an expense.
 */
class DeleteExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    
    /**
     * Deletes an expense
     * @param expense The expense to delete
     * @return Result indicating success or failure
     */
    suspend operator fun invoke(expense: Expense): Result<Unit> {
        // Check if expense exists
        val existingExpense = repository.getExpenseById(expense.id)
        if (existingExpense == null) {
            return Result.failure(Exception("Expense not found"))
        }
        
        // Delete the expense (soft delete)
        return repository.deleteExpense(expense)
    }
    
    /**
     * Deletes an expense by ID
     * @param expenseId The ID of the expense to delete
     * @return Result indicating success or failure
     */
    suspend fun deleteById(expenseId: String): Result<Unit> {
        val expense = repository.getExpenseById(expenseId)
        if (expense == null) {
            return Result.failure(Exception("Expense not found"))
        }
        
        return repository.deleteExpense(expense)
    }
}
