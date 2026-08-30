package com.example.util

import com.example.data.model.HealthParameterType
import com.example.data.model.HealthRecord
import com.example.data.model.HealthStatusLevel
import com.example.data.model.ParameterEvaluation

/**
 * Severity level of health parameter safety checks.
 */
enum class SafetySeverity {
    SAFE,
    WARNING,
    DANGER
}

/**
 * Detailed safety evaluation result for an individual health parameter.
 */
data class SafetyEvaluation(
    val parameterType: HealthParameterType,
    val parameterName: String,
    val isSafe: Boolean,
    val severity: SafetySeverity,
    val currentValueFormatted: String,
    val safeRangeText: String,
    val alertTitle: String,
    val alertMessage: String,
    val medicalRecommendation: String
)

/**
 * Aggregated summary of safety checks for a health record.
 */
data class SafetyCheckSummary(
    val hasOutOfRangeValues: Boolean,
    val outOfRangeCount: Int,
    val maxSeverity: SafetySeverity,
    val allEvaluations: List<SafetyEvaluation>,
    val outOfRangeEvaluations: List<SafetyEvaluation>,
    val alertTitle: String,
    val alertMessage: String,
    val snackbarMessage: String
)

/**
 * Helper object containing medical threshold constants for all health parameters
 * and checking functions to evaluate whether input values exceed safe ranges,
 * formatting messages for UI triggers (Snackbar or AlertDialog).
 */
object HealthThresholdHelper {

    // =========================================================================
    // 1. TEKANAN DARAH (BLOOD PRESSURE) - mmHg
    // Standard: AHA / JNC 8
    // =========================================================================
    const val BP_SYSTOLIC_MIN_SAFE = 90
    const val BP_SYSTOLIC_NORMAL_MAX = 119
    const val BP_SYSTOLIC_ELEVATED_MAX = 129
    const val BP_SYSTOLIC_STAGE1_MAX = 139
    const val BP_SYSTOLIC_STAGE2_MIN = 140
    const val BP_SYSTOLIC_CRISIS_MIN = 180

    const val BP_DIASTOLIC_MIN_SAFE = 60
    const val BP_DIASTOLIC_NORMAL_MAX = 79
    const val BP_DIASTOLIC_STAGE1_MAX = 89
    const val BP_DIASTOLIC_STAGE2_MIN = 90
    const val BP_DIASTOLIC_CRISIS_MIN = 120

    const val BP_SAFE_RANGE_TEXT = "90 - 119 / 60 - 79 mmHg"

    // =========================================================================
    // 2. GULA DARAH (BLOOD GLUCOSE) - mg/dL
    // Standard: PERKENI / ADA (American Diabetes Association)
    // =========================================================================
    const val GLUCOSE_HYPOGLYCEMIA_THRESHOLD = 70.0f

    // Gula Darah Puasa (Fasting Blood Glucose)
    const val GLUCOSE_FASTING_MIN_SAFE = 70.0f
    const val GLUCOSE_FASTING_MAX_SAFE = 99.0f
    const val GLUCOSE_FASTING_PREDIABETES_MAX = 125.0f
    const val GLUCOSE_FASTING_DIABETES_MIN = 126.0f
    const val GLUCOSE_FASTING_SAFE_RANGE_TEXT = "70 - 99 mg/dL"

    // Gula Darah Sewaktu / 2 Jam PP (Random Blood Glucose)
    const val GLUCOSE_RANDOM_MIN_SAFE = 70.0f
    const val GLUCOSE_RANDOM_MAX_SAFE = 139.0f
    const val GLUCOSE_RANDOM_PREDIABETES_MAX = 199.0f
    const val GLUCOSE_RANDOM_DIABETES_MIN = 200.0f
    const val GLUCOSE_RANDOM_SAFE_RANGE_TEXT = "< 140 mg/dL (70 - 139 mg/dL)"

