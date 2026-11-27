package com.example.aiorganizer.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.aiorganizer.data.model.ActivityLog

@Dao
interface ActivityDao {

    @Insert
    suspend fun insertActivity(activity: ActivityLog)

    @Query("""
    SELECT * FROM activity_logs
    ORDER BY timestamp DESC
    LIMIT 10
""")    suspend fun getAllActivities(): List<ActivityLog>
}