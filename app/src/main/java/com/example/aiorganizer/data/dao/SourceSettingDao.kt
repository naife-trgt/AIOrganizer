package com.example.aiorganizer.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.aiorganizer.data.model.SourceSetting

@Dao
interface SourceSettingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSetting(setting: SourceSetting)

    @Query("SELECT * FROM source_settings")
    suspend fun getAllSettings(): List<SourceSetting>

    @Query("SELECT * FROM source_settings WHERE sourceName = :name LIMIT 1")
    suspend fun getSetting(name: String): SourceSetting?
}