    // =========================================================================
    // 3. ASAM URAT (URIC ACID) - mg/dL
    // Standard: ACR / Perkeni
    // =========================================================================
    const val URIC_ACID_MIN_SAFE = 2.4f
    const val URIC_ACID_NORMAL_MAX = 7.0f
    const val URIC_ACID_FEMALE_NORMAL_MAX = 6.0f
    const val URIC_ACID_MALE_NORMAL_MAX = 7.0f
    const val URIC_ACID_BORDERLINE_MAX = 8.5f
    const val URIC_ACID_HIGH_MIN = 8.6f
    const val URIC_ACID_SAFE_RANGE_TEXT = "2.4 - 7.0 mg/dL"

    // =========================================================================
    // 4. KOLESTEROL TOTAL (TOTAL CHOLESTEROL) - mg/dL
    // Standard: NCEP ATP III
    // =========================================================================
    const val CHOLESTEROL_NORMAL_MAX = 199.0f
    const val CHOLESTEROL_BORDERLINE_MIN = 200.0f
    const val CHOLESTEROL_BORDERLINE_MAX = 239.0f
    const val CHOLESTEROL_HIGH_MIN = 240.0f
    const val CHOLESTEROL_SAFE_RANGE_TEXT = "< 200 mg/dL"

    // =========================================================================
    // 5. TRIGLISERIDA (TRIGLYCERIDES) - mg/dL
    // Standard: NCEP ATP III
    // =========================================================================
    const val TRIGLYCERIDES_NORMAL_MAX = 149.0f
    const val TRIGLYCERIDES_BORDERLINE_MIN = 150.0f
    const val TRIGLYCERIDES_BORDERLINE_MAX = 199.0f
    const val TRIGLYCERIDES_HIGH_MIN = 200.0f
    const val TRIGLYCERIDES_HIGH_MAX = 499.0f
    const val TRIGLYCERIDES_VERY_HIGH_MIN = 500.0f
    const val TRIGLYCERIDES_SAFE_RANGE_TEXT = "< 150 mg/dL"

    // =========================================================================
    // 6. GINJAL - UREUM / BUN (mg/dL) & KREATININ (mg/dL)
    // Standard: KDIGO
    // =========================================================================
    const val KIDNEY_UREUM_MIN_SAFE = 7.0f
    const val KIDNEY_UREUM_NORMAL_MAX = 24.0f
    const val KIDNEY_UREUM_BORDERLINE_MAX = 40.0f
    const val KIDNEY_UREUM_HIGH_MIN = 40.1f
    const val KIDNEY_UREUM_SAFE_RANGE_TEXT = "7 - 24 mg/dL"

    const val KIDNEY_CREATININE_MIN_SAFE = 0.5f
    const val KIDNEY_CREATININE_NORMAL_MAX = 1.2f
    const val KIDNEY_CREATININE_BORDERLINE_MAX = 1.8f
    const val KIDNEY_CREATININE_HIGH_MIN = 1.81f
    const val KIDNEY_CREATININE_SAFE_RANGE_TEXT = "0.6 - 1.2 mg/dL"

    // =========================================================================
    // 7. FIBROSCAN HATI (LIVER STIFFNESS / TEKANAN FIBROSIS) - kPa
    // Standard: EASL / Metavir Score
    // =========================================================================
    const val FIBROSCAN_NORMAL_MAX = 7.0f       // F0 - F1
    const val FIBROSCAN_F2_MAX = 9.4f           // F2 Fibrosis Sedang
    const val FIBROSCAN_F3_MAX = 12.4f          // F3 Fibrosis Berat
    const val FIBROSCAN_CIRRHOSIS_MIN = 12.5f   // F4 Sirosis
    const val FIBROSCAN_SAFE_RANGE_TEXT = "2.0 - 7.0 kPa (F0 - F1)"

    // =========================================================================
    // CHECKING FUNCTIONS FOR INDIVIDUAL PARAMETERS
    // =========================================================================

