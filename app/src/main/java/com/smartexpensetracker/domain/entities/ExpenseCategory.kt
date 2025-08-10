package com.smartexpensetracker.domain.entities

/**
 * Represents the different categories of expenses that can be tracked.
 * These categories help users organize and analyze their spending patterns.
 */
enum class ExpenseCategory(
    val displayName: String,
    val emoji: String
) {
    STAFF("Staff", "👥"),
    TRAVEL("Travel", "🚗"),
    FOOD("Food", "🍽️"),
    UTILITY("Utility", "⚡")
}
