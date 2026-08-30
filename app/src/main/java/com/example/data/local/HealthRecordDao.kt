package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.HealthRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthRecordDao {
    @Query("SELECT * FROM health_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<HealthRecord>>

    @Query("SELECT * FROM health_records ORDER BY timestamp ASC")
    fun getAllRecordsChronological(): Flow<List<HealthRecord>>

    @Query("SELECT * FROM health_records WHERE id = :id LIMIT 1")
    suspend fun getRecordById(id: Long): HealthRecord?

    @Query("SELECT * FROM health_records ORDER BY timestamp DESC LIMIT 1")
    fun getLatestRecord(): Flow<HealthRecord?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HealthRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<HealthRecord>)

    @Update
    suspend fun updateRecord(record: HealthRecord)

    @Delete
    suspend fun deleteRecord(record: HealthRecord)

    @Query("DELETE FROM health_records WHERE id = :id")
    suspend fun deleteRecordById(id: Long)

    @Query("DELETE FROM health_records")
    suspend fun deleteAllRecords()

    @Query("SELECT COUNT(*) FROM health_records")
    suspend fun getRecordCount(): Int
}
