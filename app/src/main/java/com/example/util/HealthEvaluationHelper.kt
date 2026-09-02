package com.example.util

import com.example.data.model.HealthParameterType
import com.example.data.model.HealthRecord
import com.example.data.model.HealthStatusLevel
import com.example.data.model.OverallRecordEvaluation
import com.example.data.model.ParameterEvaluation

object HealthEvaluationHelper {

    fun evaluateHeartRate(value: Int?): ParameterEvaluation? {
        if (value == null) return null
        val (status, label, msg) = when {
            value < HealthThresholdHelper.HEART_RATE_MIN_SAFE -> Triple(
                HealthStatusLevel.WARNING,
                "Rendah",
                "Detak jantung rendah ($value bpm). Bradikardia."
            )
            value <= HealthThresholdHelper.HEART_RATE_MAX_SAFE -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal",
                "Detak jantung normal ($value bpm)."
            )
            else -> Triple(
                HealthStatusLevel.WARNING,
                "Tinggi",
                "Detak jantung tinggi ($value bpm). Takikardia."
            )
        }
        return ParameterEvaluation(HealthParameterType.HEART_RATE, status, "$value bpm", label, msg, status != HealthStatusLevel.NORMAL)
    }

    fun evaluateBloodPressure(systolic: Int?, diastolic: Int?): ParameterEvaluation? {
        if (systolic == null || diastolic == null) return null

        val (status, label, msg) = when {
            systolic >= HealthThresholdHelper.BP_SYSTOLIC_CRISIS_MIN || diastolic >= HealthThresholdHelper.BP_DIASTOLIC_CRISIS_MIN -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Krisis Hipertensi",
                "Tekanan darah sangat tinggi ($systolic/$diastolic mmHg). Segera konsultasikan ke dokter atau IGD!"
            )
            systolic >= HealthThresholdHelper.BP_SYSTOLIC_STAGE2_MIN || diastolic >= HealthThresholdHelper.BP_DIASTOLIC_STAGE2_MIN -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Hipertensi Tahap 2",
                "Tekanan darah tinggi ($systolic/$diastolic mmHg). Perlu evaluasi medis dan kontrol pola makan/gaya hidup."
            )
            systolic > HealthThresholdHelper.BP_SYSTOLIC_ELEVATED_MAX || diastolic > HealthThresholdHelper.BP_DIASTOLIC_NORMAL_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Hipertensi Tahap 1",
                "Tekanan darah di atas normal ($systolic/$diastolic mmHg). Kurangi garam, kelola stres, dan monitor rutin."
            )
            systolic > HealthThresholdHelper.BP_SYSTOLIC_NORMAL_MAX && diastolic <= HealthThresholdHelper.BP_DIASTOLIC_NORMAL_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Prahipertensi",
                "Tekanan darah sistolik mulai meningkat ($systolic/$diastolic mmHg). Jaga pola hidup sehat."
            )
            systolic < HealthThresholdHelper.BP_SYSTOLIC_MIN_SAFE || diastolic < HealthThresholdHelper.BP_DIASTOLIC_MIN_SAFE -> Triple(
                HealthStatusLevel.DANGER_LOW,
                "Hipotensi (Rendah)",
                "Tekanan darah rendah ($systolic/$diastolic mmHg). Pastikan cukup hidrasi dan istirahat."
            )
            else -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal",
                "Tekanan darah ideal ($systolic/$diastolic mmHg)."
            )
        }

        return ParameterEvaluation(
            parameterType = HealthParameterType.BLOOD_PRESSURE,
            status = status,
            displayValue = "$systolic / $diastolic mmHg",
            statusLabel = label,
            message = msg,
            isAbnormal = status != HealthStatusLevel.NORMAL
        )
    }

    fun evaluateBloodGlucose(value: Float?, type: String): ParameterEvaluation? {
        if (value == null) return null
        val isFasting = type.equals("FASTING", ignoreCase = true)
        val typeLabel = if (isFasting) "Puasa" else "Sewaktu"

        val (status, label, msg) = if (isFasting) {
            when {
                value < HealthThresholdHelper.GLUCOSE_HYPOGLYCEMIA_THRESHOLD -> Triple(
                    HealthStatusLevel.DANGER_LOW,
                    "Hipoglikemia",
                    "Gula darah puasa terlalu rendah ($value mg/dL). Waspada gejala pusing, lemas, atau keringat dingin."
                )
                value <= HealthThresholdHelper.GLUCOSE_FASTING_MAX_SAFE -> Triple(
                    HealthStatusLevel.NORMAL,
                    "Normal (Puasa)",
                    "Kadar gula darah puasa dalam batas sehat ($value mg/dL)."
                )
                value <= HealthThresholdHelper.GLUCOSE_FASTING_PREDIABETES_MAX -> Triple(
                    HealthStatusLevel.WARNING,
                    "Prediabetes",
                    "Gula darah puasa terganggu ($value mg/dL). Disarankan mengurangi karbohidrat sederhana dan berolahraga."
                )
                else -> Triple(
                    HealthStatusLevel.DANGER_HIGH,
                    "Diabetes (Tinggi)",
                    "Kadar gula darah puasa tinggi ($value mg/dL). Dianjurkan pemeriksaan HbA1c dan konsultasi dokter."
                )
            }
        } else {
            when {
                value < HealthThresholdHelper.GLUCOSE_HYPOGLYCEMIA_THRESHOLD -> Triple(
                    HealthStatusLevel.DANGER_LOW,
                    "Hipoglikemia",
                    "Gula darah sewaktu terlalu rendah ($value mg/dL)."
                )
                value <= HealthThresholdHelper.GLUCOSE_RANDOM_MAX_SAFE -> Triple(
                    HealthStatusLevel.NORMAL,
                    "Normal (Sewaktu)",
                    "Kadar gula darah sewaktu normal ($value mg/dL)."
                )
                value <= HealthThresholdHelper.GLUCOSE_RANDOM_PREDIABETES_MAX -> Triple(
                    HealthStatusLevel.WARNING,
                    "Toleransi Terganggu",
                    "Gula darah sewaktu meningkat ($value mg/dL, kisaran prediabetes)."
                )
                else -> Triple(
                    HealthStatusLevel.DANGER_HIGH,
                    "Diabetes (Tinggi)",
                    "Kadar gula darah sewaktu tinggi ($value mg/dL). Perlu perhatian medis."
                )
            }
        }

        return ParameterEvaluation(
            parameterType = HealthParameterType.BLOOD_GLUCOSE,
            status = status,
            displayValue = "$value mg/dL ($typeLabel)",
            statusLabel = label,
            message = msg,
            isAbnormal = status != HealthStatusLevel.NORMAL
        )
    }

    fun evaluateUricAcid(value: Float?): ParameterEvaluation? {
        if (value == null) return null

        val (status, label, msg) = when {
            value < HealthThresholdHelper.URIC_ACID_MIN_SAFE -> Triple(
                HealthStatusLevel.DANGER_LOW,
                "Rendah",
                "Kadar asam urat di bawah rentang referensi ($value mg/dL)."
            )
            value <= HealthThresholdHelper.URIC_ACID_NORMAL_MAX -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal",
                "Kadar asam urat normal ($value mg/dL, target <7.0 mg/dL)."
            )
            value <= HealthThresholdHelper.URIC_ACID_BORDERLINE_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Batas Tinggi",
                "Asam urat mulai meningkat ($value mg/dL). Batasi makanan tinggi purin (jeroan, emping, seafood)."
            )
            else -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Tinggi (Hiperurisemia)",
                "Asam urat tinggi ($value mg/dL). Risiko nyeri sendi/serangan gout dan pembentukan batu ginjal."
            )
        }

        return ParameterEvaluation(
            parameterType = HealthParameterType.URIC_ACID,
            status = status,
            displayValue = "$value mg/dL",
            statusLabel = label,
            message = msg,
            isAbnormal = status != HealthStatusLevel.NORMAL
        )
    }

    fun evaluateTotalCholesterol(value: Float?): ParameterEvaluation? {
        if (value == null) return null

        val (status, label, msg) = when {
            value <= HealthThresholdHelper.CHOLESTEROL_NORMAL_MAX -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal / Baik",
                "Kadar kolesterol total optimal ($value mg/dL, target <200 mg/dL)."
            )
            value <= HealthThresholdHelper.CHOLESTEROL_BORDERLINE_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Batas Tinggi (Borderline)",
                "Kolesterol total di ambang batas ($value mg/dL). Kurangi konsumsi lemak jenuh dan gorengan."
            )
            else -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Tinggi (Hiperkolesterol)",
                "Kadar kolesterol total tinggi ($value mg/dL). Tingkatkan aktivitas fisik dan periksa profil lipid lengkap."
            )
        }

        return ParameterEvaluation(
            parameterType = HealthParameterType.TOTAL_CHOLESTEROL,
            status = status,
            displayValue = "$value mg/dL",
            statusLabel = label,
            message = msg,
            isAbnormal = status != HealthStatusLevel.NORMAL
        )
    }

    fun evaluateHdl(value: Float?): ParameterEvaluation? {
        if (value == null) return null
        val (status, label, msg) = when {
            value < HealthThresholdHelper.HDL_MIN_SAFE -> Triple(
                HealthStatusLevel.DANGER_LOW,
                "Rendah",
                "Kadar HDL rendah ($value mg/dL). Tingkatkan asupan lemak baik."
            )
            value >= HealthThresholdHelper.HDL_OPTIMAL_MIN -> Triple(
                HealthStatusLevel.NORMAL,
                "Optimal",
                "Kadar HDL sangat baik ($value mg/dL)."
            )
            else -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal",
                "Kadar HDL normal ($value mg/dL)."
            )
        }
        return ParameterEvaluation(HealthParameterType.HDL, status, "$value mg/dL", label, msg, status != HealthStatusLevel.NORMAL)
    }

    fun evaluateLdl(value: Float?): ParameterEvaluation? {
        if (value == null) return null
        val (status, label, msg) = when {
            value <= HealthThresholdHelper.LDL_NEAR_OPTIMAL_MAX -> Triple(
                HealthStatusLevel.NORMAL,
                "Optimal",
                "Kadar LDL optimal ($value mg/dL)."
            )
            value <= HealthThresholdHelper.LDL_BORDERLINE_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Meningkat",
                "Kadar LDL agak tinggi ($value mg/dL)."
            )
            else -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Tinggi",
                "Kadar LDL sangat tinggi ($value mg/dL). Kurangi makanan berkolesterol."
            )
        }
        return ParameterEvaluation(HealthParameterType.LDL, status, "$value mg/dL", label, msg, status != HealthStatusLevel.NORMAL)
    }

    fun evaluateTriglycerides(value: Float?): ParameterEvaluation? {
        if (value == null) return null

        val (status, label, msg) = when {
            value <= HealthThresholdHelper.TRIGLYCERIDES_NORMAL_MAX -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal",
                "Kadar trigliserida sehat ($value mg/dL, target <150 mg/dL)."
            )
            value <= HealthThresholdHelper.TRIGLYCERIDES_BORDERLINE_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Batas Tinggi",
                "Trigliserida mulai meningkat ($value mg/dL). Batasi gula berlebih dan alkohol."
            )
            value <= HealthThresholdHelper.TRIGLYCERIDES_HIGH_MAX -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Tinggi",
                "Kadar trigliserida tinggi ($value mg/dL). Meningkatkan risiko pengerasan pembuluh darah."
            )
            else -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Sangat Tinggi",
                "Kadar trigliserida sangat tinggi ($value mg/dL). Risiko pankreatitis akut."
            )
        }

        return ParameterEvaluation(
            parameterType = HealthParameterType.TRIGLYCERIDES,
            status = status,
            displayValue = "$value mg/dL",
            statusLabel = label,
            message = msg,
            isAbnormal = status != HealthStatusLevel.NORMAL
        )
    }

    fun evaluateKidneyUreum(value: Float?): ParameterEvaluation? {
        if (value == null) return null

        val (status, label, msg) = when {
            value < HealthThresholdHelper.KIDNEY_UREUM_MIN_SAFE -> Triple(
                HealthStatusLevel.DANGER_LOW,
                "Rendah",
                "Kadar BUN/Ureum rendah ($value mg/dL)."
            )
            value <= HealthThresholdHelper.KIDNEY_UREUM_NORMAL_MAX -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal",
                "Kadar Ureum/BUN dalam batas normal ($value mg/dL)."
            )
            value <= HealthThresholdHelper.KIDNEY_UREUM_BORDERLINE_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Meningkat Ringan",
                "Kadar Ureum/BUN meningkat ($value mg/dL). Pastikan asupan cairan cukup."
            )
            else -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Tinggi",
                "Kadar Ureum/BUN tinggi ($value mg/dL). Perlu evaluasi fungsi ginjal lebih lanjut."
            )
        }

        return ParameterEvaluation(
            parameterType = HealthParameterType.KIDNEY_UREUM,
            status = status,
            displayValue = "$value mg/dL",
            statusLabel = label,
            message = msg,
            isAbnormal = status != HealthStatusLevel.NORMAL
        )
    }

    fun evaluateKidneyCreatinine(value: Float?): ParameterEvaluation? {
        if (value == null) return null

        val (status, label, msg) = when {
            value < HealthThresholdHelper.KIDNEY_CREATININE_MIN_SAFE -> Triple(
                HealthStatusLevel.DANGER_LOW,
                "Rendah",
                "Kadar kreatinin di bawah normal ($value mg/dL)."
            )
            value <= HealthThresholdHelper.KIDNEY_CREATININE_NORMAL_MAX -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal",
                "Fungsi filtrasi ginjal (kreatinin) normal ($value mg/dL, target 0.6 - 1.2 mg/dL)."
            )
            value <= HealthThresholdHelper.KIDNEY_CREATININE_BORDERLINE_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Meningkat",
                "Kreatinin sedikit di atas normal ($value mg/dL). Disarankan konsultasi dokter spesialis penyakit dalam/ginjal."
            )
            else -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Tinggi (Gangguan Ginjal)",
                "Kadar kreatinin tinggi ($value mg/dL). Menunjukkan penurunan laju filtrasi ginjal yang signifikan."
            )
        }

        return ParameterEvaluation(
            parameterType = HealthParameterType.KIDNEY_CREATININE,
            status = status,
            displayValue = "$value mg/dL",
            statusLabel = label,
            message = msg,
            isAbnormal = status != HealthStatusLevel.NORMAL
        )
    }

    fun evaluateSgot(value: Float?): ParameterEvaluation? {
        if (value == null) return null
        val (status, label, msg) = when {
            value <= HealthThresholdHelper.SGOT_NORMAL_MAX -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal",
                "Kadar SGOT normal ($value U/L)."
            )
            value <= HealthThresholdHelper.SGOT_BORDERLINE_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Meningkat",
                "Kadar SGOT meningkat ($value U/L). Jaga pola makan."
            )
            else -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Tinggi",
                "Kadar SGOT tinggi ($value U/L). Konsultasikan ke dokter."
            )
        }
        return ParameterEvaluation(HealthParameterType.SGOT, status, "$value U/L", label, msg, status != HealthStatusLevel.NORMAL)
    }

    fun evaluateSgpt(value: Float?): ParameterEvaluation? {
        if (value == null) return null
        val (status, label, msg) = when {
            value <= HealthThresholdHelper.SGPT_NORMAL_MAX -> Triple(
                HealthStatusLevel.NORMAL,
                "Normal",
                "Kadar SGPT normal ($value U/L)."
            )
            value <= HealthThresholdHelper.SGPT_BORDERLINE_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "Meningkat",
                "Kadar SGPT meningkat ($value U/L). Hindari alkohol."
            )
            else -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "Tinggi",
                "Kadar SGPT tinggi ($value U/L). Evaluasi fungsi hati."
            )
        }
        return ParameterEvaluation(HealthParameterType.SGPT, status, "$value U/L", label, msg, status != HealthStatusLevel.NORMAL)
    }

    fun evaluateFibroScan(value: Float?): ParameterEvaluation? {
        if (value == null) return null

        val (status, label, msg) = when {
            value <= HealthThresholdHelper.FIBROSCAN_NORMAL_MAX -> Triple(
                HealthStatusLevel.NORMAL,
                "F0 - F1 (Normal)",
                "Kekakuan hati normal ($value kPa). Tidak ditemukan fibrosis signifikan."
            )
            value <= HealthThresholdHelper.FIBROSCAN_F2_MAX -> Triple(
                HealthStatusLevel.WARNING,
                "F2 (Fibrosis Sedang)",
                "Fibrosis hati tingkat sedang ($value kPa). Dianjurkan pola makan rendah lemak dan bebas alkohol."
            )
            value <= HealthThresholdHelper.FIBROSCAN_F3_MAX -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "F3 (Fibrosis Berat)",
                "Fibrosis hati tingkat lanjut/berat ($value kPa). Perlu pemantauan intensif oleh dokter hepatologi."
            )
            else -> Triple(
                HealthStatusLevel.DANGER_HIGH,
                "F4 (Sirosis Hati)",
                "Kekakuan hati sangat tinggi ($value kPa, indikasi sirosis). Diperlukan penanganan medis komprehensif."
            )
        }

        return ParameterEvaluation(
            parameterType = HealthParameterType.FIBRO_SCAN,
            status = status,
            displayValue = "$value kPa",
            statusLabel = label,
            message = msg,
            isAbnormal = status != HealthStatusLevel.NORMAL
        )
    }

    fun evaluateRecord(record: HealthRecord): OverallRecordEvaluation {
        val list = mutableListOf<ParameterEvaluation>()

        evaluateBloodPressure(record.systolic, record.diastolic)?.let { list.add(it) }
        evaluateHeartRate(record.heartRate)?.let { list.add(it) }
        evaluateBloodGlucose(record.bloodGlucose, record.bloodGlucoseType)?.let { list.add(it) }
        evaluateUricAcid(record.uricAcid)?.let { list.add(it) }
        evaluateTotalCholesterol(record.totalCholesterol)?.let { list.add(it) }
        evaluateHdl(record.hdl)?.let { list.add(it) }
        evaluateLdl(record.ldl)?.let { list.add(it) }
        evaluateTriglycerides(record.triglycerides)?.let { list.add(it) }
        evaluateKidneyUreum(record.ureumBun)?.let { list.add(it) }
        evaluateKidneyCreatinine(record.creatinine)?.let { list.add(it) }
        evaluateSgot(record.sgot)?.let { list.add(it) }
        evaluateSgpt(record.sgpt)?.let { list.add(it) }
        evaluateFibroScan(record.fibroScanKpa)?.let { list.add(it) }

        val abnormalCount = list.count { it.isAbnormal }
        val overallStatus = when {
            list.any { it.status == HealthStatusLevel.DANGER_HIGH || it.status == HealthStatusLevel.DANGER_LOW } -> HealthStatusLevel.DANGER_HIGH
            list.any { it.status == HealthStatusLevel.WARNING } -> HealthStatusLevel.WARNING
            list.isNotEmpty() -> HealthStatusLevel.NORMAL
            else -> HealthStatusLevel.UNKNOWN
        }

        return OverallRecordEvaluation(
            hasAbnormal = abnormalCount > 0,
            abnormalCount = abnormalCount,
            overallStatus = overallStatus,
            evaluations = list
        )
    }
}
