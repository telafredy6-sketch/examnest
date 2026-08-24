package com.example.examnest.data.repository

import com.example.examnest.data.local.ContributionDao
import com.example.examnest.data.local.QuizHistoryDao
import com.example.examnest.data.local.RoutineDao
import com.example.examnest.model.QuizAttempt
import com.example.examnest.model.RevisionRoutine
import com.example.examnest.model.TopicStats
import com.example.examnest.model.UserContribution
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class QuizRepository(private val quizHistoryDao: QuizHistoryDao) {
    private val json = Json { ignoreUnknownKeys = true }

    val allAttempts: Flow<List<QuizAttempt>> = quizHistoryDao.getAllAttempts()
    val totalAttempts: Flow<Int> = quizHistoryDao.getTotalAttemptsCount()
    val overallAverage: Flow<Float?> = quizHistoryDao.getOverallAverage()

    suspend fun saveAttempt(
        subject: String,
        level: String,
        type: String,
        averageScore: Float,
        totalQuestions: Int,
        correctCount: Int,
        topicScores: Map<String, Float>
    ): QuizAttempt {
        val attempt = QuizAttempt(
            id = UUID.randomUUID().toString(),
            dateIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date()),
            timestamp = System.currentTimeMillis(),
            subject = subject,
            level = level,
            type = type,
            averageScore = averageScore,
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            byTopicScoresJson = json.encodeToString(topicScores)
        )
        quizHistoryDao.insertAttempt(attempt)
        return attempt
    }

    fun getTopicAnalytics(attempts: List<QuizAttempt>): Pair<List<TopicStats>, List<TopicStats>> {
        val topicScores = mutableMapOf<String, MutableList<Float>>()
        
        attempts.forEach { attempt ->
            try {
                val map: Map<String, Float> = json.decodeFromString(attempt.byTopicScoresJson)
                map.forEach { (topic, score) ->
                    topicScores.getOrPut(topic) { mutableListOf() }.add(score)
                }
            } catch (e: Exception) {
                // Fallback ignore parse error
            }
        }

        val allTopics = topicScores.map { (topic, scores) ->
            TopicStats(
                topic = topic,
                averageScore = scores.sum() / scores.size,
                totalAttempts = scores.size
            )
        }

        val weakTopics = allTopics.filter { it.averageScore < 12f }.sortedBy { it.averageScore }
        val strongTopics = allTopics.filter { it.averageScore >= 12f }.sortedByDescending { it.averageScore }

        return Pair(weakTopics, strongTopics)
    }
}

class RoutineRepository(private val routineDao: RoutineDao) {
    val allRoutines: Flow<List<RevisionRoutine>> = routineDao.getAllRoutines()

    suspend fun addRoutine(
        subject: String,
        frequency: String,
        questionCount: Int,
        timerMode: String,
        timePerQ: Int,
        timeTotal: Int
    ): RevisionRoutine {
        val routine = RevisionRoutine(
            id = UUID.randomUUID().toString(),
            subject = subject,
            frequency = frequency,
            questionCount = questionCount,
            timerMode = timerMode,
            timePerQ = timePerQ,
            timeTotal = timeTotal,
            nextDueTimestamp = calculateNextDue(frequency)
        )
        routineDao.insertRoutine(routine)
        return routine
    }

    suspend fun deleteRoutine(id: String) {
        routineDao.deleteRoutine(id)
    }

    suspend fun completeRoutineSession(id: String, frequency: String) {
        val nextDue = calculateNextDue(frequency)
        routineDao.markRoutineCompleted(id, System.currentTimeMillis())
    }

    private fun calculateNextDue(frequency: String): Long {
        val now = System.currentTimeMillis()
        return when (frequency) {
            "quotidien" -> now + 86400000L
            "hebdomadaire" -> now + 86400000L * 7
            "mensuel" -> now + 86400000L * 30
            "annuel" -> now + 86400000L * 365
            else -> now + 86400000L
        }
    }
}

class ContributionRepository(private val contributionDao: ContributionDao) {
    val allContributions: Flow<List<UserContribution>> = contributionDao.getAllContributions()
    val totalCount: Flow<Int> = contributionDao.getMyContributionsCount()
    val approvedCount: Flow<Int> = contributionDao.getMyApprovedCount()

    suspend fun addContribution(
        ticketId: String,
        level: String,
        subject: String,
        paper: String?,
        year: Int,
        board: String,
        format: String,
        fileName: String,
        fileSizeMb: Double
    ) {
        val contrib = UserContribution(
            id = UUID.randomUUID().toString(),
            ticketId = ticketId,
            level = level,
            subject = subject,
            paper = paper,
            year = year,
            board = board,
            format = format,
            fileName = fileName,
            fileSizeMb = fileSizeMb,
            status = "approved"
        )
        contributionDao.insertContribution(contrib)
    }
}
