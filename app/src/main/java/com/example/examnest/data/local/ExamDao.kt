package com.example.examnest.data.local

import androidx.room.*
import com.example.examnest.model.ExamPaper
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
    @Query("SELECT * FROM exam_papers WHERE status = 'approved' ORDER BY year DESC, subject ASC")
    fun getAllApprovedExams(): Flow<List<ExamPaper>>

    @Query("SELECT * FROM exam_papers WHERE isBookmarked = 1 ORDER BY year DESC")
    fun getBookmarkedExams(): Flow<List<ExamPaper>>

    @Query("SELECT * FROM exam_papers WHERE id = :id LIMIT 1")
    suspend fun getExamById(id: String): ExamPaper?

    @Query("""
        SELECT * FROM exam_papers 
        WHERE status = 'approved'
        AND (:level IS NULL OR level = :level)
        AND (:subject IS NULL OR subject = :subject)
        AND (:year IS NULL OR year = :year)
        AND (:board IS NULL OR board = :board)
        AND (:query IS NULL OR subject LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
        ORDER BY year DESC, downloads DESC
    """)
    fun filterExams(
        level: String?,
        subject: String?,
        year: Int?,
        board: String?,
        query: String?
    ): Flow<List<ExamPaper>>

    @Query("SELECT COUNT(*) FROM exam_papers WHERE level = :level AND subject = :subject AND year = :year AND board = :board AND (:paper IS NULL OR paper = :paper)")
    suspend fun checkDuplicate(level: String, subject: String, year: Int, board: String, paper: String?): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamPaper)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExams(exams: List<ExamPaper>)

    @Update
    suspend fun updateExam(exam: ExamPaper)

    @Query("UPDATE exam_papers SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun updateBookmark(id: String, isBookmarked: Boolean)

    @Query("UPDATE exam_papers SET downloads = downloads + 1 WHERE id = :id")
    suspend fun incrementDownloads(id: String)

    @Query("SELECT COUNT(*) FROM exam_papers WHERE status = 'approved'")
    fun getApprovedCount(): Flow<Int>

    @Query("SELECT SUM(downloads) FROM exam_papers WHERE status = 'approved'")
    fun getTotalDownloads(): Flow<Int?>
}
