package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ExamLink
import com.example.data.ExamPreferences
import com.example.data.ViolationLog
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
    val violationCount: Int = 0,
    val showPinDialogForExit: Boolean = false,
    val showPinDialogForAdmin: Boolean = false,
    val showViolationAlert: Boolean = false,
    val lastViolationReason: String = "",
    val pinError: Boolean = false,
    val teacherPin: String = "5050",
    val preventScreenshots: Boolean = true,
    val autoLockTask: Boolean = true,
    val blockNotifications: Boolean = true,
    val schoolName: String = "SMP Negeri 50 Jakarta",
    val draftExamTitle: String = "",
    val draftExamUrl: String = ""
)

class ExamViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.examDao()
    val prefs = ExamPreferences(application)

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
            schoolName = prefs.schoolName
        )
    )
    val uiState: StateFlow<ExamUiState> = _uiState.asStateFlow()

    init {
        // Populate sample Google Form link if empty
        viewModelScope.launch {
            dao.getAllExamLinks().collect { list ->
                if (list.isEmpty()) {
                    dao.insertExamLink(
                        ExamLink(
                            title = "Ujian Simulasi Google Form (Demo)",
                            url = "https://docs.google.com/forms/d/e/1FAIpQLSc-94oP1QInyI22_X_1W9Y_Y9x/viewform",
                            category = "Google Forms"
                        )
                    )
                }
            }
        }
    }

    fun startExam(url: String, title: String = "Ujian Online") {
        var formattedUrl = url.trim()
        if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
            formattedUrl = "https://$formattedUrl"
        }

        _uiState.value = _uiState.value.copy(
            activeExamUrl = formattedUrl,
            activeExamTitle = if (title.isBlank()) "Ujian Google Form" else title,
            isExamActive = true,
            violationCount = 0,
            showPinDialogForExit = false,
            showPinDialogForAdmin = false
        )
    }

    fun requestExitExam() {
        _uiState.value = _uiState.value.copy(
            showPinDialogForExit = true,
            pinError = false
        )
    }

    fun dismissPinDialog() {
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
            recordViolation("Salah PIN Excam", "Mencoba keluar ujian dengan PIN yang salah")
            false
        }
    }

    fun recordViolation(type: String, description: String) {
        if (!_uiState.value.isExamActive) return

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
            dao.deleteExamLink(examLink)
        }
    }

    fun updateTeacherPin(newPin: String) {
        if (newPin.length >= 4) {
            prefs.teacherPin = newPin
            _uiState.value = _uiState.value.copy(teacherPin = newPin)
        }
    }

    fun resetTeacherPinToDefault() {
        prefs.teacherPin = "5050"
        _uiState.value = _uiState.value.copy(teacherPin = "5050")
    }

    fun setDraftExamInput(title: String, url: String) {
        _uiState.value = _uiState.value.copy(
            draftExamTitle = title,
            draftExamUrl = url
        )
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
}
