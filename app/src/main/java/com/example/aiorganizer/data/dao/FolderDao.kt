package com.example.aiorganizer.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.aiorganizer.data.model.UserFolder

@Dao
interface FolderDao {

    @Insert
    suspend fun insertFolder(folder: UserFolder): Long

    @Delete
    suspend fun deleteFolder(folder: UserFolder)

    @Query("SELECT * FROM folders")
    suspend fun getAllFolders(): List<UserFolder>

    @Query("SELECT * FROM folders WHERE parentId IS NULL")
    suspend fun getRootFolders(): List<UserFolder>

    @Query("SELECT * FROM folders WHERE parentId = :parentId")
    suspend fun getSubFolders(parentId: Int): List<UserFolder>

    @Query("SELECT * FROM folders WHERE name = :name AND parentId IS NULL LIMIT 1")
    suspend fun getRootFolderByName(name: String): UserFolder?

    @Query("SELECT * FROM folders WHERE name = :name AND parentId = :parentId LIMIT 1")
    suspend fun getSubFolderByName(name: String, parentId: Int): UserFolder?

    @Query("DELETE FROM folders WHERE parentId = :parentId")
    suspend fun deleteSubFoldersByParentId(parentId: Int)

    @Query("""
    DELETE FROM folders
    WHERE parentId IS NOT NULL
    AND parentId NOT IN (SELECT id FROM folders)
""")
    suspend fun deleteOrphanFolders()

}