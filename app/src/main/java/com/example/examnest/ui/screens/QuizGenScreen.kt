package com.example.examnest.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.examnest.data.local.PreloadedData
import com.example.examnest.data.repository.QuestGenEngine
import com.example.examnest.model.GeneratedExam
import com.example.examnest.model.QuizQuestion
import com.example.examnest.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class QuizPhase {
    CONFIG,
    EXAM_TAKING,
    CORRECTION
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizGenScreen(
    initialSubject: String? = null,
    initialLevel: String? = null,
    weakTopics: List<String> = emptyList(),
    onSaveAttempt: (subject: String, level: String, type: String, avgScore: Float, totalQ: Int, correctQ: Int, topicScores: Map<String, Float>) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var currentPhase by remember { mutableStateOf(QuizPhase.CONFIG) }

    // Configuration State
    var subject by remember { mutableStateOf(initialSubject ?: "Mathématiques") }
    var selectedLevel by remember { mutableStateOf(initialLevel ?: "Baccalauréat") }
    var selectedType by remember { mutableStateOf("mcq") } // "mcq", "structural", "life"
    var selectedDifficulty by remember { mutableStateOf("moyen") } // "facile", "moyen", "difficile"
    var questionCount by remember { mutableIntStateOf(5) }
    var timePerQ by remember { mutableIntStateOf(2) }
    var targetedTopics by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    // Exam Running State
    var currentExam by remember { mutableStateOf<GeneratedExam?>(null) }
    var userAnswers by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var remainingSeconds by remember { mutableIntStateOf(120) }
    var isTimerRunning by remember { mutableStateOf(false) }

    // Correction State
    var evaluatedQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var overallAverageScore by remember { mutableFloatStateOf(0f) }

    // Timer loop during exam taking
    LaunchedEffect(currentPhase, isTimerRunning, remainingSeconds) {
        if (currentPhase == QuizPhase.EXAM_TAKING && isTimerRunning && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
        }
    }

    // Update if initialSubject or initialLevel changes
    LaunchedEffect(initialSubject, initialLevel) {
        if (!initialSubject.isNullOrBlank()) subject = initialSubject
        if (!initialLevel.isNullOrBlank()) selectedLevel = initialLevel
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        when (currentPhase) {
            QuizPhase.CONFIG -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp)
                ) {
                    item {
                        Text(
                            text = "GÉNÉRATEUR IA — QUESTGEN",
                            color = EmeraldPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Nouvel examen d'entraînement",
                            style = MaterialTheme.typography.displayMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Configure les paramètres de ton quiz selon le programme camerounais.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    // Form Card
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                // Subject Field
                                Text("Matière", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = subject,
                                    onValueChange = { subject = it },
                                    placeholder = { Text("Ex: Mathématiques, Physique, Biologie...", color = TextSecondary) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = DarkSurfaceVariant,
                                        unfocusedContainerColor = DarkSurfaceVariant,
                                        focusedBorderColor = EmeraldPrimary,
                                        unfocusedBorderColor = DarkBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Level / Class Dropdown row
                                Text("Classe / Niveau", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(PreloadedData.CLASSES_LIST) { cls ->
                                        FilterChip(
                                            selected = selectedLevel == cls,
                                            onClick = { selectedLevel = cls },
                                            label = { Text(cls, fontSize = 12.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EmeraldPrimary,
                                                selectedLabelColor = Color(0xFF06110A),
                                                containerColor = DarkSurfaceVariant,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Question Type Chips
                                Text("Type de question", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val types = listOf(
                                        "mcq" to "QCM (Choix multiple)",
                                        "structural" to "Structural",
                                        "life" to "Life Questions"
                                    )
                                    types.forEach { (typeKey, typeLabel) ->
                                        FilterChip(
                                            selected = selectedType == typeKey,
                                            onClick = { selectedType = typeKey },
                                            label = { Text(typeLabel, fontSize = 12.sp) },
                                            modifier = Modifier.weight(1f),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EmeraldPrimary,
                                                selectedLabelColor = Color(0xFF06110A),
                                                containerColor = DarkSurfaceVariant,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Difficulty Chips
                                Text("Difficulté", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("facile" to "Facile", "moyen" to "Moyen", "difficile" to "Difficile").forEach { (diffKey, diffLabel) ->
                                        FilterChip(
                                            selected = selectedDifficulty == diffKey,
                                            onClick = { selectedDifficulty = diffKey },
                                            label = { Text(diffLabel, fontSize = 12.sp) },
                                            modifier = Modifier.weight(1f),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = if (diffKey == "difficile") RedAccent else EmeraldPrimary,
                                                selectedLabelColor = Color(0xFF06110A),
                                                containerColor = DarkSurfaceVariant,
                                                labelColor = TextSecondary
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Question Count & Time Per Question
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Nombre de questions", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(DarkSurfaceVariant, RoundedCornerShape(10.dp))
                                                .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            IconButton(
                                                onClick = { if (questionCount > 1) questionCount -= 1 },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Filled.Remove, contentDescription = "Diminuer", tint = EmeraldLight)
                                            }
                                            Text(
                                                text = "$questionCount",
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )
                                            IconButton(
                                                onClick = { if (questionCount < 20) questionCount += 1 },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = "Augmenter", tint = EmeraldLight)
                                            }
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Temps / question", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(DarkSurfaceVariant, RoundedCornerShape(10.dp))
                                                .border(1.dp, DarkBorder, RoundedCornerShape(10.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            IconButton(
                                                onClick = { if (timePerQ > 1) timePerQ -= 1 },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Filled.Remove, contentDescription = "Diminuer", tint = EmeraldLight)
                                            }
                                            Text(
                                                text = "$timePerQ min",
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                            IconButton(
                                                onClick = { if (timePerQ < 10) timePerQ += 1 },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = "Augmenter", tint = EmeraldLight)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Targeted Topics
                                Text("Notions à cibler en priorité (optionnel)", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = targetedTopics,
                                    onValueChange = { targetedTopics = it },
                                    placeholder = { Text("Ex : Fonctions exponentielles, Lois de Newton...", color = TextSecondary, fontSize = 13.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = DarkSurfaceVariant,
                                        unfocusedContainerColor = DarkSurfaceVariant,
                                        focusedBorderColor = EmeraldPrimary,
                                        unfocusedBorderColor = DarkBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )

                                if (weakTopics.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "⚡ Renforcement actif sur vos notions faibles : ${weakTopics.take(3).joinToString(", ")}",
                                        color = GoldAccent,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Generate Button
                                Button(
                                    onClick = {
                                        if (subject.isNotBlank()) {
                                            isGenerating = true
                                            coroutineScope.launch {
                                                delay(400) // Brief smooth transition
                                                val questions = QuestGenEngine.generateQuestions(
                                                    subject = subject,
                                                    level = selectedLevel,
                                                    type = selectedType,
                                                    count = questionCount,
                                                    difficulty = selectedDifficulty,
                                                    topics = targetedTopics,
                                                    weakTopics = weakTopics
                                                )
                                                currentExam = GeneratedExam(
                                                    subject = subject,
                                                    level = selectedLevel,
                                                    type = selectedType,
                                                    difficulty = selectedDifficulty,
                                                    timePerQ = timePerQ,
                                                    questions = questions
                                                )
                                                userAnswers = emptyMap()
                                                currentQuestionIndex = 0
                                                remainingSeconds = questionCount * timePerQ * 60
                                                isTimerRunning = true
                                                isGenerating = false
                                                currentPhase = QuizPhase.EXAM_TAKING
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color(0xFF06110A)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(vertical = 14.dp)
                                ) {
                                    if (isGenerating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color(0xFF06110A),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Génération en cours...", fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("✦ Générer l'examen", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            QuizPhase.EXAM_TAKING -> {
                val exam = currentExam
                if (exam != null && exam.questions.isNotEmpty()) {
                    val currentQuestion = exam.questions[currentQuestionIndex]
                    val minutes = remainingSeconds / 60
                    val seconds = remainingSeconds % 60

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Header Bar: Exam Info + Countdown Timer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${exam.subject} — ${exam.level}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Question ${currentQuestionIndex + 1} sur ${exam.questions.size}",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }

                            // Timer Badge
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (remainingSeconds < 60) RedContainer else EmeraldDark,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (remainingSeconds < 60) RedAccent else EmeraldLight.copy(alpha = 0.5f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Timer,
                                        contentDescription = null,
                                        tint = if (remainingSeconds < 60) RedAccent else EmeraldLight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = String.format("%02d:%02d", minutes, seconds),
                                        color = if (remainingSeconds < 60) RedAccent else EmeraldLight,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Progress Bar
                        LinearProgressIndicator(
                            progress = { (currentQuestionIndex + 1).toFloat() / exam.questions.size },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = EmeraldPrimary,
                            trackColor = DarkBorder
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Question Card Pager / Container
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface)
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp)
                            ) {
                                item {
                                    // Topic tag
                                    Box(
                                        modifier = Modifier
                                            .background(EmeraldDark, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Notion : ${currentQuestion.notion}",
                                            color = EmeraldLight,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Question Statement
                                    Text(
                                        text = currentQuestion.enonce,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        lineHeight = 22.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))
                                }

                                if (exam.type == "mcq" && currentQuestion.options.isNotEmpty()) {
                                    items(currentQuestion.options) { option ->
                                        val optionLetter = option.take(1).uppercase()
                                        val currentAnswer = userAnswers[currentQuestion.numero]
                                        val isSelected = currentAnswer == optionLetter || currentAnswer == option

                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 5.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(
                                                    1.dp,
                                                    if (isSelected) EmeraldPrimary else DarkBorder,
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    userAnswers = userAnswers + (currentQuestion.numero to optionLetter)
                                                },
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) EmeraldDark else DarkSurfaceVariant
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = {
                                                        userAnswers = userAnswers + (currentQuestion.numero to optionLetter)
                                                    },
                                                    colors = RadioButtonDefaults.colors(
                                                        selectedColor = EmeraldPrimary,
                                                        unselectedColor = TextSecondary
                                                    )
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = option,
                                                    color = if (isSelected) TextPrimary else TextSecondary,
                                                    fontSize = 14.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    item {
                                        Text(
                                            text = "Rédige ta réponse détaillée :",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = userAnswers[currentQuestion.numero] ?: "",
                                            onValueChange = {
                                                userAnswers = userAnswers + (currentQuestion.numero to it)
                                            },
                                            placeholder = { Text("Développe tes arguments, formules et démarches ici...", color = TextMuted) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = DarkSurfaceVariant,
                                                unfocusedContainerColor = DarkSurfaceVariant,
                                                focusedBorderColor = EmeraldPrimary,
                                                unfocusedBorderColor = DarkBorder,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Navigation Actions row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (currentQuestionIndex > 0) {
                                OutlinedButton(
                                    onClick = { currentQuestionIndex -= 1 },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(DarkBorder)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("← Précédent")
                                }
                            }

                            if (currentQuestionIndex < exam.questions.size - 1) {
                                Button(
                                    onClick = { currentQuestionIndex += 1 },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color(0xFF06110A)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Suivant →", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        // Submit Exam & evaluate
                                        isTimerRunning = false
                                        val evaluated = exam.questions.map { q ->
                                            val ans = userAnswers[q.numero] ?: ""
                                            val (score, feedback) = QuestGenEngine.evaluateAnswer(q, ans, exam.type)
                                            q.copy(
                                                userAnswer = ans,
                                                isCorrect = score >= 10f,
                                                scoreSur20 = score,
                                                feedback = feedback
                                            )
                                        }
                                        evaluatedQuestions = evaluated
                                        val avg = evaluated.mapNotNull { it.scoreSur20 }.average().toFloat()
                                        overallAverageScore = avg

                                        // Map topic scores
                                        val topicScores = mutableMapOf<String, Float>()
                                        evaluated.forEach { q ->
                                            q.scoreSur20?.let { score ->
                                                topicScores[q.notion] = score
                                            }
                                        }

                                        onSaveAttempt(
                                            exam.subject,
                                            exam.level,
                                            exam.type,
                                            avg,
                                            exam.questions.size,
                                            evaluated.count { it.isCorrect == true },
                                            topicScores
                                        )

                                        currentPhase = QuizPhase.CORRECTION
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color(0xFF06110A)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Soumettre pour correction ✓", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            QuizPhase.CORRECTION -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp)
                ) {
                    item {
                        Text(
                            text = "RÉSULTAT DE L'EXAMEN",
                            color = EmeraldPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Correction Pédagogique",
                            style = MaterialTheme.typography.displayMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Score Banner
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, EmeraldDark, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = EmeraldContainer)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = String.format("%.1f / 20", overallAverageScore),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = OnEmeraldContainer,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (overallAverageScore >= 16f) "Mention Très Bien ! Maîtrise remarquable du sujet."
                                    else if (overallAverageScore >= 12f) "Bien joué ! Connaissances solides sur ce chapitre."
                                    else if (overallAverageScore >= 10f) "Moyenne validée. Révisez les notions ciblées ci-dessous."
                                    else "Notions à retravailler pour progresser vers l'excellence.",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Détail question par question",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Questions Feedback List
                    items(evaluatedQuestions) { q ->
                        val isPass = (q.scoreSur20 ?: 0f) >= 10f
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, DarkBorder, RoundedCornerShape(14.dp)),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Q${q.numero} — ${q.notion}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(if (isPass) EmeraldDark else RedContainer, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "${q.scoreSur20?.toInt() ?: 0} / 20",
                                            color = if (isPass) EmeraldLight else RedAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = q.enonce,
                                    color = TextSecondary,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Feedback Box
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DarkSurfaceVariant, RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = q.feedback ?: "Correction validée.",
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { currentPhase = QuizPhase.CONFIG },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color(0xFF06110A)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Text("Nouveau Quiz d'entraînement", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
