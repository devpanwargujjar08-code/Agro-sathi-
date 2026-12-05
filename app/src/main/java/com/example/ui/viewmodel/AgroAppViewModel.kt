package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.CropDiagnosisResult
import com.example.data.ai.CropDoctorRepository
import com.example.data.local.AgroDatabase
import com.example.data.local.BoardPaperEntity
import com.example.data.local.CropDiagnosisEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PaymentRequestEntity
import com.example.data.local.StudentEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.ensureDatabaseSeeded
import com.example.data.model.SubscriptionPlan
import com.example.util.NotificationHelper
import com.example.util.PdfGenerator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

private const val TAG = "AgroAppViewModel"

sealed interface CropDoctorUiState {
    data object Idle : CropDoctorUiState
    data object Loading : CropDoctorUiState
    data class Success(val result: CropDiagnosisResult) : CropDoctorUiState
    data class Error(val message: String) : CropDoctorUiState
}

data class ExamTimerState(
    val isRunning: Boolean = false,
    val remainingSeconds: Long = 3 * 3600L,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val isSubmitted: Boolean = false
)

data class PlanStatusState(
    val activePlan: SubscriptionPlan = SubscriptionPlan.NONE,
    val expiresAtMillis: Long = 0L,
    val remainingMillis: Long = 0L,
    val isUnlocked: Boolean = false,
    val remainingTimerText: String = "Locked • Pehle Plan Lo"
)

class AgroAppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AgroDatabase.getInstance(application)
    private val paperDao = db.boardPaperDao()
    private val studentDao = db.studentDao()
    private val notificationDao = db.notificationDao()
    private val diagnosisDao = db.cropDiagnosisDao()
    private val paymentDao = db.paymentRequestDao()
    private val prefsRepo = UserPreferencesRepository(application)
    private val cropDoctorRepo = CropDoctorRepository()

    val userPreferences: StateFlow<UserPreferences> = prefsRepo.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    private val nowTicker = MutableStateFlow(System.currentTimeMillis())

    val planStatus: StateFlow<PlanStatusState> = combine(
        userPreferences,
        nowTicker
    ) { prefs, now ->
        val plan = prefs.activePlan
        val remaining = (prefs.planExpiresAtMillis - now).coerceAtLeast(0L)
        if (plan != SubscriptionPlan.NONE && remaining > 0L) {
            val totalHours = remaining / (60L * 60L * 1000L)
            val totalDays = remaining / (24L * 60L * 60L * 1000L)
            val remMinutes = (remaining / (60L * 1000L)) % 60L
            val label = when (plan) {
                SubscriptionPlan.DAILY_19 -> {
                    if (totalHours >= 1L) "Bacha Hua Time: $totalHours Ghante"
                    else "Bacha Hua Time: ${remMinutes.coerceAtLeast(1L)} Min"
                }
                SubscriptionPlan.MONTHLY_49 -> {
                    if (totalDays >= 1L) "Bacha Hua Time: $totalDays Din"
                    else "Bacha Hua Time: ${totalHours.coerceAtLeast(1L)} Ghante"
                }
                SubscriptionPlan.NONE -> "Locked • Pehle Plan Lo"
            }
            PlanStatusState(
                activePlan = plan,
                expiresAtMillis = prefs.planExpiresAtMillis,
                remainingMillis = remaining,
                isUnlocked = true,
                remainingTimerText = label
            )
        } else {
            PlanStatusState(
                activePlan = SubscriptionPlan.NONE,
                expiresAtMillis = 0L,
                remainingMillis = 0L,
                isUnlocked = false,
                remainingTimerText = "Saare Papers LOCKED • Pehle Plan Lo"
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlanStatusState())

    val visiblePapers: StateFlow<List<BoardPaperEntity>> = paperDao.getVisiblePapers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPapersForAdmin: StateFlow<List<BoardPaperEntity>> = paperDao.getAllPapers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val students: StateFlow<List<StudentEntity>> = studentDao.getAllStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = notificationDao.getAllNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = notificationDao.getUnreadCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recentDiagnoses: StateFlow<List<CropDiagnosisEntity>> = diagnosisDao.getRecentDiagnoses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentRequests: StateFlow<List<PaymentRequestEntity>> = paymentDao.getAllRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestPaymentRequest: StateFlow<PaymentRequestEntity?> = paymentDao.getLatestRequest()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _cropDoctorState = MutableStateFlow<CropDoctorUiState>(CropDoctorUiState.Idle)
    val cropDoctorState: StateFlow<CropDoctorUiState> = _cropDoctorState.asStateFlow()

    private val _examTimerState = MutableStateFlow(ExamTimerState())
    val examTimerState: StateFlow<ExamTimerState> = _examTimerState.asStateFlow()

    private val _adminLoginError = MutableStateFlow<String?>(null)
    val adminLoginError: StateFlow<String?> = _adminLoginError.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            ensureDatabaseSeeded(db)
        }
        // Auto-lock countdown watcher: checks plan expiration continuously
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                nowTicker.value = now
                val prefs = userPreferences.value
                if (prefs.activePlan != SubscriptionPlan.NONE && prefs.planExpiresAtMillis <= now) {
                    prefsRepo.clearExpiredPlan()
                }
                delay(15_000L)
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun setBoardAndClass(board: String, classLevel: String) {
        viewModelScope.launch {
            prefsRepo.setBoardAndClass(board, classLevel)
        }
    }

    fun updateStudentProfile(
        name: String,
        phone: String,
        board: String,
        classLevel: String,
        medium: String
    ) {
        viewModelScope.launch {
            prefsRepo.updateProfile(name, phone, board, classLevel, medium)
            _toastMessage.value = "Profile update ho gaya!"
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDarkMode(enabled)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            notificationDao.markAllRead()
        }
    }

    fun recordPaperView(paperId: Long) {
        viewModelScope.launch {
            paperDao.incrementViewCount(paperId)
        }
    }

    suspend fun getPaperById(id: Long): BoardPaperEntity? = paperDao.getPaperById(id)

    // Smart Payment System: User submits FamPay UTR + Screenshot -> Admin approves
    fun submitPaymentRequest(
        plan: SubscriptionPlan,
        utrNumber: String,
        screenshotUri: Uri?,
        onSubmitted: () -> Unit
    ) {
        val cleanUtr = utrNumber.trim()
        if (cleanUtr.length < 6) {
            _toastMessage.value = "Sahi 12-digit UTR Number daalein"
            return
        }
        if (screenshotUri == null) {
            _toastMessage.value = "Payment screenshot upload karna zaroori hai"
            return
        }
        viewModelScope.launch {
            val savedPath = PdfGenerator.copyImageProofFromUri(getApplication(), screenshotUri)
            paymentDao.insertRequest(
                PaymentRequestEntity(
                    studentName = userPreferences.value.studentName,
                    planId = plan.id,
                    amountRupees = plan.priceRupees,
                    utrNumber = cleanUtr,
                    screenshotUri = savedPath,
                    status = "PENDING"
                )
            )
            _toastMessage.value = "Payment request submit ho gayi! Admin approve hote hi Papers unlock ho jayenge."
            onSubmitted()
        }
    }

    fun approvePaymentRequest(request: PaymentRequestEntity) {
        viewModelScope.launch {
            val plan = SubscriptionPlan.fromId(request.planId)
            if (plan == SubscriptionPlan.NONE) return@launch
            paymentDao.updateStatus(request.id, "APPROVED")
            val expiresAt = System.currentTimeMillis() + plan.durationMillis
            prefsRepo.activatePlan(plan, expiresAt)
            nowTicker.value = System.currentTimeMillis()
            notificationDao.insertNotification(
                NotificationEntity(
                    title = "Plan Unlock Ho Gaya! (${plan.title})",
                    message = "${request.studentName} ka Rs. ${plan.priceRupees} payment approve ho gaya hai. Validity: ${plan.validityLabel}.",
                    boardTag = "Plan Active",
                    isRead = false
                )
            )
            _toastMessage.value = "Approved! ${plan.title} (${plan.validityLabel}) ab UNLOCK hai."
        }
    }

    fun rejectPaymentRequest(request: PaymentRequestEntity) {
        viewModelScope.launch {
            paymentDao.updateStatus(request.id, "REJECTED")
            _toastMessage.value = "Payment request reject kar di gayi"
        }
    }

    fun forceExpireActivePlanForTest() {
        viewModelScope.launch {
            prefsRepo.clearExpiredPlan()
            nowTicker.value = System.currentTimeMillis()
            _toastMessage.value = "Plan expire kar diya gaya — sabhi Papers ab Auto LOCKED hain!"
        }
    }

    // 3-Hour Model Paper Timer controls
    fun startOrResumeTimer() {
        if (timerJob?.isActive == true) return
        _examTimerState.value = _examTimerState.value.copy(isRunning = true, isSubmitted = false)
        timerJob = viewModelScope.launch {
            while (_examTimerState.value.isRunning && _examTimerState.value.remainingSeconds > 0) {
                delay(1000L)
                val next = (_examTimerState.value.remainingSeconds - 1).coerceAtLeast(0L)
                _examTimerState.value = _examTimerState.value.copy(remainingSeconds = next)
                if (next == 0L) {
                    _examTimerState.value = _examTimerState.value.copy(isRunning = false, isSubmitted = true)
                }
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _examTimerState.value = _examTimerState.value.copy(isRunning = false)
    }

    fun resetTimer() {
        timerJob?.cancel()
        _examTimerState.value = ExamTimerState()
    }

    fun selectExamOption(questionId: Int, optionIndex: Int) {
        if (_examTimerState.value.isSubmitted) return
        val updated = _examTimerState.value.selectedAnswers.toMutableMap()
        updated[questionId] = optionIndex
        _examTimerState.value = _examTimerState.value.copy(selectedAnswers = updated)
    }

    fun submitModelExam() {
        timerJob?.cancel()
        _examTimerState.value = _examTimerState.value.copy(isRunning = false, isSubmitted = true)
    }

    // AI Crop Doctor
    fun diagnoseCrop(cropHint: String, symptomsText: String, imageBitmap: Bitmap?) {
        viewModelScope.launch {
            _cropDoctorState.value = CropDoctorUiState.Loading
            try {
                val result = cropDoctorRepo.diagnoseCrop(cropHint, symptomsText, imageBitmap)
                _cropDoctorState.value = CropDoctorUiState.Success(result)
                diagnosisDao.insertDiagnosis(
                    CropDiagnosisEntity(
                        cropName = result.cropName,
                        issueTitle = result.diseaseName,
                        severity = result.severity,
                        summary = result.symptomsHinglish,
                        organicFix = result.organicTreatment,
                        chemicalFix = result.chemicalTreatment
                    )
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Crop Doctor timed out", e)
                _cropDoctorState.value = CropDoctorUiState.Error(
                    "Network slow hai ya request timeout ho gayi. Kripya dobara try karein."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Crop Doctor failed", e)
                _cropDoctorState.value = CropDoctorUiState.Error(
                    e.localizedMessage ?: "AI analysis fail ho gayi. Kripya retry karein."
                )
            }
        }
    }

    fun resetCropDoctor() {
        _cropDoctorState.value = CropDoctorUiState.Idle
    }

    // Admin Panel Authentication & Operations
    fun loginAdmin(email: String, password: String, onSuccess: () -> Unit) {
        val cleanEmail = email.trim()
        if (!cleanEmail.equals("admin@agrostudent.com", ignoreCase = true)) {
            _adminLoginError.value = "Sirf admin@agrostudent.com hi Admin Panel login kar sakta hai!"
            return
        }
        if (password != "agroadmin123") {
            _adminLoginError.value = "Galat password! Demo ke liye 'agroadmin123' use karein."
            return
        }
        _adminLoginError.value = null
        viewModelScope.launch {
            prefsRepo.setAdminLoggedIn(true)
            onSuccess()
        }
    }

    fun clearAdminLoginError() {
        _adminLoginError.value = null
    }

    fun logoutAdmin() {
        viewModelScope.launch {
            prefsRepo.setAdminLoggedIn(false)
        }
    }

    fun publishPaperFromAdmin(
        board: String,
        classLevel: String,
        subject: String,
        year: Int,
        paperType: String,
        medium: String,
        selectedPdfUri: Uri?,
        selectedPdfName: String?
    ) {
        viewModelScope.launch {
            try {
                val shortBoard = board.substringBefore(" (")
                val title = "$shortBoard $classLevel $subject $year $paperType"
                var copiedPath: String? = null
                if (selectedPdfUri != null) {
                    val fileName = "admin_${System.currentTimeMillis()}_${selectedPdfName ?: "paper.pdf"}"
                    copiedPath = PdfGenerator.copyPdfFromUri(getApplication(), selectedPdfUri, fileName)
                }
                val insertedId = paperDao.insertPaper(
                    BoardPaperEntity(
                        title = title,
                        board = board,
                        classLevel = classLevel,
                        subject = subject,
                        year = year,
                        paperType = paperType,
                        medium = medium,
                        fileSizeKb = if (copiedPath != null) {
                            (File(copiedPath).length() / 1024L).toInt().coerceAtLeast(120)
                        } else 720,
                        viewCount = 0,
                        isVisible = true,
                        localPdfPath = copiedPath,
                        uploadedFileName = selectedPdfName ?: "In-App Paper PDF"
                    )
                )
                if (copiedPath == null) {
                    val inserted = paperDao.getPaperById(insertedId)
                    if (inserted != null) {
                        val generated = PdfGenerator.generateInAppPaperPdf(getApplication(), inserted)
                        paperDao.updatePaper(inserted.copy(localPdfPath = generated))
                    }
                }
                _toastMessage.value = "Naya Paper Publish ho gaya aur Plan users ke liye live hai!"
            } catch (e: Exception) {
                Log.e(TAG, "Error publishing paper", e)
                _toastMessage.value = "Publish error: ${e.localizedMessage}"
            }
        }
    }

    fun updatePaperFromAdmin(paper: BoardPaperEntity) {
        viewModelScope.launch {
            paperDao.updatePaper(paper)
            _toastMessage.value = "Paper details update ho gayi!"
        }
    }

    fun deletePaperFromAdmin(paperId: Long) {
        viewModelScope.launch {
            paperDao.deletePaperById(paperId)
            _toastMessage.value = "Paper delete ho gaya"
        }
    }

    fun togglePaperVisibility(paperId: Long, newVisible: Boolean) {
        viewModelScope.launch {
            paperDao.setVisibility(paperId, newVisible)
            _toastMessage.value = if (newVisible) "Paper Students ko dikh raha hai" else "Paper Hide kar diya gaya"
        }
    }

    fun toggleStudentBlock(student: StudentEntity) {
        viewModelScope.launch {
            val nextBlocked = !student.isBlocked
            studentDao.setBlocked(student.id, nextBlocked)
            _toastMessage.value = if (nextBlocked) {
                "${student.name} ko Block kar diya gaya"
            } else {
                "${student.name} ko Unblock kar diya gaya"
            }
        }
    }

    fun sendNotificationToAllStudents(title: String, message: String, boardTag: String) {
        if (title.isBlank() || message.isBlank()) {
            _toastMessage.value = "Notification title aur message likhein"
            return
        }
        viewModelScope.launch {
            notificationDao.insertNotification(
                NotificationEntity(
                    title = title.trim(),
                    message = message.trim(),
                    boardTag = boardTag,
                    isRead = false
                )
            )
            NotificationHelper.sendAdminBroadcastNotification(
                getApplication(),
                title.trim(),
                message.trim()
            )
            _toastMessage.value = "Sabhi students ke phone me notification bhej diya gaya!"
        }
    }
}
