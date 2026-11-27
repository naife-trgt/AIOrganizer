package com.example.aiorganizer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "folders")
data class UserFolder(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val description: String,

    val path: String,

    val parentId: Int? = null,

    val isActive: Boolean = true
)