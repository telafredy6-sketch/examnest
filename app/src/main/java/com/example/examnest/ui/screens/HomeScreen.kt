package com.example.examnest.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.examnest.model.ExamLevel
import com.example.examnest.model.ExamPaper
import com.example.examnest.ui.components.ExamCard
import com.example.examnest.ui.components.StatBox
import com.example.examnest.ui.theme.*

@Composable
fun HomeScreen(
    exams: List<ExamPaper>,
    totalDownloads: Int,
    onNavigateToExplorer: (String?) -> Unit,
    onNavigateToContribute: () -> Unit,
    onNavigateToBoards: () -> Unit,
    onExamClick: (ExamPaper) -> Unit,
    onBookmarkToggle: (ExamPaper) -> Unit,
    onPracticeWithAI: (ExamPaper) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLevelFilter by remember { mutableStateOf<String?>(null) }

    val filteredExams = remember(exams, selectedLevelFilter) {
        if (selectedLevelFilter == null) exams else exams.filter { it.level.equals(selectedLevelFilter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                EmeraldDark,
                                Color(0xFF0C1D13),
                                DarkBackground
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Eyebrow badge
                    Box(
                        modifier = Modifier
                            .background(Color(0x22FFFFFF), RoundedCornerShape(50.dp))
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(50.dp))
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "📚 O-Level · A-Level · Probatoire · BAC",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Les épreuves passées,",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "à portée de main",
                        style = MaterialTheme.typography.displayMedium,
                        color = EmeraldLight,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "ExamNest rassemble les sujets d'examens officiels du Cameroun — GCE et système francophone — partagés gratuitement par la communauté étudiante.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Hero Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onNavigateToExplorer(null) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color(0xFF06110A)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Explorer", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onNavigateToContribute,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0x22FFFFFF),
                                contentColor = TextPrimary
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = Brush.linearGradient(listOf(Color(0x44FFFFFF), Color(0x22FFFFFF)))
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Contribuer", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Stats Row
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBox(
                        number = "${exams.size}",
                        label = "Épreuves",
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        number = "35+",
                        label = "Contributeurs",
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        number = "${totalDownloads.coerceAtLeast(15400)}",
                        label = "Téléchargements",
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        number = "2",
                        label = "Systèmes",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // System / Level Quick Filter Chips
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Systèmes & Niveaux",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onNavigateToBoards) {
                        Text("Voir les boards", color = EmeraldLight, fontSize = 13.sp)
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedLevelFilter == null,
                            onClick = { selectedLevelFilter = null },
                            label = { Text("Tous (${exams.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color(0xFF06110A),
                                containerColor = DarkSurface,
                                labelColor = TextSecondary
                            )
                        )
                    }
                    items(ExamLevel.entries) { level ->
                        val count = exams.count { it.level.equals(level.id, ignoreCase = true) }
                        FilterChip(
                            selected = selectedLevelFilter == level.id,
                            onClick = { selectedLevelFilter = if (selectedLevelFilter == level.id) null else level.id },
                            label = { Text("${level.displayName} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color(0xFF06110A),
                                containerColor = DarkSurface,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        // Feature Highlights
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "POURQUOI EXAMNEST",
                    color = EmeraldPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Conçu pour les élèves camerounais",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeatureHighlightCard(
                        icon = "🗂️",
                        title = "2 Systèmes",
                        desc = "GCE Board (Anglophone) et MINESEC (Francophone) réunis.",
                        modifier = Modifier.weight(1f)
                    )
                    FeatureHighlightCard(
                        icon = "⚡",
                        title = "Générateur IA",
                        desc = "Quiz interactifs calibrés sur le programme officiel.",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Popular Exams Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Épreuves en vedette",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { onNavigateToExplorer(selectedLevelFilter) }) {
                    Text("Tout voir (${filteredExams.size})", color = EmeraldLight, fontSize = 13.sp)
                }
            }
        }

        // Exam Cards List
        items(filteredExams.take(6), key = { it.id }) { exam ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                ExamCard(
                    exam = exam,
                    onCardClick = { onExamClick(exam) },
                    onBookmarkToggle = { onBookmarkToggle(exam) },
                    onDownloadClick = { onExamClick(exam) },
                    onPracticeWithAI = { onPracticeWithAI(exam) }
                )
            }
        }
    }
}

@Composable
private fun FeatureHighlightCard(
    icon: String,
    title: String,
    desc: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}
