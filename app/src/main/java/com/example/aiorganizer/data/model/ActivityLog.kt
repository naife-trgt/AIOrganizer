package com.example.aiorganizer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_logs")
data class ActivityLog(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val message: String,

    val type: String,

    val timestamp: Long = System.currentTimeMillis()
)