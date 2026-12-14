package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.WorkLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkLogDao {
    @Query("SELECT * FROM work_logs ORDER BY dateKey DESC")
    fun observeAllLogs(): Flow<List<WorkLogEntity>>

    @Query("SELECT * FROM work_logs WHERE dateKey LIKE :prefix ORDER BY dateKey ASC")
    fun observeLogsByPrefix(prefix: String): Flow<List<WorkLogEntity>>

    @Query("SELECT * FROM work_logs ORDER BY dateKey ASC")
    suspend fun getAllLogsOnce(): List<WorkLogEntity>

    @Query("SELECT * FROM work_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getLogByDate(dateKey: String): WorkLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: WorkLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLogs(logs: List<WorkLogEntity>)

    @Query("DELETE FROM work_logs WHERE dateKey = :dateKey")
    suspend fun deleteByDate(dateKey: String)

    @Query("DELETE FROM work_logs")
    suspend fun deleteAll()
}
