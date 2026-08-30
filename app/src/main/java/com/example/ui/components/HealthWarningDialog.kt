package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HealthStatusLevel
import com.example.data.model.OverallRecordEvaluation
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer

@Composable
fun HealthWarningDialog(
    evaluation: OverallRecordEvaluation,
    onDismiss: () -> Unit
) {
    val abnormalList = evaluation.evaluations.filter { it.isAbnormal }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("health_warning_dialog"),
        icon = {
            BoxIcon(isDanger = evaluation.overallStatus == HealthStatusLevel.DANGER_HIGH || evaluation.overallStatus == HealthStatusLevel.DANGER_LOW)
        },
        title = {
            Text(
                text = "Peringatan Nilai Di Luar Batas Normal",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ditemukan ${abnormalList.size} parameter yang memerlukan perhatian medis atau penyesuaian gaya hidup:",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                abnormalList.forEach { item ->
                    val isDanger = item.status == HealthStatusLevel.DANGER_HIGH || item.status == HealthStatusLevel.DANGER_LOW
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDanger) StatusDangerContainer else StatusWarningContainer
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.parameterType.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isDanger) StatusDanger else StatusWarning
                                )
                                Text(
                                    text = item.statusLabel,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = if (isDanger) StatusDanger else StatusWarning
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Hasil: ${item.displayValue}",
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.message,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Catatan: Peringatan ini bersifat informatif. Harap konsultasikan ke dokter atau fasilitas kesehatan terdekat untuk evaluasi lanjutan.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (evaluation.overallStatus == HealthStatusLevel.DANGER_HIGH) StatusDanger else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("dismiss_warning_button")
            ) {
                Text("Saya Mengerti")
            }
        }
    )
}

@Composable
private fun BoxIcon(isDanger: Boolean) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (isDanger) StatusDangerContainer else StatusWarningContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.WarningAmber,
            contentDescription = null,
            tint = if (isDanger) StatusDanger else StatusWarning,
            modifier = Modifier.size(28.dp)
        )
    }
}
