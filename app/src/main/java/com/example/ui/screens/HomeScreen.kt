package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HealthRecord
import com.example.data.model.HealthStatusLevel
import com.example.ui.components.HealthStatusBadge
import com.example.ui.theme.AppTheme
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCardBlue
import com.example.ui.theme.BentoCardBlueAccent
import com.example.ui.theme.BentoCardBlueText
import com.example.ui.theme.BentoCardEmerald
import com.example.ui.theme.BentoCardEmeraldAccent
import com.example.ui.theme.BentoCardEmeraldText
import com.example.ui.theme.BentoCardOrange
import com.example.ui.theme.BentoCardOrangeAccent
import com.example.ui.theme.BentoCardOrangeText
import com.example.ui.theme.BentoCardPurple
import com.example.ui.theme.BentoCardPurpleAccent
import com.example.ui.theme.BentoCardPurpleText
import com.example.ui.theme.BentoNavyDark
import com.example.ui.theme.BentoPrimaryIndigo
import com.example.ui.theme.BentoPrimaryIndigoLight
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusNormal
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.HealthEvaluationHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    records: List<HealthRecord>,
    latestRecord: HealthRecord?,
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    onOpenAddDialog: () -> Unit,
    onEditRecord: (HealthRecord) -> Unit,
    onDeleteRecord: (HealthRecord) -> Unit,
    onNavigateToTrend: () -> Unit,
    onNavigateToPdf: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onOpenReminderDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID")) }
    var recordToDelete by remember { mutableStateOf<HealthRecord?>(null) }
    var showNormalGuide by remember { mutableStateOf(false) }

    // Delete confirmation modal
    recordToDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = { Text("Hapus Catatan Ini?", fontWeight = FontWeight.Bold) },
            text = { Text("Rekam pemeriksaan tanggal ${dateFormat.format(Date(record.timestamp))} akan dihapus dari Room database.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRecord(record)
                        recordToDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_item_button")
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize().background(AppTheme.colors.background)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                // Top Welcome Bento Header
                TopHeaderCard(
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = onToggleDarkMode,
                    onOpenReminderDialog = onOpenReminderDialog,
                    recordCount = records.size
                )
            }

            // Latest Checkup Bento Grid
            item {
                if (latestRecord != null) {
                    LatestCheckupBentoCard(
                        record = latestRecord,
                        onViewTrends = onNavigateToTrend
                    )
                } else {
                    EmptyHeroBentoCard(
                        onOpenAddDialog = onOpenAddDialog
                    )
                }
            }

            // Quick Actions Bento Row
            item {
                QuickActionsBentoRow(
                    onNavigateToTrend = onNavigateToTrend,
                    onNavigateToPdf = onNavigateToPdf,
                    onNavigateToBackup = onNavigateToBackup
                )
            }

            // Reference Normal Range Bento Accordion
            item {
                NormalReferenceBentoCard(
                    isExpanded = showNormalGuide,
                    onToggleExpand = { showNormalGuide = !showNormalGuide }
                )
            }

            // Section Header: Riwayat Pemeriksaan
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Riwayat Rekam Medis (${records.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = AppTheme.colors.textTitle
                    )
                    if (records.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppTheme.colors.cardSurface)
                                .border(1.dp, AppTheme.colors.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Terbaru ke Lama",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = AppTheme.colors.textSecondary
                            )
                        }
                    }
                }
            }

            if (records.isEmpty()) {
                item {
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
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum Ada Riwayat",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = AppTheme.colors.textTitle
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tekan tombol + di bawah untuk mulai mencatat hasil cek lab Anda.",
                                fontSize = 12.sp,
                                color = AppTheme.colors.textSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(records, key = { it.id }) { record ->
                    HealthRecordItemBentoCard(
                        record = record,
                        onEdit = { onEditRecord(record) },
                        onDelete = { recordToDelete = record }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Floating Action Button with Bento modern pill styling
        FloatingActionButton(
            onClick = onOpenAddDialog,
            containerColor = BentoPrimaryIndigo,
            contentColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("fab_add_record")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = "Input Data")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Input Data", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun TopHeaderCard(
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onOpenReminderDialog: () -> Unit,
    recordCount: Int
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardSurface),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AppTheme.colors.border, RoundedCornerShape(24.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppTheme.colors.cardBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = null,
                        tint = AppTheme.colors.cardBlueAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Catatan Kesehatan",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = AppTheme.colors.textTitle
                    )
                    Text(
                        text = "Bento Health Monitor (7 Parameter)",
                        fontSize = 12.sp,
                        color = AppTheme.colors.textSecondary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Dark / Light Mode Toggle Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AppTheme.colors.cardSurfaceVariant)
                        .border(1.dp, AppTheme.colors.border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier.testTag("toggle_dark_mode_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkMode) "Beralih ke Mode Terang" else "Beralih ke Mode Gelap",
                            tint = if (isDarkMode) Color(0xFFFBBF24) else Color(0xFF6366F1),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Reminder Notification Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AppTheme.colors.cardSurfaceVariant)
                        .border(1.dp, AppTheme.colors.border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onOpenReminderDialog,
                        modifier = Modifier.testTag("header_reminder_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Pengingat",
                            tint = BentoPrimaryIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LatestCheckupBentoCard(
    record: HealthRecord,
    onViewTrends: () -> Unit
) {
    val eval = remember(record) { HealthEvaluationHelper.evaluateRecord(record) }
    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID")) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BentoBorder, RoundedCornerShape(26.dp))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Bento Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pemeriksaan Terakhir",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = BentoNavyDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateFormat.format(Date(record.timestamp)),
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                HealthStatusBadge(
                    status = eval.overallStatus,
                    label = if (eval.hasAbnormal) "${eval.abnormalCount} Abnormal" else "Semua Normal"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bento Grid parameter tiles
            // Tile 1: Blood Pressure & Glucose (2 Columns)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Blood Pressure Bento
                BentoMetricTile(
                    title = "Tekanan Darah & Nadi",
                    value = if (record.systolic != null && record.diastolic != null) "${record.systolic}/${record.diastolic}" + (if (record.heartRate != null) " | ${record.heartRate}" else "") else if (record.heartRate != null) "${record.heartRate}" else "-",
                    unit = if (record.systolic != null) "mmHg" + (if (record.heartRate != null) " / bpm" else "") else if (record.heartRate != null) "bpm" else "",
                    containerColor = BentoCardBlue,
                    textColor = BentoCardBlueText,
                    accentColor = BentoCardBlueAccent,
                    isAbnormal = (eval.evaluations.find { it.parameterType.name == "BLOOD_PRESSURE" }?.isAbnormal == true) || (eval.evaluations.find { it.parameterType.name == "HEART_RATE" }?.isAbnormal == true),
                    statusText = eval.evaluations.find { it.parameterType.name == "BLOOD_PRESSURE" }?.statusLabel ?: eval.evaluations.find { it.parameterType.name == "HEART_RATE" }?.statusLabel ?: "Normal",
                    modifier = Modifier.weight(1f)
                )

                // Blood Glucose Bento
                BentoMetricTile(
                    title = "Gula Darah (${if (record.bloodGlucoseType == "FASTING") "Puasa" else "Sewaktu"})",
                    value = record.bloodGlucose?.toString() ?: "-",
                    unit = "mg/dL",
                    containerColor = BentoCardOrange,
                    textColor = BentoCardOrangeText,
                    accentColor = BentoCardOrangeAccent,
                    isAbnormal = eval.evaluations.find { it.parameterType.name.startsWith("BLOOD_GLUCOSE") }?.isAbnormal == true,
                    statusText = eval.evaluations.find { it.parameterType.name.startsWith("BLOOD_GLUCOSE") }?.statusLabel ?: "Normal",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tile 2: Uric Acid & Kidney Function (2 Columns)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Uric Acid Bento
                BentoMetricTile(
                    title = "Asam Urat",
                    value = record.uricAcid?.toString() ?: "-",
                    unit = "mg/dL",
                    containerColor = BentoCardEmerald,
                    textColor = BentoCardEmeraldText,
                    accentColor = BentoCardEmeraldAccent,
                    isAbnormal = eval.evaluations.find { it.parameterType.name == "URIC_ACID" }?.isAbnormal == true,
                    statusText = eval.evaluations.find { it.parameterType.name == "URIC_ACID" }?.statusLabel ?: "Normal",
                    modifier = Modifier.weight(1f)
                )

                // Kidney Function Bento
                BentoMetricTile(
                    title = "Ginjal (U/Cr)",
                    value = "${record.ureumBun ?: "-"}/${record.creatinine ?: "-"}",
                    unit = "mg/dL",
                    containerColor = BentoCardPurple,
                    textColor = BentoCardPurpleText,
                    accentColor = BentoCardPurpleAccent,
                    isAbnormal = eval.evaluations.find { it.parameterType.name.startsWith("KIDNEY") }?.isAbnormal == true,
                    statusText = eval.evaluations.find { it.parameterType.name.startsWith("KIDNEY") }?.statusLabel ?: "Normal",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tile 3: Lipid Profile & FibroScan Row (3 mini chips)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BentoMiniChip(
                    label = "Kolesterol",
                    value = if (record.totalCholesterol != null) "${record.totalCholesterol}" else "-",
                    unit = "mg/dL",
                    modifier = Modifier.weight(1f)
                )
                BentoMiniChip(
                    label = "HDL",
                    value = if (record.hdl != null) "${record.hdl}" else "-",
                    unit = "mg/dL",
                    modifier = Modifier.weight(1f)
                )
                BentoMiniChip(
                    label = "LDL",
                    value = if (record.ldl != null) "${record.ldl}" else "-",
                    unit = "mg/dL",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BentoMiniChip(
                    label = "Trigliserida",
                    value = if (record.triglycerides != null) "${record.triglycerides}" else "-",
                    unit = "mg/dL",
                    modifier = Modifier.weight(1f)
                )
                BentoMiniChip(
                    label = "SGOT/PT",
                    value = if (record.sgot != null || record.sgpt != null) "${record.sgot ?: "-"}/${record.sgpt ?: "-"}" else "-",
                    unit = "U/L",
                    modifier = Modifier.weight(1f)
                )
                BentoMiniChip(
                    label = "FibroScan",
                    value = if (record.fibroScanKpa != null) "${record.fibroScanKpa}" else "-",
                    unit = "kPa",
                    modifier = Modifier.weight(1f)
                )
            }

            if (record.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BentoBackground)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Catatan: \"${record.notes}\"",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoMetricTile(
    title: String,
    value: String,
    unit: String,
    containerColor: Color,
    textColor: Color,
    accentColor: Color,
    isAbnormal: Boolean,
    statusText: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .padding(14.dp)
    ) {
        Column {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = textColor
                )
                Text(
                    text = unit,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = statusText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAbnormal) StatusDanger else StatusNormal
                )
            }
        }
    }
}

@Composable
private fun BentoMiniChip(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BentoBackground)
            .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = BentoNavyDark
            )
            Text(
                text = unit,
                fontSize = 9.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyHeroBentoCard(
    onOpenAddDialog: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardSurface),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AppTheme.colors.border, RoundedCornerShape(26.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(AppTheme.colors.cardBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = AppTheme.colors.cardBlueAccent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Mulai Rekam Kesehatan Anda",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = AppTheme.colors.textTitle
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Pantau 7 parameter penting: Tekanan Darah, Gula Darah, Asam Urat, Kolesterol, Trigliserida, Ginjal, dan FibroScan dengan penyimpanan Room Database lokal.",
                fontSize = 12.sp,
                color = AppTheme.colors.textSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onOpenAddDialog,
                shape = RoundedCornerShape(16.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = BentoPrimaryIndigo
                ),
                modifier = Modifier.testTag("empty_hero_add_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Input Data Pemeriksaan Baru", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QuickActionsBentoRow(
    onNavigateToTrend: () -> Unit,
    onNavigateToPdf: () -> Unit,
    onNavigateToBackup: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionBentoCard(
            title = "Grafik Tren",
            icon = Icons.Default.Analytics,
            containerColor = BentoCardBlue,
            iconColor = BentoCardBlueAccent,
            onClick = onNavigateToTrend,
            modifier = Modifier
                .weight(1f)
                .testTag("quick_action_trend")
        )
        QuickActionBentoCard(
            title = "Laporan PDF",
            icon = Icons.Default.PictureAsPdf,
            containerColor = BentoCardPurple,
            iconColor = BentoCardPurpleAccent,
            onClick = onNavigateToPdf,
            modifier = Modifier
                .weight(1f)
                .testTag("quick_action_pdf")
        )
        QuickActionBentoCard(
            title = "Backup JSON",
            icon = Icons.Default.CloudSync,
            containerColor = BentoCardEmerald,
            iconColor = BentoCardEmeraldAccent,
            onClick = onNavigateToBackup,
            modifier = Modifier
                .weight(1f)
                .testTag("quick_action_backup")
        )
    }
}

@Composable
private fun QuickActionBentoCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .border(1.dp, BentoBorder, RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = BentoNavyDark
            )
        }
    }
}

@Composable
private fun NormalReferenceBentoCard(
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BentoBorder, RoundedCornerShape(22.dp))
            .clickable { onToggleExpand() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BentoCardBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            tint = BentoCardBlueAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Panduan Rentang Nilai Normal Medis",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = BentoNavyDark
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoReferenceGuideRow("Tekanan Darah", "< 120 / < 80 mmHg (Normal)")
                    BentoReferenceGuideRow("Gula Darah Puasa", "70 - 99 mg/dL (Normal) | ≥126 mg/dL (Diabetes)")
                    BentoReferenceGuideRow("Gula Darah Sewaktu", "< 140 mg/dL (Normal) | ≥200 mg/dL (Diabetes)")
                    BentoReferenceGuideRow("Asam Urat", "3.4 - 7.0 mg/dL (Pria) / 2.4 - 6.0 mg/dL (Wanita)")
                    BentoReferenceGuideRow("Kolesterol Total", "< 200 mg/dL (Normal) | ≥240 mg/dL (Tinggi)")
                    BentoReferenceGuideRow("Trigliserida", "< 150 mg/dL (Normal) | ≥200 mg/dL (Tinggi)")
                    BentoReferenceGuideRow("Kesehatan Ginjal", "Ureum 15-45 (BUN 7-20) | Kreatinin 0.6-1.2 mg/dL")
                    BentoReferenceGuideRow("Fibro Scan Hati", "2.0 - 7.0 kPa (F0-F1 Normal) | ≥12.5 kPa (Sirosis F4)")
                }
            }
        }
    }
}

@Composable
private fun BentoReferenceGuideRow(title: String, normalText: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BentoBackground)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = BentoNavyDark)
            Text(normalText, fontSize = 10.sp, color = BentoPrimaryIndigoLight, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HealthRecordItemBentoCard(
    record: HealthRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val eval = remember(record) { HealthEvaluationHelper.evaluateRecord(record) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BentoBorder, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = dateFormat.format(Date(record.timestamp)),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = BentoNavyDark
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    HealthStatusBadge(
                        status = eval.overallStatus,
                        label = if (eval.hasAbnormal) "${eval.abnormalCount} Abnormal" else "Normal"
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp), tint = BentoPrimaryIndigoLight)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", modifier = Modifier.size(16.dp), tint = StatusDanger)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Values modular bento rows
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (record.systolic != null && record.diastolic != null) {
                    BentoMetricLine("Tekanan Darah", "${record.systolic}/${record.diastolic} mmHg")
                }
                if (record.bloodGlucose != null) {
                    BentoMetricLine("Gula Darah", "${record.bloodGlucose} mg/dL (${if (record.bloodGlucoseType == "FASTING") "Puasa" else "Sewaktu"})")
                }
                if (record.uricAcid != null) {
                    BentoMetricLine("Asam Urat", "${record.uricAcid} mg/dL")
                }
                if (record.totalCholesterol != null) {
                    BentoMetricLine("Kolesterol Total", "${record.totalCholesterol} mg/dL")
                }
                if (record.triglycerides != null) {
                    BentoMetricLine("Trigliserida", "${record.triglycerides} mg/dL")
                }
                if (record.ureumBun != null || record.creatinine != null) {
                    val ureumStr = if (record.ureumBun != null) "U: ${record.ureumBun}" else ""
                    val creatStr = if (record.creatinine != null) "Cr: ${record.creatinine}" else ""
                    BentoMetricLine("Ginjal", "$ureumStr $creatStr mg/dL".trim())
                }
                if (record.fibroScanKpa != null) {
                    BentoMetricLine("Fibro Scan", "${record.fibroScanKpa} kPa")
                }
            }

            if (record.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BentoBackground)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Catatan: ${record.notes}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoMetricLine(label: String, value: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BentoBackground)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BentoNavyDark)
        }
    }
}
