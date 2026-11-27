package com.example.aiorganizer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "organized_files")
data class OrganizedFile(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val fileName: String,

    val filePath: String,

    val folderId: Int,

    val folderName: String
)