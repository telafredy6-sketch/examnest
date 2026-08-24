package com.example.examnest.data.local

import androidx.room.*
import com.example.examnest.model.QuizAttempt
import com.example.examnest.model.RevisionRoutine
import com.example.examnest.model.UserContribution
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Query("SELECT * FROM revision_routines ORDER BY nextDueTimestamp ASC")
    fun getAllRoutines(): Flow<List<RevisionRoutine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RevisionRoutine)

    @Update
    suspend fun updateRoutine(routine: RevisionRoutine)

    @Query("DELETE FROM revision_routines WHERE id = :id")
    suspend fun deleteRoutine(id: String)

    @Query("UPDATE revision_routines SET lastCompletedTimestamp = :timestamp, totalSessionsCompleted = totalSessionsCompleted + 1 WHERE id = :id")
    suspend fun markRoutineCompleted(id: String, timestamp: Long)
}

@Dao
interface QuizHistoryDao {
    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun getAllAttempts(): Flow<List<QuizAttempt>>

    @Query("SELECT * FROM quiz_attempts WHERE subject = :subject ORDER BY timestamp DESC")
    fun getAttemptsBySubject(subject: String): Flow<List<QuizAttempt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: QuizAttempt)

    @Query("SELECT COUNT(*) FROM quiz_attempts")
    fun getTotalAttemptsCount(): Flow<Int>

    @Query("SELECT AVG(averageScore) FROM quiz_attempts")
    fun getOverallAverage(): Flow<Float?>
}

@Dao
interface ContributionDao {
    @Query("SELECT * FROM user_contributions ORDER BY timestamp DESC")
    fun getAllContributions(): Flow<List<UserContribution>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: UserContribution)

    @Query("SELECT COUNT(*) FROM user_contributions")
    fun getMyContributionsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_contributions WHERE status = 'approved'")
    fun getMyApprovedCount(): Flow<Int>
}
