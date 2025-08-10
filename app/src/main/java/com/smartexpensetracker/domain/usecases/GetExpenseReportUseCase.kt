package com.smartexpensetracker.domain.usecases

import com.smartexpensetracker.data.local.dao.CategoryTotalResult
import com.smartexpensetracker.data.local.dao.DailyTotalResult
import com.smartexpensetracker.domain.entities.ExpenseCategory
import com.smartexpensetracker.domain.repository.ExpenseRepository
import com.smartexpensetracker.presentation.states.CategoryTotal
import com.smartexpensetracker.presentation.states.DailyTotal
import java.time.LocalDate
import javax.inject.Inject

/**
 * Use case for generating expense reports and analytics.
 */
class GetExpenseReportUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    
    /**
     * Gets daily totals for the specified date range
     */
    suspend fun getDailyTotals(
        startDate: LocalDate,
        endDate: LocalDate
    ): List<DailyTotal> {
        return try {
            val results = repository.getDailyTotals(startDate, endDate)
            results.map { result ->
                DailyTotal(
                    date = LocalDate.parse(result.date),
                    amount = result.total,
                    count = result.count
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Gets category-wise totals for the specified date range
     */
    suspend fun getCategoryTotals(
        startDate: LocalDate,
        endDate: LocalDate
    ): List<CategoryTotal> {
        return try {
            val results = repository.getCategoryTotals(startDate, endDate)
            val totalAmount = results.sumOf { it.total }
            
            results.map { result ->
                CategoryTotal(
                    category = ExpenseCategory.valueOf(result.category),
                    amount = result.total,
                    count = result.count,
                    percentage = if (totalAmount > 0) {
                        ((result.total / totalAmount) * 100).toFloat()
                    } else 0f
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Gets comprehensive report data for the specified date range
     */
    suspend fun getReportData(
        startDate: LocalDate,
        endDate: LocalDate
    ): ReportData {
        return try {
            val dailyTotals = getDailyTotals(startDate, endDate)
            val categoryTotals = getCategoryTotals(startDate, endDate)
            
            val totalAmount = repository.getTotalAmountByDateRange(startDate, endDate)
            val totalCount = dailyTotals.sumOf { it.count }
            val daysInRange = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1
            val averageDailySpend = if (daysInRange > 0) totalAmount / daysInRange else 0.0
            val topCategory = categoryTotals.maxByOrNull { it.amount }?.category
            
            ReportData(
                dailyTotals = dailyTotals,
                categoryTotals = categoryTotals,
                totalAmount = totalAmount,
                totalCount = totalCount,
                averageDailySpend = averageDailySpend,
                topCategory = topCategory
            )
        } catch (e: Exception) {
            ReportData()
        }
    }
}

/**
 * Data class containing comprehensive report information
 */
data class ReportData(
    val dailyTotals: List<DailyTotal> = emptyList(),
    val categoryTotals: List<CategoryTotal> = emptyList(),
    val totalAmount: Double = 0.0,
    val totalCount: Int = 0,
    val averageDailySpend: Double = 0.0,
    val topCategory: ExpenseCategory? = null
)
