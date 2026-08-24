package com.example.examnest.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

enum class ExamLevel(val id: String, val displayName: String, val shortName: String) {
    O_LEVEL("o-level", "O-Level (GCE)", "O-LEVEL"),
    A_LEVEL("a-level", "A-Level (GCE)", "A-LEVEL"),
    PROBATOIRE("probatoire", "Probatoire", "PROBATOIRE"),
    BACCALAUREAT("baccalaureat", "Baccalauréat", "BAC");

    companion object {
        fun fromId(id: String): ExamLevel {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: O_LEVEL
        }
    }
}

enum class ExamBoard(val displayName: String, val code: String) {
    GCE_BOARD("Cameroon GCE Board", "GCE Board"),
    MINESEC("MINESEC", "MINESEC");

    companion object {
        fun fromCode(code: String): ExamBoard {
            return entries.find { it.code.equals(code, ignoreCase = true) || it.displayName.equals(code, ignoreCase = true) } ?: GCE_BOARD
        }
    }
}

enum class ExamFormat(val id: String, val label: String) {
    PDF("pdf", "PDF"),
    IMAGE("image", "Image"),
    WORD("word", "Word");

    companion object {
        fun fromId(id: String): ExamFormat {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: PDF
        }
    }
}

@Serializable
@Entity(tableName = "exam_papers")
data class ExamPaper(
    @PrimaryKey val id: String,
    val level: String, // "o-level", "a-level", "probatoire", "baccalaureat"
    val subject: String,
    val paper: String? = null, // "Paper 1", "Paper 2", "Paper 3"
    val year: Int,
    val board: String, // "GCE Board", "MINESEC"
    val format: String = "pdf",
    val fileName: String,
    val fileSizeMb: Double = 1.8,
    val downloads: Int = 0,
    val isBookmarked: Boolean = false,
    val description: String = "",
    val sampleQuestionsJson: String = "[]",
    val status: String = "approved", // "approved", "pending", "rejected"
    val uploadedBy: String = "Community",
    val ticketId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
