package com.example.aiorganizer.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.aiorganizer.data.model.OrganizedFile

@Dao
interface OrganizedFileDao {

    @Insert
    suspend fun insertFile(file: OrganizedFile)

    @Delete
    suspend fun deleteFile(file: OrganizedFile)

    @Query("DELETE FROM organized_files WHERE id = :fileId")
    suspend fun deleteFileById(fileId: Int)

    @Query("SELECT * FROM organized_files WHERE folderId = :folderId")
    suspend fun getFilesByFolder(folderId: Int): List<OrganizedFile>
}