    fun checkBloodPressureSafety(systolic: Int?, diastolic: Int?): SafetyEvaluation? {
        if (systolic == null || diastolic == null) return null

        val isSafe = systolic in BP_SYSTOLIC_MIN_SAFE..BP_SYSTOLIC_NORMAL_MAX &&
                diastolic in BP_DIASTOLIC_MIN_SAFE..BP_DIASTOLIC_NORMAL_MAX

        val severity = when {
            systolic >= BP_SYSTOLIC_CRISIS_MIN || diastolic >= BP_DIASTOLIC_CRISIS_MIN -> SafetySeverity.DANGER
            systolic >= BP_SYSTOLIC_STAGE2_MIN || diastolic >= BP_DIASTOLIC_STAGE2_MIN -> SafetySeverity.DANGER
            systolic < BP_SYSTOLIC_MIN_SAFE || diastolic < BP_DIASTOLIC_MIN_SAFE -> SafetySeverity.DANGER
            systolic > BP_SYSTOLIC_NORMAL_MAX || diastolic > BP_DIASTOLIC_NORMAL_MAX -> SafetySeverity.WARNING
            else -> SafetySeverity.SAFE
        }

        val (title, msg, recommendation) = when {
            systolic >= BP_SYSTOLIC_CRISIS_MIN || diastolic >= BP_DIASTOLIC_CRISIS_MIN -> Triple(
                "Krisis Hipertensi Darurat",
                "Tekanan darah $systolic/$diastolic mmHg sangat berbahaya!",
                "Segera beristirahat dan hubungi fasilitas kesehatan / IGD terdekat."
            )
            systolic >= BP_SYSTOLIC_STAGE2_MIN || diastolic >= BP_DIASTOLIC_STAGE2_MIN -> Triple(
                "Hipertensi Tahap 2",
                "Tekanan darah $systolic/$diastolic mmHg melebihi batas aman tahap 2.",
                "Konsultasikan ke dokter untuk evaluasi terapi antihipertensi dan kurangi natrium."
            )
            systolic > BP_SYSTOLIC_ELEVATED_MAX || diastolic > BP_DIASTOLIC_NORMAL_MAX -> Triple(
                "Hipertensi Tahap 1",
                "Tekanan darah $systolic/$diastolic mmHg di atas rentang optimal.",
                "Batasi asupan garam, perbanyak olahraga aerobik, dan hindari stres."
            )
            systolic > BP_SYSTOLIC_NORMAL_MAX -> Triple(
                "Tekanan Darah Meningkat (Prahipertensi)",
                "Sistolik $systolic mmHg mulai di atas batas normal.",
                "Jaga pola makan seimbang dan monitor tekanan darah secara berkala."
            )
            systolic < BP_SYSTOLIC_MIN_SAFE || diastolic < BP_DIASTOLIC_MIN_SAFE -> Triple(
                "Hipotensi (Tekanan Rendah)",
                "Tekanan darah $systolic/$diastolic mmHg berada di bawah batas normal.",
                "Cukupi kebutuhan cairan dan elektrolit, serta istirahat yang cukup."
            )
            else -> Triple(
                "Tekanan Darah Normal",
                "Tekanan darah $systolic/$diastolic mmHg dalam batas aman.",
                "Pertahankan pola hidup sehat dan olahraga teratur."
            )
        }

        return SafetyEvaluation(
            parameterType = HealthParameterType.BLOOD_PRESSURE,
            parameterName = "Tekanan Darah",
            isSafe = isSafe,
            severity = severity,
            currentValueFormatted = "$systolic / $diastolic mmHg",
            safeRangeText = BP_SAFE_RANGE_TEXT,
            alertTitle = title,
            alertMessage = msg,
            medicalRecommendation = recommendation
        )
    }

