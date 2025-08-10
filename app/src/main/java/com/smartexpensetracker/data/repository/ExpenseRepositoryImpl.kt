package com.smartexpensetracker.data.repository

import com.smartexpensetracker.data.local.dao.CategoryTotalResult
import com.smartexpensetracker.data.local.dao.DailyTotalResult
import com.smartexpensetracker.data.local.dao.ExpenseDao
import com.smartexpensetracker.data.local.entities.toEntity
import com.smartexpensetracker.data.local.entities.toDomainModel
import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.entities.ExpenseCategory
import com.smartexpensetracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ExpenseRepository using Room database.
 * Handles data operations and maps between domain and data layer models.
 */
@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {

    override suspend fun insertExpense(expense: Expense): Result<Unit> {
        return try {
            expenseDao.insertExpense(expense.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateExpense(expense: Expense): Result<Unit> {
        return try {
            expenseDao.updateExpense(expense.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteExpense(expense: Expense): Result<Unit> {
        return try {
            expenseDao.softDeleteExpense(expense.id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAllExpenses(): Flow<List<Expense>> {
        return expenseDao.getAllExpenses().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getExpenseById(expenseId: String): Expense? {
        return expenseDao.getExpenseById(expenseId)?.toDomainModel()
    }

    override fun getExpensesByDate(date: LocalDate): Flow<List<Expense>> {
        return expenseDao.getExpensesByDate(date.toString()).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getExpensesByDateRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<Expense>> {
        return expenseDao.getExpensesByDateRange(
            startDate.toString(),
            endDate.toString()
        ).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getExpensesByCategory(category: ExpenseCategory): Flow<List<Expense>> {
        return expenseDao.getExpensesByCategory(category.name).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getTotalAmountByDate(date: LocalDate): Double {
        return expenseDao.getTotalAmountByDate(date.toString())
    }

    override suspend fun getTotalAmountByDateRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Double {
        return expenseDao.getTotalAmountByDateRange(
            startDate.toString(),
            endDate.toString()
        )
    }

    override suspend fun getExpenseCountByDate(date: LocalDate): Int {
        return expenseDao.getExpenseCountByDate(date.toString())
    }

    override suspend fun getDailyTotals(
        startDate: LocalDate,
        endDate: LocalDate
    ): List<DailyTotalResult> {
        return expenseDao.getDailyTotals(
            startDate.toString(),
            endDate.toString()
        )
    }

    override suspend fun getCategoryTotals(
        startDate: LocalDate,
        endDate: LocalDate
    ): List<CategoryTotalResult> {
        return expenseDao.getCategoryTotals(
            startDate.toString(),
            endDate.toString()
        )
    }

    override fun searchExpenses(query: String): Flow<List<Expense>> {
        return expenseDao.searchExpenses(query).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getLatestExpense(): Expense? {
        return expenseDao.getLatestExpense()?.toDomainModel()
    }

    override suspend fun clearAllExpenses(): Result<Unit> {
        return try {
            expenseDao.deleteAllExpenses()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
