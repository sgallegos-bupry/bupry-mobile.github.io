package com.example.connector.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Storing complex data as JSON strings is a simple and effective approach for Room.
@Entity(tableName = "app_config")
data class AppConfig(
    @PrimaryKey val id: Int = 1,
    // A list of strings that will be joined to form the URL
    val urlPartsJson: String = "[]",
    // A map of header keys to values
    val headersJson: String = "{}",
    // Timeout in minutes
    val timeoutMinutes: Int = 1
)
