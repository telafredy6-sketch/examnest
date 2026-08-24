package com.example.examnest.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "user_contributions")
data class UserContribution(
    @PrimaryKey val id: String,
    val ticketId: String,
    val level: String,
    val subject: String,
    val paper: String? = null,
    val year: Int,
    val board: String,
    val format: String,
    val fileName: String,
    val fileSizeMb: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "pending" // "pending", "approved", "rejected"
)

@Serializable
data class UserProfile(
    val id: String = "user_1",
    val name: String = "Fredy Tela",
    val email: String = "itsuomimeffotela@gmail.com",
    val isLoggedIn: Boolean = true,
    val targetExam: String = "Baccalauréat",
    val favoriteSubject: String = "Mathématiques",
    val anthropicApiKey: String = ""
)
