package com.smartexpensetracker.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.smartexpensetracker.domain.entities.Expense
import com.smartexpensetracker.domain.entities.ExpenseCategory
import java.time.LocalDateTime

/**
 * Room entity for storing expense data in the local database.
 * This is the data layer representation of an expense.
 */
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val amount: Double,
    val category: String, // Store as string for Room compatibility
    val notes: String?,
    val receiptImagePath: String?,
    val timestamp: String, // Store as ISO string for Room compatibility
    val isDeleted: Boolean = false
)

/**
 * Extension functions to convert between domain and data layer models
 */
fun ExpenseEntity.toDomainModel(): Expense {
    return Expense(
        id = id,
        title = title,
        amount = amount,
        category = ExpenseCategory.valueOf(category),
        notes = notes,
        receiptImagePath = receiptImagePath,
        timestamp = LocalDateTime.parse(timestamp),
        isDeleted = isDeleted
    )
}

fun Expense.toEntity(): ExpenseEntity {
    return ExpenseEntity(
        id = id,
        title = title,
        amount = amount,
        category = category.name,
        notes = notes,
        receiptImagePath = receiptImagePath,
        timestamp = timestamp.toString(),
        isDeleted = isDeleted
    )
}