    fun checkBloodGlucoseSafety(value: Float?, type: String = "FASTING"): SafetyEvaluation? {
        if (value == null) return null
        val isFasting = type.equals("FASTING", ignoreCase = true)
        val typeLabel = if (isFasting) "Puasa" else "Sewaktu"

        val isSafe = if (isFasting) {
            value in GLUCOSE_FASTING_MIN_SAFE..GLUCOSE_FASTING_MAX_SAFE
        } else {
            value in GLUCOSE_RANDOM_MIN_SAFE..GLUCOSE_RANDOM_MAX_SAFE
        }

        val severity = when {
            value < GLUCOSE_HYPOGLYCEMIA_THRESHOLD -> SafetySeverity.DANGER
            isFasting && value >= GLUCOSE_FASTING_DIABETES_MIN -> SafetySeverity.DANGER
            !isFasting && value >= GLUCOSE_RANDOM_DIABETES_MIN -> SafetySeverity.DANGER
            isFasting && value > GLUCOSE_FASTING_MAX_SAFE -> SafetySeverity.WARNING
            !isFasting && value > GLUCOSE_RANDOM_MAX_SAFE -> SafetySeverity.WARNING
            else -> SafetySeverity.SAFE
        }

        val (title, msg, recommendation) = if (isFasting) {
            when {
                value < GLUCOSE_HYPOGLYCEMIA_THRESHOLD -> Triple(
                    "Hipoglikemia Kritis",
                    "Kadar gula darah puasa $value mg/dL terlalu rendah!",
                    "Segera konsumsi sumber glukosa cepat (teh manis/permen) jika bergejala lemas atau pusing."
                )
                value >= GLUCOSE_FASTING_DIABETES_MIN -> Triple(
                    "Gula Darah Puasa Tinggi (Diabetes)",
                    "Kadar gula darah puasa $value mg/dL melebihi ambang batas aman (≥126 mg/dL).",
                    "Disarankan pemeriksaan lanjutan HbA1c dan konsultasi dengan dokter spesialis penyakit dalam."
                )
                value > GLUCOSE_FASTING_MAX_SAFE -> Triple(
                    "Prediabetes (Gula Darah Terganggu)",
                    "Kadar gula darah puasa $value mg/dL di atas batas normal (<100 mg/dL).",
                    "Kurangi karbohidrat sederhana, tingkatkan aktivitas fisik, dan cek berkala."
                )
                else -> Triple(
                    "Gula Darah Puasa Normal",
                    "Kadar gula darah puasa $value mg/dL berada dalam rentang ideal.",
                    "Pertahankan pola makan bergizi seimbang."
                )
            }
        } else {
            when {
                value < GLUCOSE_HYPOGLYCEMIA_THRESHOLD -> Triple(
                    "Hipoglikemia",
                    "Gula darah sewaktu $value mg/dL di bawah batas aman.",
                    "Konsumsi makanan berkarbohidrat untuk menstabilkan glukosa darah."
                )
                value >= GLUCOSE_RANDOM_DIABETES_MIN -> Triple(
                    "Gula Darah Sewaktu Tinggi",
                    "Gula darah sewaktu $value mg/dL sangat tinggi (≥200 mg/dL).",
                    "Periksakan diri ke fasilitas kesehatan untuk evaluasi kendali gula darah."
                )
                value > GLUCOSE_RANDOM_MAX_SAFE -> Triple(
                    "Gula Darah Meningkat",
                    "Gula darah sewaktu $value mg/dL di atas batas normal (<140 mg/dL).",
                    "Batasi konsumsi minuman manis dan makanan tinggi indeks glikemik."
                )
                else -> Triple(
                    "Gula Darah Sewaktu Normal",
                    "Gula darah sewaktu $value mg/dL aman dan terkendali.",
                    "Pertahankan gaya hidup aktif."
                )
            }
        }

        return SafetyEvaluation(
            parameterType = HealthParameterType.BLOOD_GLUCOSE,
            parameterName = "Gula Darah ($typeLabel)",
            isSafe = isSafe,
            severity = severity,
            currentValueFormatted = "$value mg/dL",
            safeRangeText = if (isFasting) GLUCOSE_FASTING_SAFE_RANGE_TEXT else GLUCOSE_RANDOM_SAFE_RANGE_TEXT,
            alertTitle = title,
            alertMessage = msg,
            medicalRecommendation = recommendation
        )
    }

