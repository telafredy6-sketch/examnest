package com.example.examnest.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "revision_routines")
data class RevisionRoutine(
    @PrimaryKey val id: String,
    val subject: String,
    val frequency: String, // "quotidien", "hebdomadaire", "mensuel", "annuel"
    val questionCount: Int = 10,
    val timerMode: String = "perQuestion", // "perQuestion", "total"
    val timePerQ: Int = 2,
    val timeTotal: Int = 20,
    val nextDueTimestamp: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val lastCompletedTimestamp: Long? = null,
    val totalSessionsCompleted: Int = 0
)

val FREQUENCY_LABELS = mapOf(
    "quotidien" to "Quotidien",
    "hebdomadaire" to "Hebdomadaire",
    "mensuel" to "Mensuel",
    "annuel" to "Annuel"
)
