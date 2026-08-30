package com.example.data.local

import com.example.data.model.HealthRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class HealthRepository(private val healthRecordDao: HealthRecordDao) {

    val allRecords: Flow<List<HealthRecord>> = healthRecordDao.getAllRecords()
    val chronologicalRecords: Flow<List<HealthRecord>> = healthRecordDao.getAllRecordsChronological()
    val latestRecord: Flow<HealthRecord?> = healthRecordDao.getLatestRecord()

    suspend fun insert(record: HealthRecord): Long = withContext(Dispatchers.IO) {
        healthRecordDao.insertRecord(record)
    }

    suspend fun insertAll(records: List<HealthRecord>) = withContext(Dispatchers.IO) {
        healthRecordDao.insertAll(records)
    }

    suspend fun update(record: HealthRecord) = withContext(Dispatchers.IO) {
        healthRecordDao.updateRecord(record)
    }

    suspend fun delete(record: HealthRecord) = withContext(Dispatchers.IO) {
        healthRecordDao.deleteRecord(record)
    }

    suspend fun deleteById(id: Long) = withContext(Dispatchers.IO) {
        healthRecordDao.deleteRecordById(id)
    }

    suspend fun deleteAll() = withContext(Dispatchers.IO) {
        healthRecordDao.deleteAllRecords()
    }

    suspend fun getRecordCount(): Int = withContext(Dispatchers.IO) {
        healthRecordDao.getRecordCount()
    }
}
