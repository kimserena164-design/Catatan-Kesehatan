package com.example.util

import android.content.Context
import android.net.Uri
import com.example.data.model.HealthRecord
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

object JsonBackupHelper {

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val listType = Types.newParameterizedType(List::class.java, HealthRecord::class.java)
    private val adapter by lazy { moshi.adapter<List<HealthRecord>>(listType).indent("  ") }

    fun exportToJsonString(records: List<HealthRecord>): String {
        return adapter.toJson(records)
    }

    fun parseFromJsonString(json: String): List<HealthRecord>? {
        return try {
            adapter.fromJson(json)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun writeBackupToUri(context: Context, uri: Uri, records: List<HealthRecord>): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val jsonString = exportToJsonString(records)
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    OutputStreamWriter(outputStream).use { writer ->
                        writer.write(jsonString)
                        writer.flush()
                    }
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }

    suspend fun readBackupFromUri(context: Context, uri: Uri): List<HealthRecord>? =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    BufferedReader(InputStreamReader(inputStream)).use { reader ->
                        val jsonString = reader.readText()
                        parseFromJsonString(jsonString)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
}
