package com.example.ui.components

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.example.data.model.HealthRecord
import com.example.data.model.HealthStatusLevel
import com.example.ui.theme.AppTheme
import com.example.ui.theme.BentoPrimaryIndigo
import com.example.util.HealthEvaluationHelper
import com.example.util.HealthThresholdHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputRecordDialog(
    initialRecord: HealthRecord? = null,
    onDismiss: () -> Unit,
    onSave: (HealthRecord) -> Unit
) {
    // Form fields
    var systolicText by remember { mutableStateOf(initialRecord?.systolic?.toString() ?: "") }
    var diastolicText by remember { mutableStateOf(initialRecord?.diastolic?.toString() ?: "") }
    var heartRateText by remember { mutableStateOf(initialRecord?.heartRate?.toString() ?: "") }
    var bloodGlucoseText by remember { mutableStateOf(initialRecord?.bloodGlucose?.toString() ?: "") }
    var bloodGlucoseType by remember { mutableStateOf(initialRecord?.bloodGlucoseType ?: "FASTING") }
    var uricAcidText by remember { mutableStateOf(initialRecord?.uricAcid?.toString() ?: "") }
    var totalCholesterolText by remember { mutableStateOf(initialRecord?.totalCholesterol?.toString() ?: "") }
    var hdlText by remember { mutableStateOf(initialRecord?.hdl?.toString() ?: "") }
    var ldlText by remember { mutableStateOf(initialRecord?.ldl?.toString() ?: "") }
    var triglyceridesText by remember { mutableStateOf(initialRecord?.triglycerides?.toString() ?: "") }
    var ureumText by remember { mutableStateOf(initialRecord?.ureumBun?.toString() ?: "") }
    var creatinineText by remember { mutableStateOf(initialRecord?.creatinine?.toString() ?: "") }
    var sgotText by remember { mutableStateOf(initialRecord?.sgot?.toString() ?: "") }
    var sgptText by remember { mutableStateOf(initialRecord?.sgpt?.toString() ?: "") }
    var fibroScanText by remember { mutableStateOf(initialRecord?.fibroScanKpa?.toString() ?: "") }
    var notesText by remember { mutableStateOf(initialRecord?.notes ?: "") }
    var patientNameText by remember { mutableStateOf(initialRecord?.patientName ?: "Pengguna") }

    // Live Evaluations
    val bpEval by remember(systolicText, diastolicText) {
        derivedStateOf {
            val sys = systolicText.toIntOrNull()
            val dia = diastolicText.toIntOrNull()
            HealthEvaluationHelper.evaluateBloodPressure(sys, dia)
        }
    }

    val hrEval by remember(heartRateText) {
        derivedStateOf {
            val hr = heartRateText.toIntOrNull()
            HealthEvaluationHelper.evaluateHeartRate(hr)
        }
    }

    val glucoseEval by remember(bloodGlucoseText, bloodGlucoseType) {
        derivedStateOf {
            val gluc = bloodGlucoseText.toFloatOrNull()
            HealthEvaluationHelper.evaluateBloodGlucose(gluc, bloodGlucoseType)
        }
    }

    val uricEval by remember(uricAcidText) {
        derivedStateOf {
            val uric = uricAcidText.toFloatOrNull()
            HealthEvaluationHelper.evaluateUricAcid(uric)
        }
    }

    val cholEval by remember(totalCholesterolText) {
        derivedStateOf {
            val chol = totalCholesterolText.toFloatOrNull()
            HealthEvaluationHelper.evaluateTotalCholesterol(chol)
        }
    }

    val hdlEval by remember(hdlText) {
        derivedStateOf {
            val h = hdlText.toFloatOrNull()
            HealthEvaluationHelper.evaluateHdl(h)
        }
    }

    val ldlEval by remember(ldlText) {
        derivedStateOf {
            val l = ldlText.toFloatOrNull()
            HealthEvaluationHelper.evaluateLdl(l)
        }
    }

    val trigEval by remember(triglyceridesText) {
        derivedStateOf {
            val trig = triglyceridesText.toFloatOrNull()
            HealthEvaluationHelper.evaluateTriglycerides(trig)
        }
    }

    val ureumEval by remember(ureumText) {
        derivedStateOf {
            val ur = ureumText.toFloatOrNull()
            HealthEvaluationHelper.evaluateKidneyUreum(ur)
        }
    }

    val creatinineEval by remember(creatinineText) {
        derivedStateOf {
            val cr = creatinineText.toFloatOrNull()
            HealthEvaluationHelper.evaluateKidneyCreatinine(cr)
        }
    }

    val sgotEval by remember(sgotText) {
        derivedStateOf {
            val s = sgotText.toFloatOrNull()
            HealthEvaluationHelper.evaluateSgot(s)
        }
    }

    val sgptEval by remember(sgptText) {
        derivedStateOf {
            val s = sgptText.toFloatOrNull()
            HealthEvaluationHelper.evaluateSgpt(s)
        }
    }

    val fibroEval by remember(fibroScanText) {
        derivedStateOf {
            val fb = fibroScanText.toFloatOrNull()
            HealthEvaluationHelper.evaluateFibroScan(fb)
        }
    }

    val hasAnyFieldFilled by remember(
        systolicText, diastolicText, heartRateText, bloodGlucoseText, uricAcidText,
        totalCholesterolText, hdlText, ldlText, triglyceridesText, 
        ureumText, creatinineText, sgotText, sgptText, fibroScanText
    ) {
        derivedStateOf {
            systolicText.isNotBlank() || diastolicText.isNotBlank() || heartRateText.isNotBlank() ||
                    bloodGlucoseText.isNotBlank() || uricAcidText.isNotBlank() ||
                    totalCholesterolText.isNotBlank() || hdlText.isNotBlank() || ldlText.isNotBlank() || triglyceridesText.isNotBlank() ||
                    ureumText.isNotBlank() || creatinineText.isNotBlank() || sgotText.isNotBlank() || sgptText.isNotBlank() || fibroScanText.isNotBlank()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val dialogView = LocalView.current
        val isDarkTheme = AppTheme.colors.isDark
        SideEffect {
            val window = (dialogView.parent as? DialogWindowProvider)?.window ?: (dialogView.context as? Activity)?.window
            if (window != null) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !isDarkTheme
                    isAppearanceLightNavigationBars = !isDarkTheme
                }
            }
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.background),
            containerColor = AppTheme.colors.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Surface(
                    color = AppTheme.colors.cardSurface,
                    tonalElevation = 2.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_input_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = AppTheme.colors.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (initialRecord == null) "Input Rekam Kesehatan" else "Edit Catatan Kesehatan",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AppTheme.colors.textTitle
                            )
                            Text(
                                text = "Isi parameter hasil lab & pemeriksaan medis",
                                fontSize = 11.sp,
                                color = AppTheme.colors.textSecondary
                            )
                        }
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = AppTheme.colors.cardSurface,
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AppTheme.colors.border)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "Batal",
                                    fontWeight = FontWeight.SemiBold,
                                    color = AppTheme.colors.textPrimary
                                )
                            }

                            Button(
                                onClick = {
                                    val record = (initialRecord ?: HealthRecord()).copy(
                                        systolic = systolicText.toIntOrNull(),
                                        diastolic = diastolicText.toIntOrNull(),
                                        heartRate = heartRateText.toIntOrNull(),
                                        bloodGlucose = bloodGlucoseText.toFloatOrNull(),
                                        bloodGlucoseType = bloodGlucoseType,
                                        uricAcid = uricAcidText.toFloatOrNull(),
                                        totalCholesterol = totalCholesterolText.toFloatOrNull(),
                                        hdl = hdlText.toFloatOrNull(),
                                        ldl = ldlText.toFloatOrNull(),
                                        triglycerides = triglyceridesText.toFloatOrNull(),
                                        ureumBun = ureumText.toFloatOrNull(),
                                        creatinine = creatinineText.toFloatOrNull(),
                                        sgot = sgotText.toFloatOrNull(),
                                        sgpt = sgptText.toFloatOrNull(),
                                        fibroScanKpa = fibroScanText.toFloatOrNull(),
                                        notes = notesText.trim(),
                                        patientName = patientNameText.trim().ifEmpty { "Pengguna" },
                                        timestamp = initialRecord?.timestamp ?: System.currentTimeMillis()
                                    )
                                    onSave(record)
                                },
                                enabled = hasAnyFieldFilled,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BentoPrimaryIndigo,
                                    contentColor = Color.White,
                                    disabledContainerColor = BentoPrimaryIndigo.copy(alpha = 0.5f),
                                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                                ),
                                modifier = Modifier
                                    .weight(1.8f)
                                    .height(48.dp)
                                    .testTag("save_record_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (initialRecord == null) "Simpan Catatan" else "Perbarui Catatan",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            // Scrollable Form Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header tip
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardSurfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AppTheme.colors.border, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = BentoPrimaryIndigo,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Isi parameter kesehatan yang telah diperiksa. Sistem akan otomatis mengevaluasi rentang normal & batas risiko secara real-time.",
                            fontSize = 12.sp,
                            color = AppTheme.colors.textSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Section 1: Tekanan Darah (Sistolik & Diastolik) & Detak Jantung
                    ParameterSectionCard(
                        title = "1. Tekanan Darah & Detak Jantung",
                        normalGuideline = "Tekanan Darah: ${HealthThresholdHelper.BP_SAFE_RANGE_TEXT} | Nadi: ${HealthThresholdHelper.HEART_RATE_SAFE_RANGE_TEXT}"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = systolicText,
                                onValueChange = { systolicText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Sistolik (mmHg)") },
                                placeholder = { Text("misal: 120") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_systolic"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = diastolicText,
                                onValueChange = { diastolicText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Diastolik (mmHg)") },
                                placeholder = { Text("misal: 80") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_diastolic"),
                                singleLine = true
                            )
                        }
                        bpEval?.let { eval ->
                            Spacer(modifier = Modifier.height(8.dp))
                            HealthStatusBadge(status = eval.status, label = "TD ${eval.statusLabel}: ${eval.message}")
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        OutlinedTextField(
                            value = heartRateText,
                            onValueChange = { heartRateText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Detak Jantung (bpm)") },
                            placeholder = { Text("misal: 75") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_heart_rate"),
                            singleLine = true
                        )
                        hrEval?.let { eval ->
                            Spacer(modifier = Modifier.height(8.dp))
                            HealthStatusBadge(status = eval.status, label = "Nadi ${eval.statusLabel}: ${eval.message}")
                        }
                    }

                    // Section 2: Gula Darah (Sewaktu / Puasa)
                    ParameterSectionCard(
                        title = "2. Gula Darah",
                        normalGuideline = "Rentang Aman: Puasa ${HealthThresholdHelper.GLUCOSE_FASTING_SAFE_RANGE_TEXT} | Sewaktu ${HealthThresholdHelper.GLUCOSE_RANDOM_SAFE_RANGE_TEXT}"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = bloodGlucoseType == "FASTING",
                                onClick = { bloodGlucoseType = "FASTING" },
                                label = { Text("Puasa (Fasting)") },
                                modifier = Modifier.testTag("chip_glucose_fasting")
                            )
                            FilterChip(
                                selected = bloodGlucoseType == "RANDOM",
                                onClick = { bloodGlucoseType = "RANDOM" },
                                label = { Text("Sewaktu (Random)") },
                                modifier = Modifier.testTag("chip_glucose_random")
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = bloodGlucoseText,
                            onValueChange = { bloodGlucoseText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Kadar Gula Darah (mg/dL)") },
                            placeholder = { Text("misal: 95") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_blood_glucose"),
                            singleLine = true
                        )

                        glucoseEval?.let { eval ->
                            Spacer(modifier = Modifier.height(8.dp))
                            HealthStatusBadge(status = eval.status, label = "${eval.statusLabel}: ${eval.message}")
                        }
                    }

                    // Section 3: Profil Lipid (Asam Urat, Kolesterol Total, Trigliserida)
                    ParameterSectionCard(
                        title = "3. Asam Urat & Profil Lipid",
                        normalGuideline = "Asam Urat: ${HealthThresholdHelper.URIC_ACID_SAFE_RANGE_TEXT} | Kolesterol: ${HealthThresholdHelper.CHOLESTEROL_SAFE_RANGE_TEXT} | Trigliserida: ${HealthThresholdHelper.TRIGLYCERIDES_SAFE_RANGE_TEXT}"
                    ) {
                        // Asam Urat
                        OutlinedTextField(
                            value = uricAcidText,
                            onValueChange = { uricAcidText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Asam Urat (mg/dL)") },
                            placeholder = { Text("misal: 5.5") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_uric_acid"),
                            singleLine = true
                        )
                        uricEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "${eval.statusLabel}: ${eval.message}")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Kolesterol Total
                        OutlinedTextField(
                            value = totalCholesterolText,
                            onValueChange = { totalCholesterolText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Kolesterol Total (mg/dL)") },
                            placeholder = { Text("misal: 185") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_total_cholesterol"),
                            singleLine = true
                        )
                        cholEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "${eval.statusLabel}: ${eval.message}")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // HDL
                        OutlinedTextField(
                            value = hdlText,
                            onValueChange = { hdlText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("HDL (Kolesterol Baik) (mg/dL)") },
                            placeholder = { Text("misal: 50") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().testTag("input_hdl"),
                            singleLine = true
                        )
                        hdlEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "${eval.statusLabel}: ${eval.message}")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // LDL
                        OutlinedTextField(
                            value = ldlText,
                            onValueChange = { ldlText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("LDL (Kolesterol Jahat) (mg/dL)") },
                            placeholder = { Text("misal: 110") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().testTag("input_ldl"),
                            singleLine = true
                        )
                        ldlEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "${eval.statusLabel}: ${eval.message}")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Trigliserida
                        OutlinedTextField(
                            value = triglyceridesText,
                            onValueChange = { triglyceridesText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Trigliserida (mg/dL)") },
                            placeholder = { Text("misal: 130") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_triglycerides"),
                            singleLine = true
                        )
                        trigEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "${eval.statusLabel}: ${eval.message}")
                        }
                    }

                    // Section 4: Fungsi Ginjal (Ureum / BUN & Kreatinin)
                    ParameterSectionCard(
                        title = "4. Kesehatan Ginjal",
                        normalGuideline = "Ureum/BUN: ${HealthThresholdHelper.KIDNEY_UREUM_SAFE_RANGE_TEXT} | Kreatinin: ${HealthThresholdHelper.KIDNEY_CREATININE_SAFE_RANGE_TEXT}"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = ureumText,
                                onValueChange = { ureumText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Ureum / BUN (mg/dL)") },
                                placeholder = { Text("misal: 15.0") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_ureum"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = creatinineText,
                                onValueChange = { creatinineText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Kreatinin (mg/dL)") },
                                placeholder = { Text("misal: 0.9") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_creatinine"),
                                singleLine = true
                            )
                        }

                        ureumEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "Ureum ${eval.statusLabel}: ${eval.message}")
                        }
                        creatinineEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "Kreatinin ${eval.statusLabel}: ${eval.message}")
                        }
                    }

                    // Section 5: Fungsi Hati (SGOT, SGPT, Fibro Scan)
                    ParameterSectionCard(
                        title = "5. Kesehatan Hati / Liver",
                        normalGuideline = "SGOT/SGPT normal < 40 U/L | FibroScan Normal: F0-F1"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = sgotText,
                                onValueChange = { sgotText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("SGOT (U/L)") },
                                placeholder = { Text("misal: 25") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("input_sgot"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = sgptText,
                                onValueChange = { sgptText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("SGPT (U/L)") },
                                placeholder = { Text("misal: 30") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("input_sgpt"),
                                singleLine = true
                            )
                        }

                        sgotEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "SGOT ${eval.statusLabel}: ${eval.message}")
                        }
                        sgptEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "SGPT ${eval.statusLabel}: ${eval.message}")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = fibroScanText,
                            onValueChange = { fibroScanText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Skor Fibro Scan (kPa)") },
                            placeholder = { Text("misal: 4.8") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_fibro_scan"),
                            singleLine = true
                        )
                        fibroEval?.let { eval ->
                            Spacer(modifier = Modifier.height(6.dp))
                            HealthStatusBadge(status = eval.status, label = "${eval.statusLabel}: ${eval.message}")
                        }
                    }

                    // Section 6: Catatan Tambahan & Nama Pasien
                    ParameterSectionCard(
                        title = "6. Informasi Tambahan",
                        normalGuideline = "Catatan keluhan, obat yang dikonsumsi, atau kondisi tubuh"
                    ) {
                        OutlinedTextField(
                            value = patientNameText,
                            onValueChange = { patientNameText = it },
                            label = { Text("Nama Pengguna / Pasien") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            label = { Text("Catatan / Keluhan (Opsional)") },
                            placeholder = { Text("Contoh: Setelah berpuasa 10 jam, tubuh terasa bugar...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_notes"),
                            minLines = 2,
                            maxLines = 4
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

@Composable
private fun ParameterSectionCard(
    title: String,
    normalGuideline: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardSurface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AppTheme.colors.border, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = BentoPrimaryIndigo
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = normalGuideline,
                fontSize = 11.sp,
                color = AppTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
