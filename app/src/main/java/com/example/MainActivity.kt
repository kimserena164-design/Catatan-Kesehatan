package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.HealthRecord
import com.example.ui.HealthViewModel
import com.example.ui.components.HealthWarningDialog
import com.example.ui.components.InputRecordDialog
import com.example.ui.components.ReminderSettingsDialog
import com.example.ui.screens.DataManagementScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PdfReportScreen
import com.example.ui.screens.TrendChartScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: HealthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
            MyApplicationTheme(darkTheme = isDarkMode) {
                HealthAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun HealthAppRoot(viewModel: HealthViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // State collections
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()
    val chronologicalRecords by viewModel.chronologicalRecords.collectAsStateWithLifecycle()
    val latestRecord by viewModel.latestRecord.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedChartParam by viewModel.selectedChartParameter.collectAsStateWithLifecycle()
    val abnormalWarning by viewModel.abnormalWarningModal.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val pdfState by viewModel.pdfState.collectAsStateWithLifecycle()
    val backupState by viewModel.backupRestoreState.collectAsStateWithLifecycle()
    val patientName by viewModel.patientName.collectAsStateWithLifecycle()
    val isReminderEnabled by viewModel.isReminderEnabled.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    // Dialog States
    var showInputModal by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<HealthRecord?>(null) }
    var showReminderModal by remember { mutableStateOf(false) }

    // Request Notification permission on Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Handle Snackbar triggers
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    // Input Dialog
    if (showInputModal) {
        InputRecordDialog(
            initialRecord = editingRecord,
            onDismiss = {
                showInputModal = false
                editingRecord = null
            },
            onSave = { record ->
                viewModel.saveRecord(record)
                showInputModal = false
                editingRecord = null
            }
        )
    }

    // Real-time Abnormal Warning Modal (Requirement 2: AlertDialog)
    abnormalWarning?.let { evaluation ->
        HealthWarningDialog(
            evaluation = evaluation,
            onDismiss = { viewModel.clearAbnormalWarning() }
        )
    }

    // Reminder Setting Modal (Requirement 2: Push Notifications)
    if (showReminderModal) {
        ReminderSettingsDialog(
            isReminderEnabled = isReminderEnabled,
            onToggleReminder = { enabled, interval ->
                viewModel.toggleReminder(context, enabled, interval)
            },
            onTestNotification = {
                viewModel.testInstantNotification(context)
            },
            onDismiss = { showReminderModal = false }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier
                    .testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = {
                        Icon(
                            if (selectedTab == 0) Icons.Default.Home else Icons.Outlined.Home,
                            contentDescription = "Beranda"
                        )
                    },
                    label = { Text("Beranda") },
                    modifier = Modifier.testTag("nav_item_home")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = {
                        Icon(
                            if (selectedTab == 1) Icons.Default.Analytics else Icons.Outlined.Analytics,
                            contentDescription = "Grafik Tren"
                        )
                    },
                    label = { Text("Grafik Tren") },
                    modifier = Modifier.testTag("nav_item_trend")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = {
                        Icon(
                            if (selectedTab == 2) Icons.Default.Description else Icons.Outlined.Description,
                            contentDescription = "Laporan PDF"
                        )
                    },
                    label = { Text("Laporan PDF") },
                    modifier = Modifier.testTag("nav_item_pdf")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { viewModel.selectTab(3) },
                    icon = {
                        Icon(
                            if (selectedTab == 3) Icons.Default.Storage else Icons.Outlined.Storage,
                            contentDescription = "Backup/Restore"
                        )
                    },
                    label = { Text("Data & Backup") },
                    modifier = Modifier.testTag("nav_item_backup")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> {
                    HomeScreen(
                        records = allRecords,
                        latestRecord = latestRecord,
                        isDarkMode = isDarkMode,
                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                        onOpenAddDialog = {
                            editingRecord = null
                            showInputModal = true
                        },
                        onEditRecord = { record ->
                            editingRecord = record
                            showInputModal = true
                        },
                        onDeleteRecord = { record ->
                            viewModel.deleteRecord(record)
                        },
                        onNavigateToTrend = { viewModel.selectTab(1) },
                        onNavigateToPdf = { viewModel.selectTab(2) },
                        onNavigateToBackup = { viewModel.selectTab(3) },
                        onOpenReminderDialog = { showReminderModal = true },
                        onLoadSampleData = { viewModel.populateSampleData() }
                    )
                }
                1 -> {
                    TrendChartScreen(
                        records = chronologicalRecords,
                        selectedParam = selectedChartParam,
                        onSelectParam = { viewModel.selectChartParameter(it) },
                        onOpenAddDialog = {
                            editingRecord = null
                            showInputModal = true
                        },
                        onLoadSampleData = { viewModel.populateSampleData() }
                    )
                }
                2 -> {
                    PdfReportScreen(
                        records = chronologicalRecords,
                        patientName = patientName,
                        onPatientNameChange = { viewModel.setPatientName(it) },
                        pdfState = pdfState,
                        onGeneratePdf = { name -> viewModel.generatePdfReport(context, name) },
                        onResetPdfState = { viewModel.resetPdfState() }
                    )
                }
                3 -> {
                    DataManagementScreen(
                        recordCount = allRecords.size,
                        state = backupState,
                        isDarkMode = isDarkMode,
                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                        onExportBackup = { uri -> viewModel.exportBackup(context, uri) },
                        onImportRestore = { uri, replace -> viewModel.restoreBackup(context, uri, replace) },
                        onResetState = { viewModel.resetBackupRestoreState() },
                        onPopulateSampleData = { viewModel.populateSampleData() },
                        onDeleteAllData = { viewModel.deleteAllRecords() }
                    )
                }
            }
        }
    }
}
