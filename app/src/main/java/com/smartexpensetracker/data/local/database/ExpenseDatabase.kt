package com.smartexpensetracker.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.smartexpensetracker.data.local.dao.ExpenseDao
import com.smartexpensetracker.data.local.entities.ExpenseEntity

/**
 * Room database for the Smart Expense Tracker application.
 * Contains the database holder and serves as the main access point for the underlying connection.
 */
@Database(
    entities = [ExpenseEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(DatabaseConverters::class)
abstract class ExpenseDatabase : RoomDatabase() {

    /**
     * Provides access to expense-related database operations
     */
    abstract fun expenseDao(): ExpenseDao

    companion object {
        // Singleton prevents multiple instances of database opening at the same time
        @Volatile
        private var INSTANCE: ExpenseDatabase? = null

        /**
         * Gets the singleton instance of the database
         */
        fun getDatabase(context: Context): ExpenseDatabase {
            // If the INSTANCE is not null, then return it,
            // if it is, then create the database
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    "expense_database"
                )
                    .fallbackToDestructiveMigration() // For development; remove in production
                    .build()
                INSTANCE = instance
                // Return instance
                instance
            }
        }

        /**
         * For testing purposes - creates an in-memory database
         */
        fun getInMemoryDatabase(context: Context): ExpenseDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                ExpenseDatabase::class.java
            ).build()
        }
    }
}
