package com.example.a212764_aniqah_drnazatul_project2.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherLogDao {
    // ➕ CREATE: Saves a weather log entry to the local SQLite table
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WeatherLogEntity)

    // 📖 READ: Fetches all saved history logs, sorted by newest first
    @Query("SELECT * FROM weather_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<WeatherLogEntity>>

    // ❌ DELETE: Deletes a single history record from the list
    @Delete
    suspend fun deleteLog(log: WeatherLogEntity)
}