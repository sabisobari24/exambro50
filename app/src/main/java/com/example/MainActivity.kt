package com.example

import android.app.ActivityManager
import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.ui.AppSplashScreen
import com.example.ui.BarcodeScannerScreen
import com.example.ui.ExamBrowserScreen
import com.example.ui.ExamViewModel
import com.example.ui.GoogleLoginScreen
import com.example.ui.GoogleLoginSuccessDialog
import com.example.ui.HomeScreen
import com.example.ui.PinDialog
import com.example.ui.ViolationDialog
import com.example.ui.clearGoogleAuthSession
import com.example.ui.hasGoogleAuthSession
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    private val viewModel: ExamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val examLinks by viewModel.examLinks.collectAsState()
            val violationLogs by viewModel.violationLogs.collectAsState()
            val networkStatus by viewModel.networkStatus.collectAsState()

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (uiState.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }

            MyApplicationTheme(themeMode = uiState.themeMode) {
                val focusManager = LocalFocusManager.current
                var showSplash by rememberSaveable { mutableStateOf(true) }
                var showBarcodeScanner by rememberSaveable { mutableStateOf(false) }
                var showGoogleLogin by rememberSaveable { mutableStateOf(false) }
                var showGoogleLoginSuccessDialog by rememberSaveable { mutableStateOf(false) }
                var isGoogleSignedIn by remember { mutableStateOf(hasGoogleAuthSession()) }

                SideEffect {
                    val controller = WindowInsetsControllerCompat(window, window.decorView)
                    val lightBars = !isDarkTheme
                    controller.isAppearanceLightStatusBars = lightBars
                    controller.isAppearanceLightNavigationBars = lightBars
                }

                // Security & Screen Lock Window handling
                LaunchedEffect(
                    uiState.isExamActive,
                    uiState.preventScreenshots,
                    uiState.autoLockTask,
                    uiState.blockNotifications
                ) {
                    if (uiState.isExamActive && uiState.preventScreenshots) {
                        window.setFlags(
                            WindowManager.LayoutParams.FLAG_SECURE,
                            WindowManager.LayoutParams.FLAG_SECURE
                        )
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }

                    if (uiState.isExamActive) {
                        focusManager.clearFocus(force = true)
                        showSplash = false
                        showBarcodeScanner = false
                        showGoogleLogin = false
                        showGoogleLoginSuccessDialog = false
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        if (uiState.blockNotifications) {
                            hideSystemUI()
                        }
                        if (uiState.autoLockTask) {
                            startKioskLockTask()
                        }
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        showSystemUI()
                        stopKioskLockTask()
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val activeScreenKey = when {
                            uiState.isExamActive && uiState.activeExamUrl != null -> "exam"
                            showBarcodeScanner -> "scanner"
                            showGoogleLogin -> "google_login"
                            else -> "home"
                        }

                        AnimatedContent(
                            targetState = activeScreenKey,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "root_screen_transition"
                        ) { screen ->
                            when (screen) {
                                "exam" -> ExamBrowserScreen(
                                    url = uiState.activeExamUrl.orEmpty(),
                                    title = uiState.activeExamTitle,
                                    schoolName = uiState.schoolName,
                                    violationCount = uiState.violationCount,
                                    networkStatus = networkStatus,
                                    onRequestExit = { viewModel.requestExitExam() },
                                    onViolationDetected = { type, desc ->
                                        viewModel.recordViolation(type, desc)
                                    }
                                )

                                "scanner" -> BarcodeScannerScreen(
                                    schoolName = uiState.schoolName,
                                    onBack = { showBarcodeScanner = false },
                                    onStartExam = { url, title ->
                                        showBarcodeScanner = false
                                        viewModel.startExam(url, title)
                                    },
                                    onSaveExamLink = { title, url ->
                                        viewModel.addExamLink(title, url, category = "Scan Barcode")
                                    },
                                    onUseScannedUrl = { title, url ->
                                        viewModel.setDraftExamInput(title, url)
                                        showBarcodeScanner = false
                                    }
                                )

                                "google_login" -> GoogleLoginScreen(
                                    schoolName = uiState.schoolName,
                                    onBack = {
                                        isGoogleSignedIn = hasGoogleAuthSession()
                                        showGoogleLogin = false
                                    },
                                    onLoginCompleted = {
                                        isGoogleSignedIn = hasGoogleAuthSession()
                                        showGoogleLogin = false
                                        showGoogleLoginSuccessDialog = true
                                    }
                                )

                                else -> HomeScreen(
                                    uiState = uiState,
                                    examLinks = examLinks,
                                    violationLogs = violationLogs,
                                    networkStatus = networkStatus,
                                    onRefreshNetwork = { viewModel.refreshNetworkStatus() },
                                    onUpdateThemeMode = { mode -> viewModel.updateThemeMode(mode) },
                                    onToggleThemeQuick = { viewModel.toggleLightDarkMode(isDarkTheme) },
                                    onDraftChange = { title, url ->
                                        viewModel.setDraftExamInput(title, url)
                                    },
                                    onStartExam = { url, title ->
                                        focusManager.clearFocus(force = true)
                                        viewModel.startExam(url, title)
                                    },
                                    onAddExamLink = { title, url, category ->
                                        viewModel.addExamLink(title, url, category)
                                    },
                                    onDeleteExamLink = { link -> viewModel.deleteExamLink(link) },
                                    onUpdateTeacherPin = { pin -> viewModel.updateTeacherPin(pin) },
                                    onResetDefaultPin = { viewModel.resetTeacherPinToDefault() },
                                    onUpdateSchoolName = { name -> viewModel.updateSchoolName(name) },
                                    onUpdateSecuritySettings = { screenshots, lockTask, notifications ->
                                        viewModel.updateSecuritySettings(screenshots, lockTask, notifications)
                                    },
                                    onClearLogs = { viewModel.clearViolationLogs() },
                                    onOpenScanner = { showBarcodeScanner = true },
                                    isGoogleSignedIn = isGoogleSignedIn,
                                    onOpenGoogleLogin = { showGoogleLogin = true },
                                    onLogoutGoogleAccount = {
                                        clearGoogleAuthSession {
                                            isGoogleSignedIn = false
                                        }
                                    },
                                    onRequireSupervisorVerification = { action ->
                                        viewModel.requireSupervisorVerification(action)
                                    },
                                    onLockSupervisorMode = { viewModel.lockSupervisorMode() }
                                )
                            }
                        }

                        // Modern First-Launch Loading Overlay
                        AnimatedVisibility(
                            visible = showSplash && !uiState.isExamActive,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            AppSplashScreen(
                                schoolName = uiState.schoolName,
                                onSplashFinished = { showSplash = false }
                            )
                        }

                        // Google Email Login Success Dialog
                        if (showGoogleLoginSuccessDialog) {
                            GoogleLoginSuccessDialog(
                                onDismiss = { showGoogleLoginSuccessDialog = false }
                            )
                        }

                        // Exit PIN Modal Dialog
                        if (uiState.showPinDialogForExit) {
                            PinDialog(
                                title = "Kunci Ujian Aktif",
                                description = "Masukkan PIN Pengawas / Guru untuk membuka kunci layar dan keluar dari ujian.",
                                errorMessage = "PIN Salah! Pelanggaran dicatat.",
                                isError = uiState.pinError,
                                onConfirmPin = { pin -> viewModel.verifyExitPin(pin) },
                                onDismiss = { viewModel.dismissPinDialog() }
                            )
                        }

                        // Supervisor / Admin PIN Verification Dialog
                        if (uiState.showPinDialogForAdmin) {
                            PinDialog(
                                title = "Verifikasi Mode Pengawas",
                                description = "Masukkan PIN Guru / Pengawas untuk mengakses pengaturan pengawas.",
                                errorMessage = "PIN Salah! Hanya Guru / Pengawas yang dapat mengakses menu ini.",
                                isError = uiState.pinError,
                                onConfirmPin = { pin -> viewModel.verifyAdminPin(pin) },
                                onDismiss = { viewModel.dismissPinDialog() }
                            )
                        }

                        // Violation Alert Dialog
                        if (uiState.showViolationAlert) {
                            ViolationDialog(
                                violationCount = uiState.violationCount,
                                reason = uiState.lastViolationReason,
                                onDismiss = { viewModel.dismissViolationAlert() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        val state = viewModel.uiState.value
        if (state.isExamActive &&
            !hasFocus &&
            !viewModel.isWithinFocusGraceWindow() &&
            !isChangingConfigurations &&
            !isFinishing
        ) {
            viewModel.recordViolation(
                "Swipe Layar / Kehilangan Fokus",
                "Siswa menggeser panel notifikasi, membuka Recent Apps, atau mencoba keluar dari layar ujian!"
            )
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val state = viewModel.uiState.value
        if (state.isExamActive &&
            !viewModel.isWithinFocusGraceWindow() &&
            !isChangingConfigurations &&
            !isFinishing
        ) {
            viewModel.recordViolation(
                "Aplikasi Meminimalkan / Home Pressed",
                "Siswa mencoba keluar aplikasi atau menekan tombol Home / Recents Apps!"
            )
        }
    }

    override fun onPause() {
        super.onPause()
        val state = viewModel.uiState.value
        if (state.isExamActive &&
            !viewModel.isWithinFocusGraceWindow() &&
            !isChangingConfigurations &&
            !isFinishing
        ) {
            viewModel.recordViolation(
                "Focus Lost / Pause",
                "Layar beralih atau aplikasi terkeluar dari fokus utama."
            )
        }
    }

    private fun startKioskLockTask() {
        try {
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            if (activityManager.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
                startLockTask()
            }
        } catch (e: Exception) {
            // LockTask fallback if not supported on emulator/device without policy
        }
    }

    private fun stopKioskLockTask() {
        try {
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            if (activityManager.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE) {
                stopLockTask()
            }
        } catch (e: Exception) {
            // Ignore if lock task wasn't engaged
        }
    }

    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun showSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.show(WindowInsetsCompat.Type.systemBars())
    }
}
