package com.example.examnest.data.repository

import com.example.examnest.data.local.ExamDao
import com.example.examnest.model.ExamPaper
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ExamRepository(private val examDao: ExamDao) {

    val allApprovedExams: Flow<List<ExamPaper>> = examDao.getAllApprovedExams()
    val bookmarkedExams: Flow<List<ExamPaper>> = examDao.getBookmarkedExams()
    val approvedCount: Flow<Int> = examDao.getApprovedCount()
    val totalDownloads: Flow<Int?> = examDao.getTotalDownloads()

    fun filterExams(
        level: String?,
        subject: String?,
        year: Int?,
        board: String?,
        query: String?
    ): Flow<List<ExamPaper>> {
        val cleanLevel = level?.takeIf { it.isNotBlank() }
        val cleanSubject = subject?.takeIf { it.isNotBlank() }
        val cleanBoard = board?.takeIf { it.isNotBlank() }
        val cleanQuery = query?.trim()?.takeIf { it.isNotBlank() }
        return examDao.filterExams(cleanLevel, cleanSubject, year, cleanBoard, cleanQuery)
    }

    suspend fun getExamById(id: String): ExamPaper? = examDao.getExamById(id)

    suspend fun toggleBookmark(exam: ExamPaper) {
        examDao.updateBookmark(exam.id, !exam.isBookmarked)
    }

    suspend fun recordDownload(examId: String) {
        examDao.incrementDownloads(examId)
    }

    suspend fun checkDuplicate(level: String, subject: String, year: Int, board: String, paper: String?): Boolean {
        val count = examDao.checkDuplicate(level, subject, year, board, paper)
        return count > 0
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
        val isDuplicate = checkDuplicate(level, subject, year, board, paper)
        if (isDuplicate) {
            return Pair(false, "Cette épreuve existe déjà dans la base (même niveau, matière, année et board).")
        }

        val ticketId = "TKT-2026-" + UUID.randomUUID().toString().take(8).uppercase()
        val newExam = ExamPaper(
            id = "user_contrib_" + UUID.randomUUID().toString(),
            level = level,
            subject = subject,
            paper = paper,
            year = year,
            board = board,
            format = format,
            fileName = fileName,
            fileSizeMb = fileSizeMb,
            status = "approved", // auto approved for instant offline access and study in this mobile build!
            ticketId = ticketId,
            uploadedBy = "Mon Compte",
            description = "Contribution ajoutée avec succès."
        )
        examDao.insertExam(newExam)
        return Pair(true, ticketId)
    }
}
