package com.example.examnest

import android.app.Application
import com.example.examnest.data.local.ExamNestDatabase
import com.example.examnest.data.repository.ContributionRepository
import com.example.examnest.data.repository.ExamRepository
import com.example.examnest.data.repository.QuizRepository
import com.example.examnest.data.repository.RoutineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class ExamNestApp : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { ExamNestDatabase.getDatabase(this, applicationScope) }
    val examRepository by lazy { ExamRepository(database.examDao()) }
    val quizRepository by lazy { QuizRepository(database.quizHistoryDao()) }
    val routineRepository by lazy { RoutineRepository(database.routineDao()) }
    val contributionRepository by lazy { ContributionRepository(database.contributionDao()) }
}
