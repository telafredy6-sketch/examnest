package com.example.examnest.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class QuizQuestion(
    val numero: Int,
    val notion: String,
    val enonce: String,
    val options: List<String> = emptyList(),
    val reponse: String = "",
    val bareme: String = "",
    val elementsReponse: String = "",
    val userAnswer: String = "",
    val isCorrect: Boolean? = null,
    val scoreSur20: Float? = null,
    val feedback: String? = null
)

@Serializable
data class GeneratedExam(
    val subject: String,
    val level: String,
    val type: String, // "mcq", "structural", "life"
    val difficulty: String, // "facile", "moyen", "difficile"
    val timePerQ: Int = 2,
    val questions: List<QuizQuestion> = emptyList(),
    val scheduleId: String? = null
)

@Serializable
@Entity(tableName = "quiz_attempts")
data class QuizAttempt(
    @PrimaryKey val id: String,
    val dateIso: String,
    val timestamp: Long = System.currentTimeMillis(),
    val subject: String,
    val level: String,
    val type: String,
    val averageScore: Float,
    val totalQuestions: Int,
    val correctCount: Int,
    val byTopicScoresJson: String // Serialized Map<String, Float>
)

@Serializable
data class TopicStats(
    val topic: String,
    val averageScore: Float,
    val totalAttempts: Int
)
