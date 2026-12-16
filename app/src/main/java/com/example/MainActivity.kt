package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.weight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.local.StudentPreferencesStore
import com.example.data.remote.CmaRepository
import com.example.ui.components.CmaTopBar
import com.example.ui.navigation.CmaRoute
import com.example.ui.remote.RemoteUiSections
import com.example.ui.remote.rememberRemoteUiConfig
import com.example.ui.screens.AnswerKeysScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExamAttemptSelectionScreen
import com.example.ui.screens.ExamHistoryScreen
import com.example.ui.screens.ExamPlannerScreen
import com.example.ui.screens.ExamRunScreen
import com.example.ui.screens.ExamSetupScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.McqGroupScreen
import com.example.ui.screens.McqRunScreen
import com.example.ui.screens.McqSetupScreen
import com.example.ui.screens.MoreTabScreen
import com.example.ui.screens.NotificationPreferencesScreen
import com.example.ui.screens.PracticeTabScreen
import com.example.ui.screens.ReportsTabScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudyTabScreen
import com.example.ui.screens.SubjectiveRunScreen
import com.example.ui.screens.SubjectiveSetupScreen
import com.example.ui.screens.WrongAnswersScreen
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.theme.CmaZoneTheme
import com.example.ui.viewmodel.CmaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(BrandEmeraldTeal.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color(0xFF001F1D).toArgb())
        )
        setContent {
            CmaZoneTheme {
                AppContent()
            }
        }
    }
}

private data class StudentBottomTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: CmaRoute,
    val testTag: String
)

