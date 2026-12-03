package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ExamLink
import com.example.data.ExamPreferences
import com.example.data.ViolationLog
import com.example.ui.theme.ThemeMode
import com.example.util.NetworkMonitor
import com.example.util.NetworkStatus
import com.example.util.ViolationAlertPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExamUiState(
    val activeExamUrl: String? = null,
    val activeExamTitle: String = "Ujian Google Form",
    val isExamActive: Boolean = false,
    val isSupervisorUnlocked: Boolean = false,
    val violationCount: Int = 0,
    val showPinDialogForExit: Boolean = false,
    val showPinDialogForAdmin: Boolean = false,
    val showViolationAlert: Boolean = false,
    val lastViolationReason: String = "",
    val pinError: Boolean = false,
    val teacherPin: String = "20103599",
    val preventScreenshots: Boolean = true,
    val autoLockTask: Boolean = true,
    val blockNotifications: Boolean = true,
    val schoolName: String = "SMP Negeri 50 Jakarta",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val draftExamTitle: String = "",
    val draftExamUrl: String = ""
)

class ExamViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.examDao()
    val prefs = ExamPreferences(application)
    private val alertPlayer = ViolationAlertPlayer(application)
    private val networkMonitor = NetworkMonitor(application)

    private var lastViolationAtMs: Long = 0L
    private var examLaunchGraceUntilElapsedMs: Long = 0L
    private var dialogGraceUntilElapsedMs: Long = 0L
    private var pendingSupervisorAction: (() -> Unit)? = null

    val networkStatus: StateFlow<NetworkStatus> = networkMonitor.networkStatus

    val examLinks: StateFlow<List<ExamLink>> = dao.getAllExamLinks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val violationLogs: StateFlow<List<ViolationLog>> = dao.getAllViolations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(
        ExamUiState(
            teacherPin = prefs.teacherPin,
            preventScreenshots = prefs.preventScreenshots,
            autoLockTask = prefs.autoLockTask,
            blockNotifications = prefs.blockNotifications,
            schoolName = prefs.schoolName,
            themeMode = prefs.themeMode
        )
    )
    val uiState: StateFlow<ExamUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            if (!prefs.hasCleanedLegacyDemoLink) {
                dao.deleteExamLinkByTitleAndUrl(
                    title = "Ujian Simulasi Google Form (Demo)",
                    url = "https://docs.google.com/forms/d/e/1FAIpQLSc-94oP1QInyI22_X_1W9Y_Y9x/viewform"
                )
                prefs.hasCleanedLegacyDemoLink = true
            }
        }
    }

    fun startExam(url: String, title: String = "Ujian Online") {
        var formattedUrl = url.trim()
        if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
            formattedUrl = "https://$formattedUrl"
        }

        // Grace window so Android Screen Pinning dialog, immersive bar hiding, FLAG_SECURE,
        // and keyboard dismissal do NOT trigger a false violation on launch.
        examLaunchGraceUntilElapsedMs = SystemClock.elapsedRealtime() + 4500L
        lastViolationAtMs = 0L
        pendingSupervisorAction = null

        _uiState.value = _uiState.value.copy(
            activeExamUrl = formattedUrl,
            activeExamTitle = if (title.isBlank()) "Ujian Google Form" else title,
            isExamActive = true,
            isSupervisorUnlocked = false,
            violationCount = 0,
            showPinDialogForExit = false,
            showPinDialogForAdmin = false,
            showViolationAlert = false,
            pinError = false
        )
    }

    fun isWithinFocusGraceWindow(): Boolean {
        val now = SystemClock.elapsedRealtime()
        val state = _uiState.value
        return now < examLaunchGraceUntilElapsedMs ||
            now < dialogGraceUntilElapsedMs ||
            state.showPinDialogForExit ||
            state.showPinDialogForAdmin ||
            state.showViolationAlert
    }

    fun refreshNetworkStatus() {
        networkMonitor.refresh()
    }

    fun requestExitExam() {
        dialogGraceUntilElapsedMs = SystemClock.elapsedRealtime() + 800L
        _uiState.value = _uiState.value.copy(
            showPinDialogForExit = true,
            pinError = false
        )
    }

    fun requireSupervisorVerification(onVerified: () -> Unit) {
        if (_uiState.value.isSupervisorUnlocked) {
            onVerified()
        } else {
            pendingSupervisorAction = onVerified
            _uiState.value = _uiState.value.copy(
                showPinDialogForAdmin = true,
                pinError = false
            )
        }
    }

    fun lockSupervisorMode() {
        pendingSupervisorAction = null
        _uiState.value = _uiState.value.copy(
            isSupervisorUnlocked = false,
            showPinDialogForAdmin = false,
            pinError = false
        )
    }

    fun dismissPinDialog() {
        dialogGraceUntilElapsedMs = SystemClock.elapsedRealtime() + 800L
        pendingSupervisorAction = null
        _uiState.value = _uiState.value.copy(
            showPinDialogForExit = false,
            showPinDialogForAdmin = false,
            pinError = false
        )
    }

    fun verifyExitPin(enteredPin: String): Boolean {
        return if (enteredPin == prefs.teacherPin) {
            _uiState.value = _uiState.value.copy(
                isExamActive = false,
                activeExamUrl = null,
                showPinDialogForExit = false,
                pinError = false
            )
            true
        } else {
            _uiState.value = _uiState.value.copy(pinError = true)
            recordViolation("Salah PIN Ujian", "Mencoba keluar ujian dengan PIN yang salah")
            false
        }
    }

    fun verifyAdminPin(enteredPin: String): Boolean {
        return if (enteredPin == prefs.teacherPin) {
            val action = pendingSupervisorAction
            pendingSupervisorAction = null
            _uiState.value = _uiState.value.copy(
                isSupervisorUnlocked = true,
                showPinDialogForAdmin = false,
                pinError = false
            )
            action?.invoke()
            true
        } else {
            _uiState.value = _uiState.value.copy(pinError = true)
            false
        }
    }

    fun recordViolation(type: String, description: String) {
        if (!_uiState.value.isExamActive) return

        val isPinError = type.contains("PIN", ignoreCase = true)
        val isBackSwipe = type.contains("Back", ignoreCase = true)

        // Never treat system startup transitions (LockTask prompt / keyboard hide) as focus-loss violations
        if (!isPinError && !isBackSwipe && SystemClock.elapsedRealtime() < examLaunchGraceUntilElapsedMs) {
            return
        }

        alertPlayer.playWarningSound()

        val now = System.currentTimeMillis()
        if (!isPinError && now - lastViolationAtMs < 1500L) {
            return
        }
        lastViolationAtMs = now

        val newCount = _uiState.value.violationCount + 1
        _uiState.value = _uiState.value.copy(
            violationCount = newCount,
            showViolationAlert = true,
            lastViolationReason = "$type: $description"
        )

        viewModelScope.launch {
            dao.insertViolation(
                ViolationLog(
                    examTitle = _uiState.value.activeExamTitle,
                    violationType = type,
                    description = description
                )
            )
        }
    }

    fun dismissViolationAlert() {
        dialogGraceUntilElapsedMs = SystemClock.elapsedRealtime() + 800L
        _uiState.value = _uiState.value.copy(showViolationAlert = false)
    }

    fun addExamLink(title: String, url: String, category: String = "Google Forms") {
        var formattedUrl = url.trim()
        if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
            formattedUrl = "https://$formattedUrl"
        }

        viewModelScope.launch {
            dao.insertExamLink(
                ExamLink(
                    title = if (title.isBlank()) "Link Ujian Baru" else title,
                    url = formattedUrl,
                    category = category
                )
            )
        }
    }

    fun deleteExamLink(examLink: ExamLink) {
        viewModelScope.launch {
            dao.deleteExamLinkById(examLink.id)
        }
    }

    fun updateTeacherPin(newPin: String) {
        if (newPin.length >= 4) {
            prefs.teacherPin = newPin
            _uiState.value = _uiState.value.copy(teacherPin = newPin)
        }
    }

    fun resetTeacherPinToDefault() {
        prefs.teacherPin = "20103599"
        _uiState.value = _uiState.value.copy(teacherPin = "20103599")
    }

    fun setDraftExamInput(title: String, url: String) {
        _uiState.value = _uiState.value.copy(
            draftExamTitle = title,
            draftExamUrl = url
        )
    }

    fun updateThemeMode(mode: ThemeMode) {
        prefs.themeMode = mode
        _uiState.value = _uiState.value.copy(themeMode = mode)
    }

    fun toggleLightDarkMode(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        updateThemeMode(next)
    }

    fun updateSecuritySettings(preventScreenshots: Boolean, autoLockTask: Boolean, blockNotifications: Boolean) {
        prefs.preventScreenshots = preventScreenshots
        prefs.autoLockTask = autoLockTask
        prefs.blockNotifications = blockNotifications

        _uiState.value = _uiState.value.copy(
            preventScreenshots = preventScreenshots,
            autoLockTask = autoLockTask,
            blockNotifications = blockNotifications
        )
    }

    fun updateSchoolName(name: String) {
        prefs.schoolName = name
        _uiState.value = _uiState.value.copy(schoolName = name)
    }

    fun clearViolationLogs() {
        viewModelScope.launch {
            dao.clearViolations()
        }
    }

    override fun onCleared() {
        super.onCleared()
        alertPlayer.release()
        networkMonitor.release()
    }
}
