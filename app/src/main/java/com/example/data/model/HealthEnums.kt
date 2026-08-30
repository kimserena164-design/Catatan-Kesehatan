package com.example.data.model

enum class HealthParameterType(
    val title: String,
    val unit: String,
    val normalRangeLabel: String,
    val iconName: String
) {
    BLOOD_PRESSURE(
        title = "Tekanan Darah",
        unit = "mmHg",
        normalRangeLabel = "Sistolik <120 & Diastolik <80",
        iconName = "favorite"
    ),
    BLOOD_GLUCOSE(
        title = "Gula Darah",
        unit = "mg/dL",
        normalRangeLabel = "Puasa: 70-99 | Sewaktu: <140",
        iconName = "water_drop"
    ),
    URIC_ACID(
        title = "Asam Urat",
        unit = "mg/dL",
        normalRangeLabel = "3.4 - 7.0 mg/dL",
        iconName = "science"
    ),
    TOTAL_CHOLESTEROL(
        title = "Kolesterol Total",
        unit = "mg/dL",
        normalRangeLabel = "< 200 mg/dL",
        iconName = "grain"
    ),
    TRIGLYCERIDES(
        title = "Trigliserida",
        unit = "mg/dL",
        normalRangeLabel = "< 150 mg/dL",
        iconName = "bubble_chart"
    ),
    KIDNEY_UREUM(
        title = "Ureum / BUN",
        unit = "mg/dL",
        normalRangeLabel = "7 - 20 mg/dL (BUN) / 15 - 45 (Ureum)",
        iconName = "medication"
    ),
    KIDNEY_CREATININE(
        title = "Kreatinin",
        unit = "mg/dL",
        normalRangeLabel = "0.6 - 1.2 mg/dL",
        iconName = "biotech"
    ),
    FIBRO_SCAN(
        title = "Fibro Scan",
        unit = "kPa",
        normalRangeLabel = "2.0 - 7.0 kPa (Normal F0-F1)",
        iconName = "analytics"
    )
}

enum class HealthStatusLevel {
    NORMAL,        // Normal / Sehat
    WARNING,       // Waspada / Borderline / Pra-kondisi
    DANGER_HIGH,   // Tinggi / Hipertensi / Bahaya
    DANGER_LOW,    // Rendah / Hipotensi / Hipoglikemia
    UNKNOWN        // Belum diinput
}

data class ParameterEvaluation(
    val parameterType: HealthParameterType,
    val status: HealthStatusLevel,
    val displayValue: String,
    val statusLabel: String,
    val message: String,
    val isAbnormal: Boolean
)

data class OverallRecordEvaluation(
    val hasAbnormal: Boolean,
    val abnormalCount: Int,
    val overallStatus: HealthStatusLevel,
    val evaluations: List<ParameterEvaluation>
)
