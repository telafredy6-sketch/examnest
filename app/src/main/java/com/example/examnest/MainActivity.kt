package com.example.examnest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.examnest.ui.MainViewModel
import com.example.examnest.ui.components.PaperPreviewSheet
import com.example.examnest.ui.screens.*
import com.example.examnest.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ExamNestTheme {
                MainApp(viewModel = viewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    data object Home : Screen("home", "Accueil", Icons.Filled.Home, Icons.Outlined.Home)
    data object Explorer : Screen("explorer", "Explorer", Icons.Filled.Search, Icons.Outlined.Search)
    data object QuizGen : Screen("quiz_gen", "Générer", Icons.Filled.Psychology, Icons.Outlined.Psychology)
    data object Routines : Screen("routines", "Routines", Icons.Filled.EventRepeat, Icons.Outlined.EventRepeat)
    data object Progress : Screen("progress", "Évolution", Icons.Filled.TrendingUp, Icons.Outlined.TrendingUp)
    data object Boards : Screen("boards", "Boards", Icons.Filled.School, Icons.Outlined.School)
    data object Contribute : Screen("contribute", "Contribuer", Icons.Filled.AddCircle, Icons.Outlined.AddCircle)
    data object Profile : Screen("profile", "Profil", Icons.Filled.Person, Icons.Outlined.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    val allExams by viewModel.allExams.collectAsStateWithLifecycle()
    val bookmarkedExams by viewModel.bookmarkedExams.collectAsStateWithLifecycle()
    val totalDownloads by viewModel.totalDownloads.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val myContributionsCount by viewModel.myContributionsCount.collectAsStateWithLifecycle()
    val myApprovedCount by viewModel.myApprovedCount.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val selectedPaperForPreview by viewModel.selectedPaperForPreview.collectAsStateWithLifecycle()
    val quickQuizSubject by viewModel.quickQuizSubject.collectAsStateWithLifecycle()
    val quickQuizLevel by viewModel.quickQuizLevel.collectAsStateWithLifecycle()
    val weakTopicsList by viewModel.weakTopicsList.collectAsStateWithLifecycle()

    var explorerInitialLevel by remember { mutableStateOf<String?>(null) }
    var explorerInitialBoard by remember { mutableStateOf<String?>(null) }

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Explorer,
        Screen.QuizGen,
        Screen.Routines,
        Screen.Progress
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    ) {
                        // EQ Logo Badge
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "EN",
                                color = Color(0xFF06110A),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ExamNest",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Épreuves du Cameroun",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                actions = {
                    // Quick Action: Contribute
                    IconButton(
                        onClick = {
                            navController.navigate(Screen.Contribute.route) {
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircleOutline,
                            contentDescription = "Contribuer",
                            tint = EmeraldLight
                        )
                    }

                    // Profile Avatar
                    IconButton(
                        onClick = {
                            navController.navigate(Screen.Profile.route) {
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(DarkSurfaceVariant)
                                .border(1.dp, DarkBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "FT",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground,
                    titleContentColor = TextPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 8.dp
            ) {
                bottomNavItems.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.label,
                                tint = if (isSelected) EmeraldPrimary else TextSecondary
                            )
                        },
                        label = {
                            Text(
                                text = screen.label,
                                color = if (isSelected) EmeraldPrimary else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = EmeraldDark
                        )
                    )
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    exams = allExams,
                    totalDownloads = totalDownloads,
                    onNavigateToExplorer = { level ->
                        explorerInitialLevel = level
                        explorerInitialBoard = null
                        navController.navigate(Screen.Explorer.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToContribute = {
                        navController.navigate(Screen.Contribute.route) { launchSingleTop = true }
                    },
                    onNavigateToBoards = {
                        navController.navigate(Screen.Boards.route) { launchSingleTop = true }
                    },
                    onExamClick = { exam -> viewModel.openPaperPreview(exam) },
                    onBookmarkToggle = { exam -> viewModel.toggleBookmark(exam) },
                    onPracticeWithAI = { exam ->
                        viewModel.setupQuickQuiz(exam.subject, exam.level)
                        navController.navigate(Screen.QuizGen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Explorer.route) {
                ExplorerScreen(
                    exams = allExams,
                    initialLevelFilter = explorerInitialLevel,
                    initialBoardFilter = explorerInitialBoard,
                    onExamClick = { exam -> viewModel.openPaperPreview(exam) },
                    onBookmarkToggle = { exam -> viewModel.toggleBookmark(exam) },
                    onPracticeWithAI = { exam ->
                        viewModel.setupQuickQuiz(exam.subject, exam.level)
                        navController.navigate(Screen.QuizGen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.QuizGen.route) {
                QuizGenScreen(
                    initialSubject = quickQuizSubject,
                    initialLevel = quickQuizLevel,
                    weakTopics = weakTopicsList,
                    onSaveAttempt = { subj, lvl, type, avg, total, correct, topics ->
                        viewModel.saveQuizAttempt(subj, lvl, type, avg, total, correct, topics)
                    }
                )
            }

            composable(Screen.Routines.route) {
                RoutinesScreen(
                    routines = routines,
                    onAddRoutine = { subj, freq, count, mode, perQ, total ->
                        viewModel.addRoutine(subj, freq, count, mode, perQ, total)
                    },
                    onDeleteRoutine = { id -> viewModel.deleteRoutine(id) },
                    onStartRoutineQuiz = { routine ->
                        viewModel.setupQuickQuiz(routine.subject, "Baccalauréat")
                        navController.navigate(Screen.QuizGen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Progress.route) {
                val (weak, strong) = viewModel.getTopicAnalytics()
                ProgressScreen(
                    attempts = quizAttempts,
                    weakTopics = weak,
                    strongTopics = strong,
                    onPracticeTopic = { topic, subj ->
                        viewModel.setupQuickQuiz(subj, "Baccalauréat", listOf(topic))
                        navController.navigate(Screen.QuizGen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Boards.route) {
                BoardsScreen(
                    onSelectBoard = { board ->
                        explorerInitialBoard = board
                        explorerInitialLevel = null
                        navController.navigate(Screen.Explorer.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Contribute.route) {
                ContributeScreen(
                    onSubmitContribution = { lvl, subj, ppr, yr, brd, fmt, fn, sz ->
                        viewModel.submitContribution(lvl, subj, ppr, yr, brd, fmt, fn, sz)
                    },
                    onFinish = {
                        navController.navigate(Screen.Explorer.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    userProfile = userProfile,
                    bookmarkedExams = bookmarkedExams,
                    myContributionsCount = myContributionsCount,
                    myApprovedCount = myApprovedCount,
                    onExamClick = { exam -> viewModel.openPaperPreview(exam) },
                    onBookmarkToggle = { exam -> viewModel.toggleBookmark(exam) },
                    onPracticeWithAI = { exam ->
                        viewModel.setupQuickQuiz(exam.subject, exam.level)
                        navController.navigate(Screen.QuizGen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToContribute = {
                        navController.navigate(Screen.Contribute.route) { launchSingleTop = true }
                    }
                )
            }
        }

        // Selected Paper Preview Bottom Sheet Modal
        selectedPaperForPreview?.let { exam ->
            PaperPreviewSheet(
                exam = exam,
                onDismiss = { viewModel.closePaperPreview() },
                onGenerateQuiz = { paper ->
                    viewModel.setupQuickQuiz(paper.subject, paper.level)
                    navController.navigate(Screen.QuizGen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onDownloadComplete = { examId ->
                    viewModel.recordDownload(examId)
                }
            )
        }
    }
}
