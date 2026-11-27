package com.example.aiorganizer.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.aiorganizer.data.dao.FolderDao
import com.example.aiorganizer.data.model.UserFolder
import com.example.aiorganizer.data.model.ActivityLog
import com.example.aiorganizer.data.dao.ActivityDao
import com.example.aiorganizer.data.model.OrganizedFile
import com.example.aiorganizer.data.dao.OrganizedFileDao
import com.example.aiorganizer.data.dao.SourceSettingDao
import com.example.aiorganizer.data.model.SourceSetting
@Database(
    entities = [
        UserFolder::class,
        ActivityLog::class,
        OrganizedFile::class,
        SourceSetting::class
    ],
    version = 6
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun folderDao(): FolderDao
    abstract fun activityDao(): ActivityDao

    abstract fun organizedFileDao(): OrganizedFileDao
    abstract fun sourceSettingDao(): SourceSettingDao
}