    fun checkUricAcidSafety(value: Float?): SafetyEvaluation? {
        if (value == null) return null

        val isSafe = value in URIC_ACID_MIN_SAFE..URIC_ACID_NORMAL_MAX
        val severity = when {
            value > URIC_ACID_BORDERLINE_MAX -> SafetySeverity.DANGER
            value > URIC_ACID_NORMAL_MAX -> SafetySeverity.WARNING
            value < URIC_ACID_MIN_SAFE -> SafetySeverity.WARNING
            else -> SafetySeverity.SAFE
        }

        val (title, msg, recommendation) = when {
            value > URIC_ACID_BORDERLINE_MAX -> Triple(
                "Hiperurisemia Tinggi",
                "Kadar asam urat $value mg/dL sangat tinggi (>8.5 mg/dL).",
                "Tinggi risiko serangan radang sendi (gout) dan batu ginjal. Segera konsultasikan ke dokter dan hindari purin tinggi."
            )
            value > URIC_ACID_NORMAL_MAX -> Triple(
                "Asam Urat Meningkat",
                "Kadar asam urat $value mg/dL berada di atas batas normal (≤7.0 mg/dL).",
                "Batasi konsumsi jeroan, daging merah, seafood, emping, dan perbanyak minum air putih."
            )
            value < URIC_ACID_MIN_SAFE -> Triple(
                "Asam Urat Rendah",
                "Kadar asam urat $value mg/dL di bawah batas referensi normal.",
                "Periksa kembali kebutuhan nutrisi harian Anda."
            )
            else -> Triple(
                "Asam Urat Normal",
                "Kadar asam urat $value mg/dL dalam rentang sehat.",
                "Pertahankan asupan hidrasi harian yang cukup."
            )
        }

        return SafetyEvaluation(
            parameterType = HealthParameterType.URIC_ACID,
            parameterName = "Asam Urat",
            isSafe = isSafe,
            severity = severity,
            currentValueFormatted = "$value mg/dL",
            safeRangeText = URIC_ACID_SAFE_RANGE_TEXT,
            alertTitle = title,
            alertMessage = msg,
            medicalRecommendation = recommendation
        )
    }

    fun checkTotalCholesterolSafety(value: Float?): SafetyEvaluation? {
        if (value == null) return null

        val isSafe = value <= CHOLESTEROL_NORMAL_MAX
        val severity = when {
            value >= CHOLESTEROL_HIGH_MIN -> SafetySeverity.DANGER
            value >= CHOLESTEROL_BORDERLINE_MIN -> SafetySeverity.WARNING
            else -> SafetySeverity.SAFE
        }

        val (title, msg, recommendation) = when {
            value >= CHOLESTEROL_HIGH_MIN -> Triple(
                "Hiperkolesterolemia Tinggi",
                "Kadar kolesterol total $value mg/dL melebihi ambang bahaya (≥240 mg/dL).",
                "Meningkatkan risiko aterosklerosis dan penyakit jantung. Dianjurkan konsultasi dokter untuk cek profil lipid lengkap."
            )
            value >= CHOLESTEROL_BORDERLINE_MIN -> Triple(
                "Kolesterol di Ambang Batas",
                "Kadar kolesterol $value mg/dL mulai mendekati batas tinggi (200 - 239 mg/dL).",
                "Kurangi makanan berminyak, gorengan, dan santan. Tingkatkan konsumsi serat larut dan olahraga rutin."
            )
            else -> Triple(
                "Kolesterol Total Baik",
                "Kadar kolesterol total $value mg/dL normal dan optimal (<200 mg/dL).",
                "Pertahankan pola makan rendah lemak jenuh."
            )
        }

        return SafetyEvaluation(
            parameterType = HealthParameterType.TOTAL_CHOLESTEROL,
            parameterName = "Kolesterol Total",
            isSafe = isSafe,
            severity = severity,
            currentValueFormatted = "$value mg/dL",
            safeRangeText = CHOLESTEROL_SAFE_RANGE_TEXT,
            alertTitle = title,
            alertMessage = msg,
            medicalRecommendation = recommendation
        )
    }

