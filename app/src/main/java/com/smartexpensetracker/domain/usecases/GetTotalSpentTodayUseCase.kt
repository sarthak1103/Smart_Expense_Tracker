package com.smartexpensetracker.domain.usecases

import com.smartexpensetracker.domain.repository.ExpenseRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * Use case for getting the total amount spent today.
 * Used primarily in the expense entry screen to show real-time spending.
 */
class GetTotalSpentTodayUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    
    /**
     * Gets the total amount spent today
     * @param date The date to calculate total for (defaults to today)
     * @return Total amount spent as Double
     */
    suspend operator fun invoke(date: LocalDate = LocalDate.now()): Double {
        return try {
            repository.getTotalAmountByDate(date)
        } catch (e: Exception) {
            0.0 // Return 0 if there's an error
        }
    }
    
    /**
     * Gets the total count of expenses for today
     */
    suspend fun getTotalCountToday(date: LocalDate = LocalDate.now()): Int {
        return try {
            repository.getExpenseCountByDate(date)
        } catch (e: Exception) {
            0 // Return 0 if there's an error
        }
    }
}
