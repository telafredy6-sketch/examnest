package com.example.examnest.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.examnest.model.ExamPaper
import com.example.examnest.model.QuizAttempt
import com.example.examnest.model.RevisionRoutine
import com.example.examnest.model.UserContribution
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ExamPaper::class,
        QuizAttempt::class,
        RevisionRoutine::class,
        UserContribution::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ExamNestDatabase : RoomDatabase() {
    abstract fun examDao(): ExamDao
    abstract fun routineDao(): RoutineDao
    abstract fun quizHistoryDao(): QuizHistoryDao
    abstract fun contributionDao(): ContributionDao

    companion object {
        @Volatile
        private var INSTANCE: ExamNestDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): ExamNestDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ExamNestDatabase::class.java,
                    "examnest_database"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Pre-populate with authentic Cameroon past papers
                        INSTANCE?.let { database ->
                            scope.launch(Dispatchers.IO) {
                                database.examDao().insertExams(PreloadedData.INITIAL_PAPERS)
                                // Prepopulate sample starter routine
                                database.routineDao().insertRoutine(
                                    RevisionRoutine(
                                        id = "sample_routine_math",
                                        subject = "Mathématiques",
                                        frequency = "quotidien",
                                        questionCount = 5,
                                        timerMode = "perQuestion",
                                        timePerQ = 2,
                                        timeTotal = 10,
                                        nextDueTimestamp = System.currentTimeMillis()
                                    )
                                )
                                // Prepopulate starter sample quiz attempt for rich progress chart
                                database.quizHistoryDao().insertAttempt(
                                    QuizAttempt(
                                        id = "sample_attempt_1",
                                        dateIso = "2026-08-20T10:00:00Z",
                                        timestamp = System.currentTimeMillis() - 86400000L * 4,
                                        subject = "Mathématiques",
                                        level = "Baccalauréat",
                                        type = "mcq",
                                        averageScore = 15.5f,
                                        totalQuestions = 10,
                                        correctCount = 8,
                                        byTopicScoresJson = """{"Fonctions exponentielles": 18.0, "Géométrie dans l'espace": 12.0, "Probabilités": 16.5}"""
                                    )
                                )
                                database.quizHistoryDao().insertAttempt(
                                    QuizAttempt(
                                        id = "sample_attempt_2",
                                        dateIso = "2026-08-22T14:30:00Z",
                                        timestamp = System.currentTimeMillis() - 86400000L * 2,
                                        subject = "Physics",
                                        level = "A-Level",
                                        type = "mcq",
                                        averageScore = 13.0f,
                                        totalQuestions = 10,
                                        correctCount = 6,
                                        byTopicScoresJson = """{"Mechanics": 15.0, "Electromagnetism": 10.5, "Thermodynamics": 13.5}"""
                                    )
                                )
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
