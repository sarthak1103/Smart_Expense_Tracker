package com.smartexpensetracker.domain.usecases

import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.entities.ExpenseCategory
import com.smartexpensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

/**
 * Use case for retrieving expenses with various filtering options.
 */
class GetExpensesUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    
    /**
     * Gets all expenses
     */
    fun getAllExpenses(): Flow<List<Expense>> {
        return repository.getAllExpenses()
    }
    
    /**
     * Gets expenses for a specific date
     */
    fun getExpensesByDate(date: LocalDate): Flow<List<Expense>> {
        return repository.getExpensesByDate(date)
    }
    
    /**
     * Gets expenses within a date range
     */
    fun getExpensesByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Expense>> {
        return repository.getExpensesByDateRange(startDate, endDate)
    }
    
    /**
     * Gets expenses by category
     */
    fun getExpensesByCategory(category: ExpenseCategory): Flow<List<Expense>> {
        return repository.getExpensesByCategory(category)
    }
    
    /**
     * Searches expenses by query string
     */
    fun searchExpenses(query: String): Flow<List<Expense>> {
        return if (query.isBlank()) {
            repository.getAllExpenses()
        } else {
            repository.searchExpenses(query.trim())
        }
    }
    
    /**
     * Gets an expense by its ID
     */
    suspend fun getExpenseById(expenseId: String): Expense? {
        return repository.getExpenseById(expenseId)
    }
}
