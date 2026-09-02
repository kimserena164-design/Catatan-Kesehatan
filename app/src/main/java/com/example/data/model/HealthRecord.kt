package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

/**
 * HealthRecord Entity for Room Database storing all required health parameters:
 * - Tekanan Darah (Sistolik & Diastolik) in mmHg
 * - Gula Darah (Sewaktu / Puasa) in mg/dL
 * - Asam Urat in mg/dL
 * - Kolesterol Total in mg/dL
 * - Trigliserida in mg/dL
 * - Kesehatan Ginjal (Kadar Ureum/BUN & Kreatinin) in mg/dL
 * - Fibro Scan (Skor kPa) in kPa
 */
@JsonClass(generateAdapter = true)
@Entity(tableName = "health_records")
data class HealthRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val systolic: Int? = null,
    val diastolic: Int? = null,
    val heartRate: Int? = null,
    val bloodGlucose: Float? = null,
    val bloodGlucoseType: String = "FASTING", // "FASTING" (Puasa) or "RANDOM" (Sewaktu)
    val uricAcid: Float? = null,
    val totalCholesterol: Float? = null,
    val hdl: Float? = null,
    val ldl: Float? = null,
    val triglycerides: Float? = null,
    val sgot: Float? = null,
    val sgpt: Float? = null,
    val ureumBun: Float? = null,
    val creatinine: Float? = null,
    val fibroScanKpa: Float? = null,
    val notes: String = "",
    val patientName: String = "Pengguna"
) {
    fun hasAnyData(): Boolean {
        return systolic != null || diastolic != null || heartRate != null || bloodGlucose != null ||
                uricAcid != null || totalCholesterol != null || hdl != null || ldl != null || triglycerides != null ||
                sgot != null || sgpt != null || ureumBun != null || creatinine != null || fibroScanKpa != null
    }
}
