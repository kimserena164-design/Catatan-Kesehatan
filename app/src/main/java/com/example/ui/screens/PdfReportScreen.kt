package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HealthRecord
import com.example.ui.PdfExportState
import com.example.ui.theme.AppTheme
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCardPurple
import com.example.ui.theme.BentoCardPurpleAccent
import com.example.ui.theme.BentoNavyDark
import com.example.ui.theme.BentoPrimaryIndigo
import com.example.ui.theme.BentoPrimaryIndigoLight
import com.example.ui.theme.StatusNormal
import com.example.ui.theme.TextSecondary
import com.example.util.PdfExportHelper

@Composable
fun PdfReportScreen(
    records: List<HealthRecord>,
    patientName: String,
    onPatientNameChange: (String) -> Unit,
    pdfState: PdfExportState,
    onGeneratePdf: (String) -> Unit,
    onResetPdfState: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputName by remember(patientName) { mutableStateOf(patientName) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Card
        Card(
            colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardSurface),
            shape = RoundedCornerShape(26.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AppTheme.colors.border, RoundedCornerShape(26.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AppTheme.colors.cardPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = AppTheme.colors.cardPurpleAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Ekspor Laporan PDF Medis",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = AppTheme.colors.textTitle
                        )
                        Text(
                            text = "Dokumen tabel riwayat rapi berbasis Android PdfDocument",
                            fontSize = 12.sp,
                            color = AppTheme.colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = inputName,
                    onValueChange = {
                        inputName = it
                        onPatientNameChange(it)
                    },
                    label = { Text("Nama Pengguna / Pasien pada Laporan") },
                    placeholder = { Text("Contoh: Serena Kim / Dr. Budi") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_pdf_patient_name"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Data yang Dicetak:",
                        fontSize = 13.sp,
                        color = AppTheme.colors.textSecondary
                    )
                    Text(
                        text = "${records.size} Catatan Pemeriksaan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = BentoPrimaryIndigoLight
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { onGeneratePdf(inputName.trim().ifEmpty { "Pengguna" }) },
                    enabled = records.isNotEmpty() && pdfState !is PdfExportState.Generating,
                    shape = RoundedCornerShape(16.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = BentoPrimaryIndigo
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_pdf_button")
                ) {
                    if (pdfState is PdfExportState.Generating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Membuat Dokumen PDF...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buat Laporan PDF Sekarang", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Result Card when PDF is ready
        when (pdfState) {
            is PdfExportState.Success -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardSurface),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AppTheme.colors.border, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = StatusNormal,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Laporan PDF Siap Dicetak & Dibagikan!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = AppTheme.colors.textTitle
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Berkas: ${pdfState.file.name} (${pdfState.file.length() / 1024} KB)",
                            fontSize = 12.sp,
                            color = AppTheme.colors.textSecondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { PdfExportHelper.openPdf(context, pdfState.file) },
                                shape = RoundedCornerShape(14.dp),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = BentoPrimaryIndigo
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_pdf_button")
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Buka / Cetak", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { PdfExportHelper.sharePdf(context, pdfState.file) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_pdf_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Bagikan", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            is PdfExportState.Error -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = pdfState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(onClick = onResetPdfState) {
                            Text("Tutup", fontSize = 12.sp)
                        }
                    }
                }
            }
            else -> {}
        }

        // PDF Features summary Bento Card
        Card(
            colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardSurface),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AppTheme.colors.border, RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Isi Format Laporan PDF Medis:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = AppTheme.colors.textTitle
                )
                Spacer(modifier = Modifier.height(10.dp))
                PdfFeatureRow("Kop Resmi & Metadata", "Judul, nama pengguna/pasien, dan tanggal pencetakan.")
                PdfFeatureRow("Panduan Rujukan Medis", "Tabel batas normal untuk TD, Gula, Asam Urat, Lipid, Ginjal, dan FibroScan.")
                PdfFeatureRow("Tabel Rekam Kronologis", "Zebra-striped table terstruktur dengan indikator status kesehatan.")
                PdfFeatureRow("Siap Cetak & Kirim", "Dapat langsung dicetak ke printer nirkabel via Android Print Service atau dibagikan ke dokter via WhatsApp/Email.")
            }
        }
    }
}

@Composable
private fun PdfFeatureRow(title: String, desc: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppTheme.colors.cardSurfaceVariant)
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = BentoPrimaryIndigoLight,
                modifier = Modifier
                    .size(18.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AppTheme.colors.textTitle)
                Text(desc, fontSize = 11.sp, color = AppTheme.colors.textSecondary)
            }
        }
    }
}
