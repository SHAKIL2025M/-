package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.FinanceEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceEntryDao {
    @Query("SELECT * FROM finance_entries ORDER BY dateKey DESC, createdAt DESC")
    fun observeAllEntries(): Flow<List<FinanceEntryEntity>>

    @Query("SELECT * FROM finance_entries ORDER BY dateKey ASC, createdAt ASC")
    suspend fun getAllEntriesOnce(): List<FinanceEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: FinanceEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<FinanceEntryEntity>)

    @Query("DELETE FROM finance_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM finance_entries")
    suspend fun deleteAll()
}
