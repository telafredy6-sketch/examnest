package com.example.examnest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.examnest.model.ExamLevel
import com.example.examnest.ui.components.LevelBadge
import com.example.examnest.ui.theme.*
import kotlinx.coroutines.launch

enum class ContributionStep(val stepNumber: Int, val title: String) {
    INFO(1, "Informations"),
    FILE(2, "Fichier"),
    VERIFY(3, "Vérification"),
    SUCCESS(4, "Confirmation")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContributeScreen(
    onSubmitContribution: suspend (level: String, subject: String, paper: String?, year: Int, board: String, format: String, fileName: String, fileSizeMb: Double) -> Pair<Boolean, String>,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var currentStep by remember { mutableStateOf(ContributionStep.INFO) }

    // Step 1 Form state
    var selectedLevel by remember { mutableStateOf("o-level") }
    var selectedSubject by remember { mutableStateOf("Mathematics") }
    var customSubject by remember { mutableStateOf("") }
    var selectedPaper by remember { mutableStateOf("Paper 2") }
    var selectedYear by remember { mutableIntStateOf(2025) }
    var selectedBoard by remember { mutableStateOf("GCE Board") }
    var selectedFormat by remember { mutableStateOf("pdf") }

    // Step 2 Form state
    var simulatedFileName by remember { mutableStateOf("") }
    var simulatedFileSize by remember { mutableDoubleStateOf(2.1) }

    // Step 3 & 4 state
    var acceptTerms by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var generatedTicketId by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Available subjects by selected level
    val availableSubjects = remember(selectedLevel) {
        PreloadedData.SUBJECTS_BY_LEVEL[selectedLevel] ?: listOf("Mathématiques", "Physique", "Français")
    }

    // Auto-fill simulated file name based on fields
    LaunchedEffect(selectedLevel, selectedSubject, selectedPaper, selectedYear, selectedFormat) {
        val cleanSubject = (if (customSubject.isNotBlank()) customSubject else selectedSubject).replace(" ", "_")
        val paperStr = if (selectedPaper.isNotBlank()) "_${selectedPaper.replace(" ", "")}" else ""
        simulatedFileName = "${selectedLevel.uppercase()}_${selectedYear}_${cleanSubject}${paperStr}.${selectedFormat}"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp)
    ) {
        // Step indicator row
        item {
            Text(
                text = "COMMUNAUTÉ ÉTUDIANTE",
                color = EmeraldPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Déposer une épreuve",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Partage tes sujets d'examens pour enrichir la base collaborative camerounaise.",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(18.dp))

            // Stepper pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ContributionStep.entries.forEach { step ->
                    val isActive = step.stepNumber <= currentStep.stepNumber
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isActive) EmeraldPrimary else DarkBorder)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Étape ${currentStep.stepNumber}/4 : ${currentStep.title}",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Form Steps
        when (currentStep) {
            ContributionStep.INFO -> {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            // Level selection
                            Text("1. Système & Niveau d'examen", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ExamLevel.entries.forEach { level ->
                                    FilterChip(
                                        selected = selectedLevel == level.id,
                                        onClick = {
                                            selectedLevel = level.id
                                            selectedBoard = if (level == ExamLevel.O_LEVEL || level == ExamLevel.A_LEVEL) "GCE Board" else "MINESEC"
                                            selectedSubject = PreloadedData.SUBJECTS_BY_LEVEL[level.id]?.firstOrNull() ?: "Mathématiques"
                                        },
                                        label = { Text(level.shortName, fontSize = 11.sp) },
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

                            Spacer(modifier = Modifier.height(14.dp))

                            // Subject Selection
                            Text("2. Matière", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(availableSubjects) { sub ->
                                    FilterChip(
                                        selected = selectedSubject == sub && customSubject.isBlank(),
                                        onClick = {
                                            selectedSubject = sub
                                            customSubject = ""
                                        },
                                        label = { Text(sub, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldPrimary,
                                            selectedLabelColor = Color(0xFF06110A),
                                            containerColor = DarkSurfaceVariant,
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customSubject,
                                onValueChange = { customSubject = it },
                                placeholder = { Text("Ou saisir une autre matière...", color = TextSecondary, fontSize = 13.sp) },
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

                            Spacer(modifier = Modifier.height(14.dp))

                            // Paper (P1 / P2 / P3) if GCE
                            if (selectedLevel == "o-level" || selectedLevel == "a-level") {
                                Text("3. Épreuve (Paper)", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Paper 1 (MCQ)", "Paper 2 (Theory)", "Paper 3 (Practical)").forEach { p ->
                                        val shortLabel = p.substringBefore(" (")
                                        FilterChip(
                                            selected = selectedPaper == shortLabel,
                                            onClick = { selectedPaper = shortLabel },
                                            label = { Text(p, fontSize = 11.sp) },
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
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            // Session Year
                            Text("4. Année de Session", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(PreloadedData.YEARS_LIST) { year ->
                                    FilterChip(
                                        selected = selectedYear == year,
                                        onClick = { selectedYear = year },
                                        label = { Text("$year", fontSize = 12.sp) },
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

                            // Format
                            Text("5. Format du document", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("pdf" to "PDF", "image" to "Image (JPG/PNG)", "word" to "Word (.docx)").forEach { (fKey, fLabel) ->
                                    FilterChip(
                                        selected = selectedFormat == fKey,
                                        onClick = { selectedFormat = fKey },
                                        label = { Text(fLabel, fontSize = 12.sp) },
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

                            Button(
                                onClick = { currentStep = ContributionStep.FILE },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color(0xFF06110A)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(vertical = 12.dp)
                            ) {
                                Text("Continuer vers le fichier →", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            ContributionStep.FILE -> {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, tint = EmeraldLight, modifier = Modifier.size(32.dp))
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Fichier du sujet",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Format sélectionné : ${selectedFormat.uppercase()}",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Description, contentDescription = null, tint = EmeraldPrimary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = simulatedFileName,
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${simulatedFileSize} Mo • Prêt pour le téléversement",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { currentStep = ContributionStep.INFO },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(DarkBorder)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("← Retour")
                                }

                                Button(
                                    onClick = { currentStep = ContributionStep.VERIFY },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color(0xFF06110A)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Vérifier →", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            ContributionStep.VERIFY -> {
                val effectiveSubject = if (customSubject.isNotBlank()) customSubject else selectedSubject
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Récapitulatif de la contribution",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            SummaryRow(label = "Niveau", value = selectedLevel.uppercase())
                            SummaryRow(label = "Matière", value = effectiveSubject)
                            if (selectedLevel == "o-level" || selectedLevel == "a-level") {
                                SummaryRow(label = "Épreuve", value = selectedPaper)
                            }
                            SummaryRow(label = "Session", value = "$selectedYear")
                            SummaryRow(label = "Board", value = selectedBoard)
                            SummaryRow(label = "Fichier", value = simulatedFileName)

                            Spacer(modifier = Modifier.height(16.dp))

                            if (errorMessage != null) {
                                Text(
                                    text = errorMessage!!,
                                    color = RedAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = acceptTerms,
                                    onCheckedChange = { acceptTerms = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = EmeraldPrimary,
                                        uncheckedColor = TextSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Je confirme que ce sujet est conforme aux examens officiels et exempt de contenus inappropriés.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { currentStep = ContributionStep.FILE },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(DarkBorder)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("← Modifier")
                                }

                                Button(
                                    onClick = {
                                        if (acceptTerms) {
                                            isSubmitting = true
                                            errorMessage = null
                                            coroutineScope.launch {
                                                val (success, resultMsg) = onSubmitContribution(
                                                    selectedLevel,
                                                    effectiveSubject,
                                                    if (selectedLevel == "o-level" || selectedLevel == "a-level") selectedPaper else null,
                                                    selectedYear,
                                                    selectedBoard,
                                                    selectedFormat,
                                                    simulatedFileName,
                                                    simulatedFileSize
                                                )
                                                isSubmitting = false
                                                if (success) {
                                                    generatedTicketId = resultMsg
                                                    currentStep = ContributionStep.SUCCESS
                                                } else {
                                                    errorMessage = resultMsg
                                                }
                                            }
                                        }
                                    },
                                    enabled = acceptTerms && !isSubmitting,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color(0xFF06110A)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    if (isSubmitting) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color(0xFF06110A), strokeWidth = 2.dp)
                                    } else {
                                        Text("Soumettre ✓", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ContributionStep.SUCCESS -> {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, EmeraldDark, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🎉", fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Contribution Validée !",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Merci pour ta contribution à la communauté étudiante du Cameroun. L'épreuve est immédiatement disponible pour la consultation et les quiz d'entraînement.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Ticket ID box
                            Box(
                                modifier = Modifier
                                    .background(EmeraldContainer, RoundedCornerShape(10.dp))
                                    .border(1.dp, EmeraldLight.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("NUMÉRO DE SUIVI (TICKET)", color = EmeraldLight, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = generatedTicketId, color = OnEmeraldContainer, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = onFinish,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color(0xFF06110A)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(vertical = 12.dp)
                            ) {
                                Text("Retourner à la base d'épreuves", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 13.sp)
        Text(text = value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