    fun checkTriglyceridesSafety(value: Float?): SafetyEvaluation? {
        if (value == null) return null

        val isSafe = value <= TRIGLYCERIDES_NORMAL_MAX
        val severity = when {
            value >= TRIGLYCERIDES_VERY_HIGH_MIN -> SafetySeverity.DANGER
            value >= TRIGLYCERIDES_HIGH_MIN -> SafetySeverity.DANGER
            value >= TRIGLYCERIDES_BORDERLINE_MIN -> SafetySeverity.WARNING
            else -> SafetySeverity.SAFE
        }

        val (title, msg, recommendation) = when {
            value >= TRIGLYCERIDES_VERY_HIGH_MIN -> Triple(
                "Trigliserida Sangat Tinggi (Kritis)",
                "Kadar trigliserida $value mg/dL sangat tinggi (≥500 mg/dL).",
                "Risiko tinggi komplikasi pankreatitis akut dan kardiovaskular. Segera periksakan ke dokter spesialis."
            )
            value >= TRIGLYCERIDES_HIGH_MIN -> Triple(
                "Trigliserida Tinggi",
                "Kadar trigliserida $value mg/dL berada di kategori tinggi (200 - 499 mg/dL).",
                "Kurangi konsumsi gula pasir, sirup, karbohidrat olahan, dan hindari alkohol."
            )
            value >= TRIGLYCERIDES_BORDERLINE_MIN -> Triple(
                "Trigliserida di Ambang Batas",
                "Kadar trigliserida $value mg/dL di atas batas optimal (150 - 199 mg/dL).",
                "Lakukan olahraga teratur 150 menit/minggu dan kurangi makanan manis."
            )
            else -> Triple(
                "Trigliserida Normal",
                "Kadar trigliserida $value mg/dL aman (<150 mg/dL).",
                "Pertahankan pola makan seimbang."
            )
        }

        return SafetyEvaluation(
            parameterType = HealthParameterType.TRIGLYCERIDES,
            parameterName = "Trigliserida",
            isSafe = isSafe,
            severity = severity,
            currentValueFormatted = "$value mg/dL",
            safeRangeText = TRIGLYCERIDES_SAFE_RANGE_TEXT,
            alertTitle = title,
            alertMessage = msg,
            medicalRecommendation = recommendation
        )
    }

    fun checkKidneyUreumSafety(value: Float?): SafetyEvaluation? {
        if (value == null) return null

        val isSafe = value in KIDNEY_UREUM_MIN_SAFE..KIDNEY_UREUM_NORMAL_MAX
        val severity = when {
            value >= KIDNEY_UREUM_HIGH_MIN -> SafetySeverity.DANGER
            value > KIDNEY_UREUM_NORMAL_MAX -> SafetySeverity.WARNING
            value < KIDNEY_UREUM_MIN_SAFE -> SafetySeverity.WARNING
            else -> SafetySeverity.SAFE
        }

        val (title, msg, recommendation) = when {
            value >= KIDNEY_UREUM_HIGH_MIN -> Triple(
                "Ureum / BUN Tinggi",
                "Kadar Ureum/BUN $value mg/dL tinggi (>40 mg/dL).",
                "Indikasi beban kerja ginjal berat atau gangguan filtrasi. Perlu evaluasi fungsi ginjal komprehensif."
            )
            value > KIDNEY_UREUM_NORMAL_MAX -> Triple(
                "Ureum Meningkat",
                "Kadar Ureum $value mg/dL melebihi rentang normal (7 - 24 mg/dL).",
                "Pastikan kecukupan minum air putih minimal 2 liter/hari untuk membantu ekskresi ginjal."
            )
            value < KIDNEY_UREUM_MIN_SAFE -> Triple(
                "Ureum Rendah",
                "Kadar Ureum $value mg/dL di bawah normal.",
                "Perhatikan asupan protein harian Anda."
            )
            else -> Triple(
                "Ureum / BUN Normal",
                "Kadar Ureum $value mg/dL dalam batas normal.",
                "Fungsi eliminasi sisa metabolisme ginjal bekerja baik."
            )
        }

        return SafetyEvaluation(
            parameterType = HealthParameterType.KIDNEY_UREUM,
            parameterName = "Ureum / BUN Ginjal",
            isSafe = isSafe,
            severity = severity,
            currentValueFormatted = "$value mg/dL",
            safeRangeText = KIDNEY_UREUM_SAFE_RANGE_TEXT,
            alertTitle = title,
            alertMessage = msg,
            medicalRecommendation = recommendation
        )
    }

