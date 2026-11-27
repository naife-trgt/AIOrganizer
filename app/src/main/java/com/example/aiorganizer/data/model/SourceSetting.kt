package com.example.aiorganizer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "source_settings")
data class SourceSetting(

    @PrimaryKey
    val sourceName: String,

    val isEnabled: Boolean = true
)