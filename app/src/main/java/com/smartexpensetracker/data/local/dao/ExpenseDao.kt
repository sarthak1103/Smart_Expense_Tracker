package com.smartexpensetracker.data.local.dao

import androidx.room.*
import com.smartexpensetracker.data.local.entities.ExpenseEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for expense-related database operations.
 * Provides methods to interact with the expenses table.
 */
@Dao
interface ExpenseDao {

    /**
     * Insert a new expense into the database
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    /**
     * Update an existing expense
     */
    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    /**
     * Delete an expense from database
     */
    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    /**
     * Soft delete an expense (mark as deleted)
     */
    @Query("UPDATE expenses SET isDeleted = 1 WHERE id = :expenseId")
    suspend fun softDeleteExpense(expenseId: String)

    /**
     * Get all expenses that are not deleted, ordered by timestamp descending
     */
    @Query("SELECT * FROM expenses WHERE isDeleted = 0 ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    /**
     * Get an expense by its ID
     */
    @Query("SELECT * FROM expenses WHERE id = :expenseId AND isDeleted = 0")
    suspend fun getExpenseById(expenseId: String): ExpenseEntity?

    /**
     * Get expenses for a specific date
     */
    @Query("SELECT * FROM expenses WHERE DATE(timestamp) = :date AND isDeleted = 0 ORDER BY timestamp DESC")
    fun getExpensesByDate(date: String): Flow<List<ExpenseEntity>>

    /**
     * Get expenses within a date range
     */
    @Query("SELECT * FROM expenses WHERE DATE(timestamp) BETWEEN :startDate AND :endDate AND isDeleted = 0 ORDER BY timestamp DESC")
    fun getExpensesByDateRange(startDate: String, endDate: String): Flow<List<ExpenseEntity>>

    /**
     * Get expenses by category
     */
    @Query("SELECT * FROM expenses WHERE category = :category AND isDeleted = 0 ORDER BY timestamp DESC")
    fun getExpensesByCategory(category: String): Flow<List<ExpenseEntity>>

    /**
     * Get total amount spent on a specific date
     */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE DATE(timestamp) = :date AND isDeleted = 0")
    suspend fun getTotalAmountByDate(date: String): Double

    /**
     * Get total amount spent within a date range
     */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE DATE(timestamp) BETWEEN :startDate AND :endDate AND isDeleted = 0")
    suspend fun getTotalAmountByDateRange(startDate: String, endDate: String): Double

    /**
     * Get count of expenses for a specific date
     */
    @Query("SELECT COUNT(*) FROM expenses WHERE DATE(timestamp) = :date AND isDeleted = 0")
    suspend fun getExpenseCountByDate(date: String): Int

    /**
     * Get daily totals for a date range (for reports)
     */
    @Query("""
        SELECT DATE(timestamp) as date, 
               COALESCE(SUM(amount), 0) as total, 
               COUNT(*) as count 
        FROM expenses 
        WHERE DATE(timestamp) BETWEEN :startDate AND :endDate AND isDeleted = 0 
        GROUP BY DATE(timestamp) 
        ORDER BY DATE(timestamp) DESC
    """)
    suspend fun getDailyTotals(startDate: String, endDate: String): List<DailyTotalResult>

    /**
     * Get category-wise totals for a date range (for reports)
     */
    @Query("""
        SELECT category, 
               COALESCE(SUM(amount), 0) as total, 
               COUNT(*) as count 
        FROM expenses 
        WHERE DATE(timestamp) BETWEEN :startDate AND :endDate AND isDeleted = 0 
        GROUP BY category 
        ORDER BY total DESC
    """)
    suspend fun getCategoryTotals(startDate: String, endDate: String): List<CategoryTotalResult>

    /**
     * Search expenses by title or notes
     */
    @Query("""
        SELECT * FROM expenses 
        WHERE (title LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%') 
        AND isDeleted = 0 
        ORDER BY timestamp DESC
    """)
    fun searchExpenses(query: String): Flow<List<ExpenseEntity>>

    /**
     * Get the most recent expense
     */
    @Query("SELECT * FROM expenses WHERE isDeleted = 0 ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestExpense(): ExpenseEntity?

    /**
     * Delete all expenses (for testing/reset purposes)
     */
    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()
}

/**
 * Data class for daily total query results
 */
data class DailyTotalResult(
    val date: String,
    val total: Double,
    val count: Int
)

/**
 * Data class for category total query results
 */
data class CategoryTotalResult(
    val category: String,
    val total: Double,
    val count: Int
)
