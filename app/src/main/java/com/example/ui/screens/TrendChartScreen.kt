package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HealthParameterType
import com.example.data.model.HealthRecord
import com.example.ui.components.HealthStatusBadge
import com.example.ui.theme.AppTheme
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCardBlue
import com.example.ui.theme.BentoCardBlueAccent
import com.example.ui.theme.BentoCardBlueText
import com.example.ui.theme.BentoCardEmerald
import com.example.ui.theme.BentoCardOrange
import com.example.ui.theme.BentoCardOrangeAccent
import com.example.ui.theme.BentoCardOrangeText
import com.example.ui.theme.BentoCardPurple
import com.example.ui.theme.BentoNavyDark
import com.example.ui.theme.BentoPrimaryIndigo
import com.example.ui.theme.BentoPrimaryIndigoLight
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusNormal
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.HealthEvaluationHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class ChartPoint(
    val timestamp: Long,
    val value: Float,
    val secondaryValue: Float? = null,
    val label: String,
    val isAbnormal: Boolean
)

@Composable
fun TrendChartScreen(
    records: List<HealthRecord>,
    selectedParam: HealthParameterType,
    onSelectParam: (HealthParameterType) -> Unit,
    onOpenAddDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM", Locale.getDefault()) }
    val fullDateFormat = remember { SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID")) }

    // Map records to chart data points for the selected parameter
    var bloodGlucoseFilter by remember { mutableStateOf("ALL") } // ALL, FASTING, RANDOM

    val dataPoints: List<ChartPoint> = remember(records, selectedParam, bloodGlucoseFilter) {
        val sorted = records.sortedBy { it.timestamp }
        when (selectedParam) {
            HealthParameterType.HEART_RATE -> {
                sorted.filter { it.heartRate != null }.map {
                    val eval = HealthEvaluationHelper.evaluateHeartRate(it.heartRate)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.heartRate!!.toFloat(),
                        label = "${it.heartRate} bpm",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.BLOOD_PRESSURE -> {
                sorted.filter { it.systolic != null && it.diastolic != null }.map {
                    val eval = HealthEvaluationHelper.evaluateBloodPressure(it.systolic, it.diastolic)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.systolic!!.toFloat(),
                        secondaryValue = it.diastolic!!.toFloat(),
                        label = "${it.systolic}/${it.diastolic} mmHg",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.BLOOD_GLUCOSE -> {
                sorted.filter { it.bloodGlucose != null }
                    .filter { 
                        if (bloodGlucoseFilter == "ALL") true 
                        else if (bloodGlucoseFilter == "FASTING") it.bloodGlucoseType == "FASTING"
                        else it.bloodGlucoseType == "RANDOM"
                    }
                    .map {
                        val eval = HealthEvaluationHelper.evaluateBloodGlucose(it.bloodGlucose, it.bloodGlucoseType)
                        ChartPoint(
                            timestamp = it.timestamp,
                            value = it.bloodGlucose!!,
                            label = "${it.bloodGlucose} mg/dL (${if (it.bloodGlucoseType == "FASTING") "Puasa" else "Sewaktu"})",
                            isAbnormal = eval?.isAbnormal ?: false
                        )
                    }
            }
            HealthParameterType.URIC_ACID -> {
                sorted.filter { it.uricAcid != null }.map {
                    val eval = HealthEvaluationHelper.evaluateUricAcid(it.uricAcid)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.uricAcid!!,
                        label = "${it.uricAcid} mg/dL",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.TOTAL_CHOLESTEROL -> {
                sorted.filter { it.totalCholesterol != null }.map {
                    val eval = HealthEvaluationHelper.evaluateTotalCholesterol(it.totalCholesterol)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.totalCholesterol!!,
                        label = "${it.totalCholesterol} mg/dL",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.TRIGLYCERIDES -> {
                sorted.filter { it.triglycerides != null }.map {
                    val eval = HealthEvaluationHelper.evaluateTriglycerides(it.triglycerides)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.triglycerides!!,
                        label = "${it.triglycerides} mg/dL",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.KIDNEY_UREUM -> {
                sorted.filter { it.ureumBun != null }.map {
                    val eval = HealthEvaluationHelper.evaluateKidneyUreum(it.ureumBun)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.ureumBun!!,
                        label = "${it.ureumBun} mg/dL",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.KIDNEY_CREATININE -> {
                sorted.filter { it.creatinine != null }.map {
                    val eval = HealthEvaluationHelper.evaluateKidneyCreatinine(it.creatinine)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.creatinine!!,
                        label = "${it.creatinine} mg/dL",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.FIBRO_SCAN -> {
                sorted.filter { it.fibroScanKpa != null }.map {
                    val eval = HealthEvaluationHelper.evaluateFibroScan(it.fibroScanKpa)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.fibroScanKpa!!,
                        label = "${it.fibroScanKpa} kPa",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.HDL -> {
                sorted.filter { it.hdl != null }.map {
                    val eval = HealthEvaluationHelper.evaluateHdl(it.hdl)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.hdl!!,
                        label = "${it.hdl} mg/dL",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.LDL -> {
                sorted.filter { it.ldl != null }.map {
                    val eval = HealthEvaluationHelper.evaluateLdl(it.ldl)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.ldl!!,
                        label = "${it.ldl} mg/dL",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.SGOT -> {
                sorted.filter { it.sgot != null }.map {
                    val eval = HealthEvaluationHelper.evaluateSgot(it.sgot)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.sgot!!,
                        label = "${it.sgot} U/L",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
            HealthParameterType.SGPT -> {
                sorted.filter { it.sgpt != null }.map {
                    val eval = HealthEvaluationHelper.evaluateSgpt(it.sgpt)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.sgpt!!,
                        label = "${it.sgpt} U/L",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }
        }
    }

    var selectedPointIndex by remember(selectedParam, dataPoints) {
        mutableStateOf(if (dataPoints.isNotEmpty()) dataPoints.size - 1 else -1)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Parameter Filter Chips Row (Requirement 3: filter untuk memilih jenis tes kesehatan)
        Column {
            Text(
                text = "Pilih Parameter Tes Kesehatan:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.textTitle
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HealthParameterType.values().forEach { param ->
                    FilterChip(
                        selected = selectedParam == param,
                        onClick = {
                            onSelectParam(param)
                        },
                        label = { Text(param.title, fontSize = 12.sp, fontWeight = if (selectedParam == param) FontWeight.Bold else FontWeight.Medium) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("filter_chip_${param.name.lowercase()}")
                    )
                }
            }
            
            if (selectedParam == HealthParameterType.BLOOD_GLUCOSE) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = bloodGlucoseFilter == "ALL",
                        onClick = { bloodGlucoseFilter = "ALL" },
                        label = { Text("Semua Gula Darah", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = bloodGlucoseFilter == "FASTING",
                        onClick = { bloodGlucoseFilter = "FASTING" },
                        label = { Text("Hanya Puasa", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = bloodGlucoseFilter == "RANDOM",
                        onClick = { bloodGlucoseFilter = "RANDOM" },
                        label = { Text("Hanya Sewaktu", fontSize = 11.sp) }
                    )
                }
            }
        }

        if (dataPoints.isEmpty()) {
            // Empty State
            Card(
                colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardSurface),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AppTheme.colors.border, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(AppTheme.colors.cardBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = AppTheme.colors.cardBlueAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Belum Ada Data untuk ${selectedParam.title}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = AppTheme.colors.textTitle
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tambahkan catatan pemeriksaan baru untuk melihat visualisasi grafik tren.",
                        fontSize = 12.sp,
                        color = AppTheme.colors.textSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onOpenAddDialog,
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = BentoPrimaryIndigo
                        ),
                        modifier = Modifier.testTag("add_data_from_chart_empty")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Input Data Pemeriksaan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Active Chart Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BentoBorder, RoundedCornerShape(26.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Header of chart
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Grafik Tren: ${selectedParam.title}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = BentoNavyDark
                            )
                            Text(
                                text = "Standar Normal: ${selectedParam.normalRangeLabel}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BentoPrimaryIndigoLight
                            )
                        }

                        if (selectedParam == HealthParameterType.BLOOD_PRESSURE) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LegendItem(color = BentoPrimaryIndigoLight, label = "Sistolik")
                                LegendItem(color = BentoCardBlueAccent, label = "Diastolik")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Line Chart Canvas
                    InteractiveLineChart(
                        points = dataPoints,
                        parameterType = selectedParam,
                        selectedIndex = selectedPointIndex,
                        onPointSelected = { selectedPointIndex = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .testTag("health_line_chart")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Selected Point Detail Banner
                    val activeIndex = if (selectedPointIndex in dataPoints.indices) selectedPointIndex else dataPoints.lastIndex
                    if (activeIndex in dataPoints.indices) {
                        val activePoint = dataPoints[activeIndex]
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (activePoint.isAbnormal) BentoCardOrange else BentoCardBlue)
                                .border(1.dp, if (activePoint.isAbnormal) BentoCardOrangeAccent.copy(alpha = 0.3f) else BentoCardBlueAccent.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = fullDateFormat.format(Date(activePoint.timestamp)),
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = activePoint.label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (activePoint.isAbnormal) BentoCardOrangeText else BentoCardBlueText
                                    )
                                }

                                HealthStatusBadge(
                                    status = if (activePoint.isAbnormal) com.example.data.model.HealthStatusLevel.WARNING else com.example.data.model.HealthStatusLevel.NORMAL,
                                    label = if (activePoint.isAbnormal) "Di Luar Normal" else "Normal"
                                )
                            }
                        }
                    }
                }
            }

            // Summary Statistics Cards
            val values = dataPoints.map { it.value }
            val latestVal = values.lastOrNull() ?: 0f
            val avgVal = if (values.isNotEmpty()) values.average().toFloat() else 0f
            val maxVal = values.maxOrNull() ?: 0f
            val minVal = values.minOrNull() ?: 0f

            val trendDirection = if (values.size >= 2) {
                val diff = values.last() - values.first()
                when {
                    diff > 0.05f * values.first() -> "Meningkat"
                    diff < -0.05f * values.first() -> "Menurun"
                    else -> "Stabil"
                }
            } else "Stabil"

            Text(
                text = "Statistik & Ringkasan Analisis",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = BentoNavyDark
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Terkini",
                    value = String.format(Locale.US, "%.1f", latestVal),
                    unit = selectedParam.unit,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Rata-Rata",
                    value = String.format(Locale.US, "%.1f", avgVal),
                    unit = selectedParam.unit,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Tren",
                    value = trendDirection,
                    unit = "",
                    isTrend = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Tertinggi (Max)",
                    value = String.format(Locale.US, "%.1f", maxVal),
                    unit = selectedParam.unit,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Terendah (Min)",
                    value = String.format(Locale.US, "%.1f", minVal),
                    unit = selectedParam.unit,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun InteractiveLineChart(
    points: List<ChartPoint>,
    parameterType: HealthParameterType,
    selectedIndex: Int,
    onPointSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDualLine = parameterType == HealthParameterType.BLOOD_PRESSURE && points.any { it.secondaryValue != null }
    val dateFormat = remember { SimpleDateFormat("dd/MM", Locale.getDefault()) }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        val paddingLeft = 60f
                        val paddingRight = 40f
                        val width = size.width - paddingLeft - paddingRight
                        if (points.size > 1) {
                            val stepX = width / (points.size - 1)
                            val index = ((offset.x - paddingLeft + (stepX / 2f)) / stepX).toInt()
                            if (index in points.indices) {
                                onPointSelected(index)
                            }
                        } else if (points.size == 1) {
                            onPointSelected(0)
                        }
                    }
                }
        ) {
            val paddingLeft = 70f
            val paddingRight = 30f
            val paddingTop = 30f
            val paddingBottom = 40f

            val graphWidth = size.width - paddingLeft - paddingRight
            val graphHeight = size.height - paddingTop - paddingBottom

            // Determine Min and Max
            val allVals = mutableListOf<Float>()
            points.forEach {
                allVals.add(it.value)
                it.secondaryValue?.let { v2 -> allVals.add(v2) }
            }

            var minY = allVals.minOrNull() ?: 0f
            var maxY = allVals.maxOrNull() ?: 100f

            // Add headroom
            val margin = max((maxY - minY) * 0.2f, 10f)
            minY = max(0f, minY - margin)
            maxY += margin

            val yRange = if (maxY - minY == 0f) 1f else (maxY - minY)

            // Draw Horizontal Grid Lines & Y Axis Labels
            val gridCount = 4
            for (i in 0..gridCount) {
                val yVal = minY + (yRange / gridCount) * i
                val yPos = paddingTop + graphHeight - (i.toFloat() / gridCount) * graphHeight

                drawLine(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    start = Offset(paddingLeft, yPos),
                    end = Offset(size.width - paddingRight, yPos),
                    strokeWidth = 1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                )
            }

            fun getX(index: Int): Float {
                return if (points.size <= 1) {
                    paddingLeft + graphWidth / 2f
                } else {
                    paddingLeft + (index.toFloat() / (points.size - 1)) * graphWidth
                }
            }

            fun getY(value: Float): Float {
                return paddingTop + graphHeight - ((value - minY) / yRange) * graphHeight
            }

            // Draw primary line and gradient area
            val primaryPath = Path()
            val primaryAreaPath = Path()

            points.forEachIndexed { i, pt ->
                val x = getX(i)
                val y = getY(pt.value)
                if (i == 0) {
                    primaryPath.moveTo(x, y)
                    primaryAreaPath.moveTo(x, paddingTop + graphHeight)
                    primaryAreaPath.lineTo(x, y)
                } else {
                    primaryPath.lineTo(x, y)
                    primaryAreaPath.lineTo(x, y)
                }
            }

            if (points.isNotEmpty()) {
                val lastX = getX(points.lastIndex)
                primaryAreaPath.lineTo(lastX, paddingTop + graphHeight)
                primaryAreaPath.close()

                // Draw gradient under the curve
                drawPath(
                    path = primaryAreaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            BentoPrimaryIndigoLight.copy(alpha = 0.25f),
                            BentoPrimaryIndigoLight.copy(alpha = 0.02f)
                        ),
                        startY = paddingTop,
                        endY = paddingTop + graphHeight
                    )
                )

                // Draw main stroke line
                drawPath(
                    path = primaryPath,
                    color = BentoPrimaryIndigoLight,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Draw Secondary line (Diastolic) if applicable
            if (isDualLine) {
                val secondaryPath = Path()
                points.forEachIndexed { i, pt ->
                    pt.secondaryValue?.let { val2 ->
                        val x = getX(i)
                        val y = getY(val2)
                        if (i == 0) {
                            secondaryPath.moveTo(x, y)
                        } else {
                            secondaryPath.lineTo(x, y)
                        }
                    }
                }

                drawPath(
                    path = secondaryPath,
                    color = BentoCardBlueAccent,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Draw Points and Highlights
            points.forEachIndexed { i, pt ->
                val x = getX(i)
                val y = getY(pt.value)
                val isSelected = i == selectedIndex

                // Primary point dot
                val dotColor = if (pt.isAbnormal) StatusDanger else BentoPrimaryIndigoLight
                drawCircle(
                    color = Color.White,
                    radius = if (isSelected) 7.dp.toPx() else 4.dp.toPx(),
                    center = Offset(x, y)
                )
                drawCircle(
                    color = dotColor,
                    radius = if (isSelected) 5.dp.toPx() else 3.dp.toPx(),
                    center = Offset(x, y)
                )

                // Secondary point dot if applicable
                pt.secondaryValue?.let { val2 ->
                    val y2 = getY(val2)
                    drawCircle(
                        color = Color.White,
                        radius = if (isSelected) 6.dp.toPx() else 3.5.dp.toPx(),
                        center = Offset(x, y2)
                    )
                    drawCircle(
                        color = BentoCardBlueAccent,
                        radius = if (isSelected) 4.5.dp.toPx() else 2.5.dp.toPx(),
                        center = Offset(x, y2)
                    )
                }

                // If selected, draw vertical indicator line
                if (isSelected) {
                    drawLine(
                        color = BentoPrimaryIndigoLight.copy(alpha = 0.5f),
                        start = Offset(x, paddingTop),
                        end = Offset(x, paddingTop + graphHeight),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    unit: String,
    isTrend: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, BentoBorder, RoundedCornerShape(18.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isTrend) {
                    val icon = when (value) {
                        "Meningkat" -> Icons.AutoMirrored.Filled.TrendingUp
                        "Menurun" -> Icons.AutoMirrored.Filled.TrendingDown
                        else -> Icons.AutoMirrored.Filled.TrendingFlat
                    }
                    val iconColor = when (value) {
                        "Meningkat" -> StatusDanger
                        "Menurun" -> StatusNormal
                        else -> BentoPrimaryIndigoLight
                    }
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = value,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = BentoNavyDark
                )
                if (unit.isNotBlank()) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = unit,
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
