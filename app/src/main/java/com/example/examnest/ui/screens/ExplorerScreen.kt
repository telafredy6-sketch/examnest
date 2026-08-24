package com.example.examnest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.examnest.data.local.PreloadedData
import com.example.examnest.model.ExamLevel
import com.example.examnest.model.ExamPaper
import com.example.examnest.ui.components.ExamCard
import com.example.examnest.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorerScreen(
    exams: List<ExamPaper>,
    initialLevelFilter: String? = null,
    initialBoardFilter: String? = null,
    onExamClick: (ExamPaper) -> Unit,
    onBookmarkToggle: (ExamPaper) -> Unit,
    onPracticeWithAI: (ExamPaper) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf(initialLevelFilter) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var selectedBoard by remember { mutableStateOf(initialBoardFilter) }
    var showFilterSheet by remember { mutableStateOf(false) }

    // Dynamic subjects list based on selected level
    val availableSubjects = remember(selectedLevel) {
        val currentLevel = selectedLevel
        if (currentLevel != null) {
            PreloadedData.SUBJECTS_BY_LEVEL[currentLevel.lowercase()] ?: emptyList()
        } else {
            PreloadedData.SUBJECTS_BY_LEVEL.values.flatten().distinct().sorted()
        }
    }

    // Filtered list
    val filteredExams = remember(exams, searchQuery, selectedLevel, selectedSubject, selectedYear, selectedBoard) {
        val currLevel = selectedLevel
        val currSubject = selectedSubject
        val currYear = selectedYear
        val currBoard = selectedBoard

        exams.filter { exam ->
            val matchesQuery = searchQuery.isBlank() ||
                exam.subject.contains(searchQuery, ignoreCase = true) ||
                exam.description.contains(searchQuery, ignoreCase = true) ||
                (exam.paper?.contains(searchQuery, ignoreCase = true) == true) ||
                exam.year.toString().contains(searchQuery)

            val matchesLevel = currLevel == null || exam.level.equals(currLevel, ignoreCase = true)
            val matchesSubject = currSubject == null || exam.subject.equals(currSubject, ignoreCase = true)
            val matchesYear = currYear == null || exam.year == currYear
            val matchesBoard = currBoard == null || exam.board.contains(currBoard, ignoreCase = true)

            matchesQuery && matchesLevel && matchesSubject && matchesYear && matchesBoard
        }
    }

    val activeFiltersCount = listOfNotNull(selectedLevel, selectedSubject, selectedYear, selectedBoard).size

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "BASE D'ÉPREUVES",
                        color = EmeraldPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Explorer les épreuves",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Filtre par système, niveau, matière, année ou board officiel.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Search text field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Rechercher (ex: Mathématiques, 2024, Paper 2...)", color = TextSecondary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Effacer", tint = TextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick Filter Button Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { showFilterSheet = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeFiltersCount > 0) EmeraldPrimary else DarkSurface,
                                contentColor = if (activeFiltersCount > 0) Color(0xFF06110A) else TextPrimary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = if (activeFiltersCount == 0) ButtonDefaults.outlinedButtonBorder.copy(
                                brush = androidx.compose.ui.graphics.SolidColor(DarkBorder)
                            ) else null,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Filled.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activeFiltersCount > 0) "Filtres ($activeFiltersCount)" else "Tous les filtres",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        if (activeFiltersCount > 0 || searchQuery.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedLevel = null
                                    selectedSubject = null
                                    selectedYear = null
                                    selectedBoard = null
                                }
                            ) {
                                Text("Réinitialiser", color = RedAccent, fontSize = 12.sp)
                            }
                        }
                    }

                    // Active filter tags horizontally
                    if (activeFiltersCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            selectedLevel?.let { lvl ->
                                item {
                                    ActiveFilterChip(label = "Niveau : $lvl", onRemove = { selectedLevel = null })
                                }
                            }
                            selectedSubject?.let { sub ->
                                item {
                                    ActiveFilterChip(label = "Matière : $sub", onRemove = { selectedSubject = null })
                                }
                            }
                            selectedYear?.let { yr ->
                                item {
                                    ActiveFilterChip(label = "Année : $yr", onRemove = { selectedYear = null })
                                }
                            }
                            selectedBoard?.let { brd ->
                                item {
                                    ActiveFilterChip(label = "Board : $brd", onRemove = { selectedBoard = null })
                                }
                            }
                        }
                    }
                }
            }

            // Results count
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredExams.size} épreuve(s) trouvée(s)",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Empty state or Items
            if (filteredExams.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🔍", fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Aucune épreuve trouvée",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Essaie d'ajuster tes filtres de recherche ou de réinitialiser les critères.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    searchQuery = ""
                                    selectedLevel = null
                                    selectedSubject = null
                                    selectedYear = null
                                    selectedBoard = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color(0xFF06110A)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Voir toutes les épreuves", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredExams, key = { it.id }) { exam ->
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
    }

    // Comprehensive Filter Bottom Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = DarkSurface,
            dragHandle = { BottomSheetDefaults.DragHandle(color = DarkBorder) },
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filtrer la base d'épreuves",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { showFilterSheet = false }) {
                        Icon(Icons.Filled.Close, contentDescription = "Fermer", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Level Filter
                Text("Système / Niveau", style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { selectedLevel = null; selectedSubject = null },
                            label = { Text("Tous") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color(0xFF06110A),
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                    items(ExamLevel.entries) { level ->
                        FilterChip(
                            selected = selectedLevel == level.id,
                            onClick = { selectedLevel = level.id; selectedSubject = null },
                            label = { Text(level.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color(0xFF06110A),
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Board Filter
                Text("Board Officiel", style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedBoard == null,
                        onClick = { selectedBoard = null },
                        label = { Text("Tous") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color(0xFF06110A),
                            containerColor = DarkSurfaceVariant,
                            labelColor = TextSecondary
                        )
                    )
                    FilterChip(
                        selected = selectedBoard == "GCE Board",
                        onClick = { selectedBoard = if (selectedBoard == "GCE Board") null else "GCE Board" },
                        label = { Text("Cameroon GCE Board") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color(0xFF06110A),
                            containerColor = DarkSurfaceVariant,
                            labelColor = TextSecondary
                        )
                    )
                    FilterChip(
                        selected = selectedBoard == "MINESEC",
                        onClick = { selectedBoard = if (selectedBoard == "MINESEC") null else "MINESEC" },
                        label = { Text("MINESEC") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color(0xFF06110A),
                            containerColor = DarkSurfaceVariant,
                            labelColor = TextSecondary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Year Filter
                Text("Année de session", style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedYear == null,
                            onClick = { selectedYear = null },
                            label = { Text("Toutes") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color(0xFF06110A),
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                    items(PreloadedData.YEARS_LIST) { year ->
                        FilterChip(
                            selected = selectedYear == year,
                            onClick = { selectedYear = if (selectedYear == year) null else year },
                            label = { Text("$year") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color(0xFF06110A),
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Apply Button
                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color(0xFF06110A)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text("Appliquer les filtres (${filteredExams.size} résultats)", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ActiveFilterChip(
    label: String,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(EmeraldDark, RoundedCornerShape(50.dp))
            .border(1.dp, EmeraldLight.copy(alpha = 0.5f), RoundedCornerShape(50.dp))
            .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, color = EmeraldLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Supprimer",
                tint = EmeraldLight,
                modifier = Modifier
                    .size(14.dp)
                    .clickable(onClick = onRemove)
            )
        }
    }
}
