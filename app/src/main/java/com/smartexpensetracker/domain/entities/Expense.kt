package com.smartexpensetracker.domain.entities

import java.time.LocalDateTime
import java.util.UUID

/**
 * Domain entity representing an expense record.
 * This is the core business entity that contains all expense information.
 */
data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val notes: String? = null,
    val receiptImagePath: String? = null,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val isDeleted: Boolean = false
) {
    /**
     * Validates if the expense data is valid for saving
     */
    fun isValid(): Boolean {
        return title.isNotBlank() && amount > 0
    }

    /**
     * Returns a formatted amount string with currency symbol
     */
    fun getFormattedAmount(): String {
        return "₹${String.format("%.2f", amount)}"
    }

    /**
     * Checks if this expense has a receipt image
     */
    fun hasReceipt(): Boolean {
        return receiptImagePath?.isNotBlank() == true
    }
}