    fun checkKidneyCreatinineSafety(value: Float?): SafetyEvaluation? {
        if (value == null) return null

        val isSafe = value in KIDNEY_CREATININE_MIN_SAFE..KIDNEY_CREATININE_NORMAL_MAX
        val severity = when {
            value >= KIDNEY_CREATININE_HIGH_MIN -> SafetySeverity.DANGER
            value > KIDNEY_CREATININE_NORMAL_MAX -> SafetySeverity.WARNING
            value < KIDNEY_CREATININE_MIN_SAFE -> SafetySeverity.WARNING
            else -> SafetySeverity.SAFE
        }

        val (title, msg, recommendation) = when {
            value >= KIDNEY_CREATININE_HIGH_MIN -> Triple(
                "Kreatinin Tinggi (Gangguan Ginjal)",
                "Kadar kreatinin $value mg/dL melebihi batas aman (>1.8 mg/dL).",
                "Menandakan penurunan laju filtrasi glomerulus (eGFR) yang signifikan. Segera konsultasikan ke dokter nefrologi/penyakit dalam."
            )
            value > KIDNEY_CREATININE_NORMAL_MAX -> Triple(
                "Kreatinin Meningkat Ringan",
                "Kadar kreatinin $value mg/dL berada di atas rentang normal (0.6 - 1.2 mg/dL).",
                "Pantau tekanan darah, hidrasi yang cukup, dan hindari konsumsi obat pereda nyeri (NSAID) berlebih."
            )
            value < KIDNEY_CREATININE_MIN_SAFE -> Triple(
                "Kreatinin Rendah",
                "Kadar kreatinin $value mg/dL di bawah batas standar.",
                "Biasanya terkait massa otot atau hidrasi berlebih."
            )
            else -> Triple(
                "Kreatinin Ginjal Normal",
                "Kadar kreatinin $value mg/dL normal dan sehat.",
                "Fungsi penyaringan ginjal bekerja dengan optimal."
            )
        }

        return SafetyEvaluation(
            parameterType = HealthParameterType.KIDNEY_CREATININE,
            parameterName = "Kreatinin Ginjal",
            isSafe = isSafe,
            severity = severity,
            currentValueFormatted = "$value mg/dL",
            safeRangeText = KIDNEY_CREATININE_SAFE_RANGE_TEXT,
            alertTitle = title,
            alertMessage = msg,
            medicalRecommendation = recommendation
        )
    }

    fun checkFibroScanSafety(value: Float?): SafetyEvaluation? {
        if (value == null) return null

        val isSafe = value <= FIBROSCAN_NORMAL_MAX
        val severity = when {
            value >= FIBROSCAN_CIRRHOSIS_MIN -> SafetySeverity.DANGER
            value > FIBROSCAN_F2_MAX -> SafetySeverity.DANGER
            value > FIBROSCAN_NORMAL_MAX -> SafetySeverity.WARNING
            else -> SafetySeverity.SAFE
        }

        val (title, msg, recommendation) = when {
            value >= FIBROSCAN_CIRRHOSIS_MIN -> Triple(
                "Kekakuan Hati Sangat Tinggi (F4 - Sirosis)",
                "Skor FibroScan $value kPa mengindikasikan kekakuan jaringan hati stadium lanjut (F4 Sirosis).",
                "Dibutuhkan penanganan medis terpadu dengan dokter spesialis gastroenterologi & hepatologi."
            )
            value > FIBROSCAN_F2_MAX -> Triple(
                "Fibrosis Hati Berat (F3)",
                "Skor FibroScan $value kPa menandakan fibrosis hati tingkat lanjut.",
                "Perlu evaluasi etiologi (lemak hati/hepatitis) dan pencegahan progresivitas penyakit hati."
            )
            value > FIBROSCAN_NORMAL_MAX -> Triple(
                "Fibrosis Hati Sedang (F2)",
                "Skor FibroScan $value kPa di atas batas normal (F0-F1 ≤7.0 kPa).",
                "Hindari konsumsi alkohol, kendalikan berat badan, dan kurangi makanan berlemak jenuh."
            )
            else -> Triple(
                "FibroScan Hati Normal (F0 - F1)",
                "Skor FibroScan $value kPa menunjukkan jaringan parenkim hati yang lentur dan sehat.",
                "Pertahankan pola makan bergizi dan aktivitas fisik seimbang."
            )
        }

        return SafetyEvaluation(
            parameterType = HealthParameterType.FIBRO_SCAN,
            parameterName = "FibroScan Hati",
            isSafe = isSafe,
            severity = severity,
            currentValueFormatted = "$value kPa",
            safeRangeText = FIBROSCAN_SAFE_RANGE_TEXT,
            alertTitle = title,
            alertMessage = msg,
            medicalRecommendation = recommendation
        )
    }

