package com.example.examnest.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.examnest.model.ExamPaper
import com.example.examnest.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperPreviewSheet(
    exam: ExamPaper,
    onDismiss: () -> Unit,
    onGenerateQuiz: (ExamPaper) -> Unit,
    onDownloadComplete: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var isDownloaded by remember { mutableStateOf(false) }

    val sampleQuestions = remember(exam.sampleQuestionsJson) {
        try {
            Json.decodeFromString<List<String>>(exam.sampleQuestionsJson)
        } catch (e: Exception) {
            listOf(
                "Exercice 1 : Questions fondamentales de cours et restitution organisée des connaissances.",
                "Exercice 2 : Résolution de problème et étude de cas pratique.",
                "Exercice 3 : Analyse critique de documents et synthèse."
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = DarkBorder) },
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildString {
                            append(exam.subject)
                            if (!exam.paper.isNullOrBlank()) {
                                append(" — ")
                                append(exam.paper)
                            }
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Session ${exam.year} • ${exam.board}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                LevelBadge(level = exam.level)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Badges row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FormatBadge(format = exam.format)
                BoardBadge(board = exam.board)
                Box(
                    modifier = Modifier
                        .background(DarkSurfaceVariant, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${exam.fileSizeMb} Mo",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Description / Syllabus note
            if (exam.description.isNotBlank()) {
                Text(
                    text = "Aperçu & Objectifs du sujet",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = exam.description,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Sample Questions preview
            Text(
                text = "Structure & Extraits de l'épreuve",
                style = MaterialTheme.typography.labelLarge,
                color = GoldAccent,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            sampleQuestions.forEachIndexed { index, question ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(EmeraldDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                color = EmeraldLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = question,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Download Progress simulation
            if (isDownloading) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Téléchargement sécurisé...", fontSize = 12.sp, color = TextSecondary)
                        Text("${(downloadProgress * 100).toInt()}%", fontSize = 12.sp, color = EmeraldLight)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = EmeraldPrimary,
                        trackColor = DarkBorder
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (!isDownloaded && !isDownloading) {
                            isDownloading = true
                            coroutineScope.launch {
                                for (step in 1..10) {
                                    delay(80)
                                    downloadProgress = step / 10f
                                }
                                isDownloading = false
                                isDownloaded = true
                                onDownloadComplete(exam.id)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDownloaded) EmeraldDark else EmeraldPrimary,
                        contentColor = if (isDownloaded) EmeraldLight else Color(0xFF06110A)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = if (isDownloaded) Icons.Filled.CheckCircle else Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isDownloaded) "Téléchargé" else "Télécharger (${exam.fileSizeMb} Mo)",
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        onDismiss()
                        onGenerateQuiz(exam)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldDark,
                        contentColor = EmeraldLight
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Psychology,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "S'entraîner",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
