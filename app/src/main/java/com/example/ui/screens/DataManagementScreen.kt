package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.ui.BackupRestoreState
import com.example.ui.theme.AppTheme
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCardBlue
import com.example.ui.theme.BentoCardBlueAccent
import com.example.ui.theme.BentoCardEmerald
import com.example.ui.theme.BentoCardEmeraldAccent
import com.example.ui.theme.BentoNavyDark
import com.example.ui.theme.BentoPrimaryIndigo
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DataManagementScreen(
    recordCount: Int,
    state: BackupRestoreState,
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    onExportBackup: (Uri) -> Unit,
    onImportRestore: (Uri, Boolean) -> Unit,
    onResetState: () -> Unit,
    onPopulateSampleData: () -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var restoreModeReplace by remember { mutableStateOf(false) }

    // SAF Document Creator (Backup Export)
    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportBackup(uri)
        }
    }

    // SAF Document Picker (Restore Import)
    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
        }
    }

    // Confirmation dialog for Restore merge vs replace
    if (pendingRestoreUri != null) {
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = { Text("Pilih Metode Pemulihan Data", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Bagaimana Anda ingin memasukkan data dari file JSON ke Room Database?",
                        fontSize = 13.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = !restoreModeReplace,
                            onClick = { restoreModeReplace = false }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("Gabungkan (Merge)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Menambahkan catatan baru tanpa menghapus data lama.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = restoreModeReplace,
                            onClick = { restoreModeReplace = true }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("Gantikan (Replace)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StatusDanger)
                            Text("Hapus semua data saat ini dan ganti seluruhnya dari file backup.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val uri = pendingRestoreUri
                        pendingRestoreUri = null
                        if (uri != null) {
                            onImportRestore(uri, restoreModeReplace)
                        }
                    },
                    modifier = Modifier.testTag("confirm_restore_button")
                ) {
                    Text("Mulai Pulihkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreUri = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Confirmation dialog for Delete All
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Hapus Seluruh Data?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Semua ($recordCount) catatan kesehatan di database lokal akan dihapus secara permanen. Tindakan ini tidak dapat dibatalkan kecuali Anda memiliki file backup.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusDanger),
                    modifier = Modifier.testTag("confirm_delete_all_button")
                ) {
                    Text("Hapus Permanen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Theme & Appearance Card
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
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AppTheme.colors.cardPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = if (isDarkMode) Color(0xFFC084FC) else Color(0xFF7E22CE),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Tema Tampilan (Dark / Light)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = AppTheme.colors.textTitle
                        )
                        Text(
                            text = if (isDarkMode) "Mode Gelap Aktif" else "Mode Terang Aktif",
                            fontSize = 12.sp,
                            color = AppTheme.colors.textSecondary
                        )
                    }
                }

                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { onToggleDarkMode() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF818CF8),
                        checkedTrackColor = Color(0xFF312E81)
                    ),
                    modifier = Modifier.testTag("theme_dark_mode_switch")
                )
            }
        }

        // Status banner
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
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppTheme.colors.cardBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = null,
                        tint = AppTheme.colors.cardBlueAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Status Database Lokal (Room)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = AppTheme.colors.textTitle
                    )
                    Text(
                        text = "Total Data Tersimpan: $recordCount catatan pemeriksaan",
                        fontSize = 12.sp,
                        color = AppTheme.colors.textSecondary
                    )
                }
            }
        }

        // Operation state info
        when (state) {
            is BackupRestoreState.Processing -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardBlue),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Sedang memproses berkas JSON...", fontSize = 13.sp, color = AppTheme.colors.textTitle)
                    }
                }
            }
            is BackupRestoreState.Success -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AppTheme.colors.cardEmerald),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(state.message, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AppTheme.colors.textTitle)
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(onClick = onResetState) {
                            Text("Tutup", fontSize = 12.sp)
                        }
                    }
                }
            }
            is BackupRestoreState.Error -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(state.message, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(onClick = onResetState) {
                            Text("Tutup", fontSize = 12.sp)
                        }
                    }
                }
            }
            BackupRestoreState.Idle -> {}
        }

        // Backup Card (Requirement 4: Backup ke .json via SAF)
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
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppTheme.colors.cardEmerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            tint = AppTheme.colors.cardEmeraldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "1. Cadangkan Data (Backup JSON)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = AppTheme.colors.textTitle
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Konversi seluruh rekam medis dari Room Database menjadi file .json berformat standar dan simpan ke folder pilihan Anda melalui Storage Access Framework (SAF).",
                    fontSize = 12.sp,
                    color = AppTheme.colors.textSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val fileName = "HealthRecord_Backup_${SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())}.json"
                        backupLauncher.launch(fileName)
                    },
                    enabled = recordCount > 0,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimaryIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_json_button")
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ekspor ke File .JSON (SAF)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Restore Card (Requirement 4: Restore dari .json via SAF)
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
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppTheme.colors.cardBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            tint = AppTheme.colors.cardBlueAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "2. Pulihkan Data (Restore JSON)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = AppTheme.colors.textTitle
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Pilih file .json cadangan kesehatan yang pernah diekspor sebelumnya untuk dimasukkan kembali ke Room Database lokal.",
                    fontSize = 12.sp,
                    color = AppTheme.colors.textSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        restoreLauncher.launch(arrayOf("application/json", "text/*"))
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimaryIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restore_json_button")
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pilih File .JSON & Pulihkan (SAF)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Fast actions & utilities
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
                    text = "3. Alat Uji & Pemeliharaan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = AppTheme.colors.textTitle
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onPopulateSampleData,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("populate_sample_data_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Muat 7 Data Simulasi Rekam Medis", fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { showDeleteConfirmDialog = true },
                    enabled = recordCount > 0,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDanger),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_all_records_button")
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp), tint = StatusDanger)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Hapus Seluruh Data di Room Database", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
