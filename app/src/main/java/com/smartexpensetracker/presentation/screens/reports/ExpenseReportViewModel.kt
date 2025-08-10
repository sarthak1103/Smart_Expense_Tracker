package com.smartexpensetracker.presentation.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpensetracker.domain.usecases.GetExpenseReportUseCase
import com.smartexpensetracker.presentation.states.ExpenseReportUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * ViewModel for the Expense Report Screen.
 * Manages UI state and handles business logic for expense analytics and reporting.
 */
@HiltViewModel
class ExpenseReportViewModel @Inject constructor(
    private val getExpenseReportUseCase: GetExpenseReportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseReportUiState())
    val uiState: StateFlow<ExpenseReportUiState> = _uiState.asStateFlow()

    init {
        loadReportData()
    }

    /**
     * Updates the selected date range and reloads data
     */
    fun updateDateRange(startDate: LocalDate, endDate: LocalDate) {
        _uiState.value = _uiState.value.copy(
            selectedStartDate = startDate,
            selectedEndDate = endDate,
            isLoading = true
        )
        loadReportData()
    }

    /**
     * Sets a predefined date range (last 7 days, 30 days, etc.)
     */
    fun setPredefinedRange(days: Long) {
        val endDate = LocalDate.now()
        val startDate = endDate.minusDays(days - 1)
        updateDateRange(startDate, endDate)
    }

    /**
     * Refreshes the report data
     */
    fun refreshData() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        loadReportData()
    }

    /**
     * Simulates PDF export
     */
    fun exportToPdf() {
        _uiState.value = _uiState.value.copy(isExporting = true)
        
        viewModelScope.launch {
            try {
                // Simulate export delay
                kotlinx.coroutines.delay(2000)
                _uiState.value = _uiState.value.copy(
                    isExporting = false,
                    exportSuccess = true
                )
                
                // Clear success message after delay
                kotlinx.coroutines.delay(3000)
                _uiState.value = _uiState.value.copy(exportSuccess = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isExporting = false,
                    error = "Failed to export PDF"
                )
            }
        }
    }

    /**
     * Simulates CSV export
     */
    fun exportToCsv() {
        _uiState.value = _uiState.value.copy(isExporting = true)
        
        viewModelScope.launch {
            try {
                // Simulate export delay
                kotlinx.coroutines.delay(1500)
                _uiState.value = _uiState.value.copy(
                    isExporting = false,
                    exportSuccess = true
                )
                
                // Clear success message after delay
                kotlinx.coroutines.delay(3000)
                _uiState.value = _uiState.value.copy(exportSuccess = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isExporting = false,
                    error = "Failed to export CSV"
                )
            }
        }
    }

    /**
     * Dismisses error message
     */
    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Loads report data for the current date range
     */
    private fun loadReportData() {
        viewModelScope.launch {
            try {
                val currentState = _uiState.value
                val reportData = getExpenseReportUseCase.getReportData(
                    startDate = currentState.selectedStartDate,
                    endDate = currentState.selectedEndDate
                )

                _uiState.value = currentState.copy(
                    isLoading = false,
                    dailyTotals = reportData.dailyTotals,
                    categoryTotals = reportData.categoryTotals,
                    totalExpenses = reportData.totalAmount,
                    totalCount = reportData.totalCount,
                    averageDailySpend = reportData.averageDailySpend,
                    topCategory = reportData.topCategory,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load report data"
                )
            }
        }
    }

    /**
     * Gets the maximum amount for chart scaling
     */
    fun getMaxDailyAmount(): Double {
        return _uiState.value.dailyTotals.maxOfOrNull { it.amount } ?: 0.0
    }

    /**
     * Gets formatted date range text
     */
    fun getDateRangeText(): String {
        val state = _uiState.value
        return "${state.selectedStartDate} to ${state.selectedEndDate}"
    }
}
