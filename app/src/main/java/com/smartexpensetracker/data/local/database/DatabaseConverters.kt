package com.smartexpensetracker.data.local.database

import androidx.room.TypeConverter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Type converters for Room database to handle custom data types.
 * These converters are used to store complex data types in SQLite.
 */
class DatabaseConverters {

    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    /**
     * Convert LocalDateTime to String for database storage
     */
    @TypeConverter
    fun fromLocalDateTime(dateTime: LocalDateTime?): String? {
        return dateTime?.format(formatter)
    }

    /**
     * Convert String back to LocalDateTime from database
     */
    @TypeConverter
    fun toLocalDateTime(dateTimeString: String?): LocalDateTime? {
        return dateTimeString?.let {
            LocalDateTime.parse(it, formatter)
        }
    }
}
