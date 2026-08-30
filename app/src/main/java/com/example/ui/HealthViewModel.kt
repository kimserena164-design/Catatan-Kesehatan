package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.HealthRepository
import com.example.data.model.HealthParameterType
import com.example.data.model.HealthRecord
import com.example.data.model.OverallRecordEvaluation
import com.example.util.HealthEvaluationHelper
import com.example.util.HealthReminderScheduler
import com.example.util.HealthThresholdHelper
import com.example.util.JsonBackupHelper
import com.example.util.PdfExportHelper
import com.example.util.SafetyCheckSummary
import com.example.util.SafetyEvaluation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

sealed interface PdfExportState {
    data object Idle : PdfExportState
    data object Generating : PdfExportState
    data class Success(val file: File) : PdfExportState
    data class Error(val message: String) : PdfExportState
}

sealed interface BackupRestoreState {
    data object Idle : BackupRestoreState
    data object Processing : BackupRestoreState
    data class Success(val message: String) : BackupRestoreState
    data class Error(val message: String) : BackupRestoreState
}

class HealthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HealthRepository
    private val sharedPrefs = application.getSharedPreferences("health_app_prefs", Context.MODE_PRIVATE)

    private val _isDarkMode = MutableStateFlow(sharedPrefs.getBoolean("dark_mode_enabled", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = HealthRepository(database.healthRecordDao())
    }

    val allRecords: StateFlow<List<HealthRecord>> = repository.allRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chronologicalRecords: StateFlow<List<HealthRecord>> = repository.chronologicalRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestRecord: StateFlow<HealthRecord?> = repository.latestRecord
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _selectedChartParameter = MutableStateFlow(HealthParameterType.BLOOD_PRESSURE)
    val selectedChartParameter: StateFlow<HealthParameterType> = _selectedChartParameter.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _abnormalWarningModal = MutableStateFlow<OverallRecordEvaluation?>(null)
    val abnormalWarningModal: StateFlow<OverallRecordEvaluation?> = _abnormalWarningModal.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _pdfState = MutableStateFlow<PdfExportState>(PdfExportState.Idle)
    val pdfState: StateFlow<PdfExportState> = _pdfState.asStateFlow()

    private val _backupRestoreState = MutableStateFlow<BackupRestoreState>(BackupRestoreState.Idle)
    val backupRestoreState: StateFlow<BackupRestoreState> = _backupRestoreState.asStateFlow()

    private val _patientName = MutableStateFlow("Pengguna")
    val patientName: StateFlow<String> = _patientName.asStateFlow()

    private val _isReminderEnabled = MutableStateFlow(true)
    val isReminderEnabled: StateFlow<Boolean> = _isReminderEnabled.asStateFlow()

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun selectChartParameter(param: HealthParameterType) {
        _selectedChartParameter.value = param
    }

    fun setPatientName(name: String) {
        _patientName.value = name
    }

    fun toggleDarkMode() {
        val newMode = !_isDarkMode.value
        _isDarkMode.value = newMode
        sharedPrefs.edit().putBoolean("dark_mode_enabled", newMode).apply()
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        sharedPrefs.edit().putBoolean("dark_mode_enabled", enabled).apply()
    }

    fun clearAbnormalWarning() {
        _abnormalWarningModal.value = null
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun checkSafety(record: HealthRecord): SafetyCheckSummary {
        return HealthThresholdHelper.checkHealthRecordSafety(record)
    }

    fun checkParameterSafety(
        paramType: HealthParameterType,
        val1: Float?,
        val2: Float? = null,
        extraType: String = ""
    ): SafetyEvaluation? {
        return when (paramType) {
            HealthParameterType.BLOOD_PRESSURE -> HealthThresholdHelper.checkBloodPressureSafety(val1?.toInt(), val2?.toInt())
            HealthParameterType.BLOOD_GLUCOSE -> HealthThresholdHelper.checkBloodGlucoseSafety(val1, extraType.ifEmpty { "FASTING" })
            HealthParameterType.URIC_ACID -> HealthThresholdHelper.checkUricAcidSafety(val1)
            HealthParameterType.TOTAL_CHOLESTEROL -> HealthThresholdHelper.checkTotalCholesterolSafety(val1)
            HealthParameterType.TRIGLYCERIDES -> HealthThresholdHelper.checkTriglyceridesSafety(val1)
            HealthParameterType.KIDNEY_UREUM -> HealthThresholdHelper.checkKidneyUreumSafety(val1)
            HealthParameterType.KIDNEY_CREATININE -> HealthThresholdHelper.checkKidneyCreatinineSafety(val1)
            HealthParameterType.FIBRO_SCAN -> HealthThresholdHelper.checkFibroScanSafety(val1)
        }
    }

    fun saveRecord(record: HealthRecord, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val safetySummary = HealthThresholdHelper.checkHealthRecordSafety(record)
            val evaluation = HealthEvaluationHelper.evaluateRecord(record)
            repository.insert(record)

            if (safetySummary.hasOutOfRangeValues) {
                _abnormalWarningModal.value = evaluation
                _snackbarMessage.value = safetySummary.snackbarMessage
            } else {
                _snackbarMessage.value = safetySummary.snackbarMessage
            }
            onComplete()
        }
    }

    fun updateRecord(record: HealthRecord) {
        viewModelScope.launch {
            repository.update(record)
            _snackbarMessage.value = "Data berhasil diperbarui."
        }
    }

    fun deleteRecord(record: HealthRecord) {
        viewModelScope.launch {
            repository.delete(record)
            _snackbarMessage.value = "Data berhasil dihapus."
        }
    }

    fun deleteAllRecords() {
        viewModelScope.launch {
            repository.deleteAll()
            _snackbarMessage.value = "Semua data rekam medis telah dihapus."
        }
    }

    fun exportBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _backupRestoreState.value = BackupRestoreState.Processing
            val records = allRecords.value
            if (records.isEmpty()) {
                _backupRestoreState.value = BackupRestoreState.Error("Tidak ada data untuk dibackup.")
                return@launch
            }
            val success = JsonBackupHelper.writeBackupToUri(context, uri, records)
            if (success) {
                _backupRestoreState.value = BackupRestoreState.Success("Berhasil mengekspor ${records.size} data ke file JSON!")
                _snackbarMessage.value = "Backup data JSON berhasil disimpan!"
            } else {
                _backupRestoreState.value = BackupRestoreState.Error("Gagal menulis file backup JSON.")
            }
        }
    }

    fun restoreBackup(context: Context, uri: Uri, clearExisting: Boolean) {
        viewModelScope.launch {
            _backupRestoreState.value = BackupRestoreState.Processing
            val importedRecords = JsonBackupHelper.readBackupFromUri(context, uri)
            if (importedRecords.isNullOrEmpty()) {
                _backupRestoreState.value = BackupRestoreState.Error("File JSON kosong atau format tidak valid.")
                return@launch
            }

            if (clearExisting) {
                repository.deleteAll()
            }
            repository.insertAll(importedRecords)
            _backupRestoreState.value = BackupRestoreState.Success("Berhasil memulihkan ${importedRecords.size} catatan kesehatan!")
            _snackbarMessage.value = "Restore berhasil: ${importedRecords.size} data dimuat ke Room Database."
        }
    }

    fun resetBackupRestoreState() {
        _backupRestoreState.value = BackupRestoreState.Idle
    }

    fun generatePdfReport(context: Context, customPatientName: String = _patientName.value) {
        viewModelScope.launch {
            _pdfState.value = PdfExportState.Generating
            val records = chronologicalRecords.value
            if (records.isEmpty()) {
                _pdfState.value = PdfExportState.Error("Belum ada data riwayat untuk dibuatkan laporan PDF.")
                return@launch
            }
            val file = PdfExportHelper.generateHealthReportPdf(context, records, customPatientName)
            if (file != null) {
                _pdfState.value = PdfExportState.Success(file)
                _snackbarMessage.value = "Laporan PDF berhasil dibuat!"
            } else {
                _pdfState.value = PdfExportState.Error("Gagal membuat dokumen PDF.")
            }
        }
    }

    fun resetPdfState() {
        _pdfState.value = PdfExportState.Idle
    }

    fun toggleReminder(context: Context, enabled: Boolean, intervalHours: Long = 24) {
        _isReminderEnabled.value = enabled
        if (enabled) {
            HealthReminderScheduler.scheduleDailyReminder(context, intervalHours)
            _snackbarMessage.value = "Pengingat pemeriksaan rutin diaktifkan (setiap $intervalHours jam)."
        } else {
            HealthReminderScheduler.cancelReminder(context)
            _snackbarMessage.value = "Pengingat pemeriksaan rutin dinonaktifkan."
        }
    }

    fun testInstantNotification(context: Context) {
        HealthReminderScheduler.showNotification(
            context = context,
            title = "Pengingat Rutin Cek Kesehatan",
            message = "Waktunya mengukur tekanan darah, gula darah, atau asam urat Anda untuk menjaga kesehatan optimal!"
        )
        _snackbarMessage.value = "Notifikasi pengingat contoh telah dikirimkan."
    }

    fun populateSampleData() {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val sampleList = mutableListOf<HealthRecord>()

            // 7 sample historical records across the past days showing variations in health parameters
            val sampleData = listOf(
                Triple(120, 80, 95f) to listOf(5.2f, 185f, 135f, 16f, 0.9f, 4.8f),
                Triple(128, 82, 108f) to listOf(6.4f, 210f, 160f, 18f, 1.0f, 5.2f),
                Triple(135, 88, 115f) to listOf(7.2f, 225f, 175f, 22f, 1.1f, 5.8f),
                Triple(142, 92, 132f) to listOf(7.8f, 245f, 210f, 26f, 1.3f, 6.5f),
                Triple(130, 84, 102f) to listOf(6.8f, 215f, 180f, 20f, 1.0f, 5.6f),
                Triple(124, 80, 96f) to listOf(5.9f, 195f, 145f, 17f, 0.9f, 5.1f),
                Triple(118, 78, 92f) to listOf(5.4f, 180f, 130f, 15f, 0.85f, 4.9f)
            )

            sampleData.forEachIndexed { i, (bpAndSugar, labValues) ->
                calendar.timeInMillis = System.currentTimeMillis()
                calendar.add(Calendar.DAY_OF_YEAR, -(6 - i) * 3) // Every 3 days

                val record = HealthRecord(
                    timestamp = calendar.timeInMillis,
                    systolic = bpAndSugar.first,
                    diastolic = bpAndSugar.second,
                    bloodGlucose = bpAndSugar.third,
                    bloodGlucoseType = if (i % 2 == 0) "FASTING" else "RANDOM",
                    uricAcid = labValues[0],
                    totalCholesterol = labValues[1],
                    triglycerides = labValues[2],
                    ureumBun = labValues[3],
                    creatinine = labValues[4],
                    fibroScanKpa = labValues[5],
                    notes = if (i == 3) "Setelah makan seafood berlebih, ada sedikit pusing" else "Pemeriksaan rutin berkala",
                    patientName = _patientName.value
                )
                sampleList.add(record)
            }

            repository.insertAll(sampleList)
            _snackbarMessage.value = "7 data simulasi riwayat pemeriksaan berhasil ditambahkan."
        }
    }
}
