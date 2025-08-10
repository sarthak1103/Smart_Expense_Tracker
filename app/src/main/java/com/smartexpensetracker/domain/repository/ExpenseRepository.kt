package com.smartexpensetracker.domain.repository

import com.smartexpensetracker.data.local.dao.CategoryTotalResult
import com.smartexpensetracker.data.local.dao.DailyTotalResult
import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.entities.ExpenseCategory
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface for expense-related operations.
 * This defines the contract for data access without exposing implementation details.
 */
interface ExpenseRepository {

    /**
     * Insert a new expense
     */
    suspend fun insertExpense(expense: Expense): Result<Unit>

    /**
     * Update an existing expense
     */
    suspend fun updateExpense(expense: Expense): Result<Unit>

    /**
     * Delete an expense
     */
    suspend fun deleteExpense(expense: Expense): Result<Unit>

    /**
     * Get all expenses as a Flow for reactive updates
     */
    fun getAllExpenses(): Flow<List<Expense>>

    /**
     * Get an expense by its ID
     */
    suspend fun getExpenseById(expenseId: String): Expense?

    /**
     * Get expenses for a specific date
     */
    fun getExpensesByDate(date: LocalDate): Flow<List<Expense>>

    /**
     * Get expenses within a date range
     */
    fun getExpensesByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Expense>>

    /**
     * Get expenses by category
     */
    fun getExpensesByCategory(category: ExpenseCategory): Flow<List<Expense>>

    /**
     * Get total amount spent on a specific date
     */
    suspend fun getTotalAmountByDate(date: LocalDate): Double

    /**
     * Get total amount spent within a date range
     */
    suspend fun getTotalAmountByDateRange(startDate: LocalDate, endDate: LocalDate): Double

    /**
     * Get count of expenses for a specific date
     */
    suspend fun getExpenseCountByDate(date: LocalDate): Int

    /**
     * Get daily totals for reporting
     */
    suspend fun getDailyTotals(startDate: LocalDate, endDate: LocalDate): List<DailyTotalResult>

    /**
     * Get category-wise totals for reporting
     */
    suspend fun getCategoryTotals(startDate: LocalDate, endDate: LocalDate): List<CategoryTotalResult>

    /**
     * Search expenses by title or notes
     */
    fun searchExpenses(query: String): Flow<List<Expense>>

    /**
     * Get the most recent expense
     */
    suspend fun getLatestExpense(): Expense?

    /**
     * Clear all expenses (for testing/reset)
     */
    suspend fun clearAllExpenses(): Result<Unit>
}
