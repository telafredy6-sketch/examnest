package com.example.examnest.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.examnest.ExamNestApp
import com.example.examnest.model.ExamPaper
import com.example.examnest.model.QuizAttempt
import com.example.examnest.model.RevisionRoutine
import com.example.examnest.model.TopicStats
import com.example.examnest.model.UserContribution
import com.example.examnest.model.UserProfile
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ExamNestApp
    private val examRepository = app.examRepository
    private val quizRepository = app.quizRepository
    private val routineRepository = app.routineRepository
    private val contributionRepository = app.contributionRepository

    val allExams: StateFlow<List<ExamPaper>> = examRepository.allApprovedExams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedExams: StateFlow<List<ExamPaper>> = examRepository.bookmarkedExams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalDownloads: StateFlow<Int> = examRepository.totalDownloads
        .map { it ?: 15400 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 15400)

    val routines: StateFlow<List<RevisionRoutine>> = routineRepository.allRoutines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttempts: StateFlow<List<QuizAttempt>> = quizRepository.allAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userContributions: StateFlow<List<UserContribution>> = contributionRepository.allContributions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myContributionsCount: StateFlow<Int> = contributionRepository.totalCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val myApprovedCount: StateFlow<Int> = contributionRepository.approvedCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userProfile = MutableStateFlow(UserProfile())

    // Selected paper for preview bottom sheet
    private val _selectedPaperForPreview = MutableStateFlow<ExamPaper?>(null)
    val selectedPaperForPreview: StateFlow<ExamPaper?> = _selectedPaperForPreview.asStateFlow()

    // Preselected parameters when navigating to Quiz Generator
    private val _quickQuizSubject = MutableStateFlow<String?>(null)
    val quickQuizSubject: StateFlow<String?> = _quickQuizSubject.asStateFlow()

    private val _quickQuizLevel = MutableStateFlow<String?>(null)
    val quickQuizLevel: StateFlow<String?> = _quickQuizLevel.asStateFlow()

    private val _weakTopicsList = MutableStateFlow<List<String>>(emptyList())
    val weakTopicsList: StateFlow<List<String>> = _weakTopicsList.asStateFlow()

    init {
        viewModelScope.launch {
            quizAttempts.collect { attempts ->
                val (weak, _) = quizRepository.getTopicAnalytics(attempts)
                _weakTopicsList.value = weak.map { it.topic }
            }
        }
    }

    fun openPaperPreview(exam: ExamPaper) {
        _selectedPaperForPreview.value = exam
    }

    fun closePaperPreview() {
        _selectedPaperForPreview.value = null
    }

    fun toggleBookmark(exam: ExamPaper) {
        viewModelScope.launch {
            examRepository.toggleBookmark(exam)
        }
    }

    fun recordDownload(examId: String) {
        viewModelScope.launch {
            examRepository.recordDownload(examId)
        }
    }

    fun setupQuickQuiz(subject: String, level: String, weakTopics: List<String> = emptyList()) {
        _quickQuizSubject.value = subject
        _quickQuizLevel.value = level
        if (weakTopics.isNotEmpty()) {
            _weakTopicsList.value = weakTopics
        }
    }

    fun saveQuizAttempt(
        subject: String,
        level: String,
        type: String,
        averageScore: Float,
        totalQuestions: Int,
        correctCount: Int,
        topicScores: Map<String, Float>
    ) {
        viewModelScope.launch {
            quizRepository.saveAttempt(
                subject = subject,
                level = level,
                type = type,
                averageScore = averageScore,
                totalQuestions = totalQuestions,
                correctCount = correctCount,
                topicScores = topicScores
            )
        }
    }

    fun addRoutine(
        subject: String,
        frequency: String,
        questionCount: Int,
        timerMode: String,
        timePerQ: Int,
        timeTotal: Int
    ) {
        viewModelScope.launch {
            routineRepository.addRoutine(
                subject = subject,
                frequency = frequency,
                questionCount = questionCount,
                timerMode = timerMode,
                timePerQ = timePerQ,
                timeTotal = timeTotal
            )
        }
    }

    fun deleteRoutine(id: String) {
        viewModelScope.launch {
            routineRepository.deleteRoutine(id)
        }
    }

    suspend fun submitContribution(
        level: String,
        subject: String,
        paper: String?,
        year: Int,
        board: String,
        format: String,
        fileName: String,
        fileSizeMb: Double
    ): Pair<Boolean, String> {
        val result = examRepository.submitContribution(
            level = level,
            subject = subject,
            paper = paper,
            year = year,
            board = board,
            format = format,
            fileName = fileName,
            fileSizeMb = fileSizeMb
        )
        if (result.first) {
            contributionRepository.addContribution(
                ticketId = result.second,
                level = level,
                subject = subject,
                paper = paper,
                year = year,
                board = board,
                format = format,
                fileName = fileName,
                fileSizeMb = fileSizeMb
            )
        }
        return result
    }

    fun getTopicAnalytics(): Pair<List<TopicStats>, List<TopicStats>> {
        return quizRepository.getTopicAnalytics(quizAttempts.value)
    }
}