@Composable
fun AppContent() {
    var showSplash by remember { mutableStateOf(true) }
    val auth = remember { Firebase.auth }
    val currentUser by remember(auth) { auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
        return
    }

    key(user.uid) {
        val viewModel: CmaViewModel = viewModel(
            key = user.uid,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    CmaViewModel(
                        repository = CmaRepository(app),
                        preferencesStore = StudentPreferencesStore(app, user.uid),
                        currentUserId = user.uid,
                        userEmail = user.email,
                        userDisplayName = user.displayName
                    )
                }
            }
        )

        LaunchedEffect(user.uid) {
            viewModel.syncProfile(user)
        }

        val context = LocalContext.current
        val remoteUi = rememberRemoteUiConfig(context)
        val scope = rememberCoroutineScope()
        val credentialManager = remember(context) { CredentialManager.create(context) }
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination
        val prefs by viewModel.preferencesState.collectAsStateWithLifecycle()
        val userProfileUi by viewModel.userProfileState.collectAsStateWithLifecycle()
        val needsOnboarding by viewModel.needsOnboardingState.collectAsStateWithLifecycle()

        LaunchedEffect(user.uid, userProfileUi) {
            viewModel.dispatchOptInRemindersIfNeeded(context)
        }

        if (needsOnboarding) {
            ExamAttemptSelectionScreen(
                viewModel = viewModel,
                onBack = {},
                isOnboarding = true
            )
        } else {

        val snackbarHostState = remember { SnackbarHostState() }
        val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

        LaunchedEffect(actionMessage) {
            val msg = actionMessage ?: return@LaunchedEffect
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }

        val bottomTabs = remember {
            listOf(
                StudentBottomTab(
                    label = remoteUi.tabs["home"] ?: "Home",
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    route = CmaRoute.Home,
                    testTag = "nav_home"
                ),
                StudentBottomTab(
                    label = remoteUi.tabs["practice"] ?: "Practice",
                    selectedIcon = Icons.Filled.TrackChanges,
                    unselectedIcon = Icons.Outlined.TrackChanges,
                    route = CmaRoute.Practice,
                    testTag = "nav_practice"
                ),
                StudentBottomTab(
                    label = remoteUi.tabs["study"] ?: "Study",
                    selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                    unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                    route = CmaRoute.Study,
                    testTag = "nav_study"
                ),
                StudentBottomTab(
                    label = remoteUi.tabs["reports"] ?: "Reports",
                    selectedIcon = Icons.Filled.BarChart,
                    unselectedIcon = Icons.Outlined.BarChart,
                    route = CmaRoute.Reports,
                    testTag = "nav_reports"
                ),
                StudentBottomTab(
                    label = remoteUi.tabs["more"] ?: "More",
                    selectedIcon = Icons.Filled.GridView,
                    unselectedIcon = Icons.Outlined.GridView,
                    route = CmaRoute.More,
                    testTag = "nav_more"
                )
            )
        }

        val isHomeScreen = currentDestination?.hasRoute<CmaRoute.Home>() ?: true
        val isExamPlannerScreen = currentDestination?.hasRoute<CmaRoute.ExamPlanner>() == true
        val isTopLevel = currentDestination?.let { dest ->
            dest.hasRoute<CmaRoute.Home>() ||
                dest.hasRoute<CmaRoute.Practice>() ||
                dest.hasRoute<CmaRoute.Study>() ||
                dest.hasRoute<CmaRoute.Reports>() ||
                dest.hasRoute<CmaRoute.More>()
        } ?: true

        val defaultTopBarSubtitle = when {
            currentDestination?.hasRoute<CmaRoute.Practice>() == true -> "Practice Hub"
            currentDestination?.hasRoute<CmaRoute.Study>() == true -> "Study Material & Syllabus"
            currentDestination?.hasRoute<CmaRoute.Reports>() == true -> "Performance Reports"
            currentDestination?.hasRoute<CmaRoute.More>() == true -> "Student Profile & Tools"
            else -> "Learn • Practice • Evaluate • Improve"
        }
        val remoteScreenKey = when {
            currentDestination?.hasRoute<CmaRoute.Practice>() == true -> "practice"
            currentDestination?.hasRoute<CmaRoute.Study>() == true -> "study"
            currentDestination?.hasRoute<CmaRoute.Reports>() == true -> "reports"
            currentDestination?.hasRoute<CmaRoute.More>() == true -> "more"
            else -> "home"
        }
        val topBarSubtitle = remoteUi.subtitles[remoteScreenKey] ?: defaultTopBarSubtitle

        fun navigateTopLevel(route: CmaRoute) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            contentWindowInsets = if (isHomeScreen || isExamPlannerScreen) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (isTopLevel && !isHomeScreen) {
                    CmaTopBar(
                        subtitle = topBarSubtitle,
                        userEmail = viewModel.userEmail,
                        onSignOut = {
                            signOutUser(
                                credentialManager = credentialManager,
                                scope = scope
                            )
                        }
                    )
                }
            },
            bottomBar = {
                if (isTopLevel) {
                    Column {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = BrandMetallicGold.copy(alpha = 0.42f)
                        )
                        NavigationBar(
                            containerColor = Color(0xFF00211E),
                            contentColor = BrandWarmOffWhite,
                            tonalElevation = 0.dp
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    CmaRoute.Home -> currentDestination?.hasRoute<CmaRoute.Home>() == true
                                    CmaRoute.Practice -> currentDestination?.hasRoute<CmaRoute.Practice>() == true
                                    CmaRoute.Study -> currentDestination?.hasRoute<CmaRoute.Study>() == true
                                    CmaRoute.Reports -> currentDestination?.hasRoute<CmaRoute.Reports>() == true
                                    CmaRoute.More -> currentDestination?.hasRoute<CmaRoute.More>() == true
                                    else -> false
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandMetallicGold,
                                        selectedTextColor = BrandMetallicGold,
                                        indicatorColor = BrandEmeraldTeal.copy(alpha = 0.65f),
                                        unselectedIconColor = BrandWarmOffWhite.copy(alpha = 0.78f),
                                        unselectedTextColor = BrandWarmOffWhite.copy(alpha = 0.78f)
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    RemoteUiSections(screen = remoteScreenKey, config = remoteUi)
                    NavHost(
                        navController = navController,
                        startDestination = CmaRoute.Home,
                        modifier = Modifier.weight(1f)
                    ) {
                    composable<CmaRoute.Home> {
                        HubScreen(
                            viewModel = viewModel,
                            onOpenMcq = { navController.navigate(CmaRoute.McqGroup) },
                            onOpenMcqSubject = { groupKey, subject ->
                                viewModel.selectMcqSubject(groupKey, subject)
                                navController.navigate(CmaRoute.McqSetup(groupKey, subject))
                            },
                            onOpenSubjective = { navController.navigate(CmaRoute.SubjectiveSetup) },
                            onOpenFullExam = { navController.navigate(CmaRoute.ExamSetup) },
                            onOpenStudyMaterial = { navigateTopLevel(CmaRoute.Study) },
                            onOpenReports = { navigateTopLevel(CmaRoute.Reports) },
                            onOpenMore = { navigateTopLevel(CmaRoute.More) },
                            onOpenAnswerKeys = { navController.navigate(CmaRoute.AnswerKeys()) },
                            onOpenExamPlanner = { navController.navigate(CmaRoute.ExamPlanner) },
                            onOpenExamAttemptSelection = { navController.navigate(CmaRoute.ExamAttemptSelection) },
                            onOpenNotificationPreferences = { navController.navigate(CmaRoute.NotificationPreferences) }
                        )
                    }

                    composable<CmaRoute.Practice> {
                        PracticeTabScreen(
                            viewModel = viewModel,
                            onOpenMcqGroup = { navController.navigate(CmaRoute.McqGroup) },
                            onOpenMcqSubject = { groupKey, subject ->
                                viewModel.selectMcqSubject(groupKey, subject)
                                navController.navigate(CmaRoute.McqSetup(groupKey, subject))
                            },
                            onOpenSubjective = { navController.navigate(CmaRoute.SubjectiveSetup) },
                            onOpenFullExam = { navController.navigate(CmaRoute.ExamSetup) }
                        )
                    }

                    composable<CmaRoute.Study> {
                        StudyTabScreen(
                            viewModel = viewModel,
                            onOpenMcqSubject = { groupKey, subject ->
                                viewModel.selectMcqSubject(groupKey, subject)
                                navController.navigate(CmaRoute.McqSetup(groupKey, subject))
                            },
                            onOpenAnswerKeys = { navController.navigate(CmaRoute.AnswerKeys()) }
                        )
                    }

                    composable<CmaRoute.Reports> {
                        ReportsTabScreen(
                            viewModel = viewModel,
                            onOpenMcqSubject = { groupKey, subject ->
                                viewModel.selectMcqSubject(groupKey, subject)
                                navController.navigate(CmaRoute.McqSetup(groupKey, subject))
                            },
                            onOpenExamHistory = { navController.navigate(CmaRoute.ExamHistory) },
                            onOpenWrongAnswers = { navController.navigate(CmaRoute.WrongAnswers) },
                            onOpenAnswerKey = { attemptName -> navController.navigate(CmaRoute.AnswerKeys(attemptName)) }
                        )
                    }

                    composable<CmaRoute.More> {
                        MoreTabScreen(
                            viewModel = viewModel,
                            onOpenMcqSubject = { groupKey, subject ->
                                viewModel.selectMcqSubject(groupKey, subject)
                                navController.navigate(CmaRoute.McqSetup(groupKey, subject))
                            },
                            onOpenExamAttemptSelection = { navController.navigate(CmaRoute.ExamAttemptSelection) },
                            onOpenExamHistory = { navController.navigate(CmaRoute.ExamHistory) },
                            onOpenWrongAnswers = { navController.navigate(CmaRoute.WrongAnswers) },
                            onOpenNotificationPreferences = { navController.navigate(CmaRoute.NotificationPreferences) },
                            onOpenHelpSupport = { navController.navigate(CmaRoute.HelpSupport) },
                            onOpenSettings = { navController.navigate(CmaRoute.Settings) },
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }

                    composable<CmaRoute.McqGroup> {
                        Scaffold(
                            topBar = {
                                CmaTopBar(
                                    subtitle = "MCQ Bank & PYQ",
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        ) { subPadding ->
                            McqGroupScreen(
                                initialGroupKey = prefs.selectedGroupKey,
                                onSelectSubject = { groupKey, subject ->
                                    viewModel.selectMcqSubject(groupKey, subject)
                                    navController.navigate(CmaRoute.McqSetup(groupKey, subject))
                                },
                                modifier = Modifier.padding(subPadding)
                            )
                        }
                    }

                    composable<CmaRoute.McqSetup> { entry ->
                        val args = entry.toRoute<CmaRoute.McqSetup>()
                        McqSetupScreen(
                            groupKey = args.groupKey,
                            subject = args.subject,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onStartRound = {
                                navController.navigate(CmaRoute.McqRun)
                            }
                        )
                    }

                    composable<CmaRoute.McqRun> {
                        McqRunScreen(
                            viewModel = viewModel,
                            onExit = { navController.popBackStack() },
                            onOpenAnswerKey = { attemptName ->
                                navController.navigate(CmaRoute.AnswerKeys(attemptName))
                            }
                        )
                    }

                    composable<CmaRoute.SubjectiveSetup> {
                        Scaffold(
                            topBar = {
                                CmaTopBar(
                                    subtitle = "Subjective Question Bank",
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        ) { subPadding ->
                            SubjectiveSetupScreen(
                                viewModel = viewModel,
                                onStartPaper = {
                                    navController.navigate(CmaRoute.SubjectiveRun)
                                },
                                modifier = Modifier.padding(subPadding)
                            )
                        }
                    }

                    composable<CmaRoute.SubjectiveRun> {
                        SubjectiveRunScreen(
                            viewModel = viewModel,
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable<CmaRoute.ExamSetup> {
                        Scaffold(
                            topBar = {
                                CmaTopBar(
                                    subtitle = "MTP & Full-Length Mock Tests",
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        ) { subPadding ->
                            ExamSetupScreen(
                                viewModel = viewModel,
                                onStartExam = {
                                    navController.navigate(CmaRoute.ExamRun)
                                },
                                modifier = Modifier.padding(subPadding)
                            )
                        }
                    }

                    composable<CmaRoute.ExamRun> {
                        ExamRunScreen(
                            viewModel = viewModel,
                            onExit = { navController.popBackStack() }
                        )
                    }

                    composable<CmaRoute.AnswerKeys> { entry ->
                        val args = entry.toRoute<CmaRoute.AnswerKeys>()
                        AnswerKeysScreen(
                            documents = viewModel.answerKeys,
                            initialAttempt = args.initialAttempt,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<CmaRoute.ExamPlanner> {
                        ExamPlannerScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenMcq = { navController.navigate(CmaRoute.McqGroup) },
                            onOpenAnswerKeys = { navController.navigate(CmaRoute.AnswerKeys()) }
                        )
                    }

                    composable<CmaRoute.ExamAttemptSelection> {
                        ExamAttemptSelectionScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<CmaRoute.ExamHistory> {
                        ExamHistoryScreen(
                            viewModel = viewModel,
                            onOpenAnswerKey = { attemptName ->
                                navController.navigate(CmaRoute.AnswerKeys(attemptName))
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<CmaRoute.NotificationPreferences> {
                        NotificationPreferencesScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<CmaRoute.WrongAnswers> {
                        WrongAnswersScreen(
                            viewModel = viewModel,
                            onOpenMcqSubject = { groupKey, subject ->
                                viewModel.selectMcqSubject(groupKey, subject)
                                navController.navigate(CmaRoute.McqSetup(groupKey, subject))
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<CmaRoute.HelpSupport> {
                        HelpSupportScreen(
                            onOpenExamHistory = { navController.navigate(CmaRoute.ExamHistory) },
                            onOpenAnswerKeys = { navController.navigate(CmaRoute.AnswerKeys()) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<CmaRoute.Settings> {
                        SettingsScreen(
                            viewModel = viewModel,
                            onOpenExamPlanner = { navController.navigate(CmaRoute.ExamPlanner) },
                            onOpenNotificationPreferences = { navController.navigate(CmaRoute.NotificationPreferences) },
                            onBack = { navController.popBackStack() },
                            onOpenExamAttemptSelection = { navController.navigate(CmaRoute.ExamAttemptSelection) }
                        )
                    }
                    }
                }
            }
        }
        }
    }
}
