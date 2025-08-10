package com.smartexpensetracker.presentation.states

import com.smartexpensetracker.domain.entities.ExpenseCategory
import java.time.LocalDate

/**
 * Represents the UI state for the Expense Report Screen
 */
data class ExpenseReportUiState(
    val isLoading: Boolean = false,
    val selectedStartDate: LocalDate = LocalDate.now().minusDays(6),
    val selectedEndDate: LocalDate = LocalDate.now(),
    val dailyTotals: List<DailyTotal> = emptyList(),
    val categoryTotals: List<CategoryTotal> = emptyList(),
    val totalExpenses: Double = 0.0,
    val totalCount: Int = 0,
    val averageDailySpend: Double = 0.0,
    val topCategory: ExpenseCategory? = null,
    val error: String? = null,
    val isExporting: Boolean = false,
    val exportSuccess: Boolean = false
) {
    /**
     * Gets the date range as a readable string
     */
    fun getDateRangeText(): String {
        return "${selectedStartDate} to ${selectedEndDate}"
    }

    /**
     * Gets the number of days in the selected range
     */
    fun getDaysInRange(): Long {
        return java.time.temporal.ChronoUnit.DAYS.between(selectedStartDate, selectedEndDate) + 1
    }

    /**
     * Checks if there's any data to show
     */
    fun hasData(): Boolean = dailyTotals.isNotEmpty() || categoryTotals.isNotEmpty()
}

/**
 * Represents daily spending totals for chart display
 */
data class DailyTotal(
    val date: LocalDate,
    val amount: Double,
    val count: Int
) {
    fun getFormattedAmount(): String {
        return "₹${String.format("%.2f", amount)}"
    }
}

/**
 * Represents category-wise spending totals for chart display
 */
data class CategoryTotal(
    val category: ExpenseCategory,
    val amount: Double,
    val count: Int,
    val percentage: Float
) {
    fun getFormattedAmount(): String {
        return "₹${String.format("%.2f", amount)}"
    }
    
    fun getFormattedPercentage(): String {
        return "${String.format("%.1f", percentage)}%"
    }
}