    // =========================================================================
    // AGGREGATED CHECKING FUNCTIONS
    // =========================================================================

    /**
     * Checks all health parameters present in a HealthRecord against safe thresholds.
     * Returns a complete SafetyCheckSummary with formatted messages for Dialog / Snackbar triggers.
     */
    fun checkHealthRecordSafety(record: HealthRecord): SafetyCheckSummary {
        val list = mutableListOf<SafetyEvaluation>()

        checkBloodPressureSafety(record.systolic, record.diastolic)?.let { list.add(it) }
        checkBloodGlucoseSafety(record.bloodGlucose, record.bloodGlucoseType)?.let { list.add(it) }
        checkUricAcidSafety(record.uricAcid)?.let { list.add(it) }
        checkTotalCholesterolSafety(record.totalCholesterol)?.let { list.add(it) }
        checkTriglyceridesSafety(record.triglycerides)?.let { list.add(it) }
        checkKidneyUreumSafety(record.ureumBun)?.let { list.add(it) }
        checkKidneyCreatinineSafety(record.creatinine)?.let { list.add(it) }
        checkFibroScanSafety(record.fibroScanKpa)?.let { list.add(it) }

        val outOfRangeList = list.filter { !it.isSafe }
        val outOfRangeCount = outOfRangeList.size

        val maxSeverity = when {
            outOfRangeList.any { it.severity == SafetySeverity.DANGER } -> SafetySeverity.DANGER
            outOfRangeList.any { it.severity == SafetySeverity.WARNING } -> SafetySeverity.WARNING
            else -> SafetySeverity.SAFE
        }

        val hasOutOfRange = outOfRangeCount > 0

        val alertTitle = when {
            maxSeverity == SafetySeverity.DANGER -> "⚠️ Perhatian Medis: Nilai Kritis Terdeteksi!"
            maxSeverity == SafetySeverity.WARNING -> "⚠️ Peringatan: Nilai di Luar Rentang Normal"
            else -> "✅ Hasil Pemeriksaan Sehat & Normal"
        }

        val alertMessage = if (hasOutOfRange) {
            val names = outOfRangeList.joinToString(", ") { "${it.parameterName} (${it.currentValueFormatted})" }
            "Terdapat $outOfRangeCount parameter kesehatan di luar batas aman:\n$names.\n\nHarap perhatikan anjuran medis yang tertera."
        } else {
            "Semua parameter kesehatan yang diinput berada dalam rentang referensi normal yang aman."
        }

        val snackbarMessage = if (hasOutOfRange) {
            if (maxSeverity == SafetySeverity.DANGER) {
                "🚨 Peringatan: Terdapat $outOfRangeCount nilai kritis di luar batas aman!"
            } else {
                "⚠️ Peringatan: $outOfRangeCount parameter melebihi batas aman normal."
            }
        } else {
            "✅ Data kesehatan tersimpan. Semua nilai dalam rentang aman."
        }

        return SafetyCheckSummary(
            hasOutOfRangeValues = hasOutOfRange,
            outOfRangeCount = outOfRangeCount,
            maxSeverity = maxSeverity,
            allEvaluations = list,
            outOfRangeEvaluations = outOfRangeList,
            alertTitle = alertTitle,
            alertMessage = alertMessage,
            snackbarMessage = snackbarMessage
        )
    }

    /**
     * Executes the safety check and immediately triggers either the AlertDialog callback or the Snackbar callback.
     */
    fun checkAndTriggerAlerts(
        record: HealthRecord,
        onTriggerAlertDialog: (SafetyCheckSummary) -> Unit,
        onTriggerSnackbar: (String) -> Unit
    ): SafetyCheckSummary {
        val summary = checkHealthRecordSafety(record)
        if (summary.hasOutOfRangeValues) {
            onTriggerAlertDialog(summary)
            onTriggerSnackbar(summary.snackbarMessage)
        } else {
            onTriggerSnackbar(summary.snackbarMessage)
        }
        return summary
    }
}
