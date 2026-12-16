package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.master.ChapterMaster
import com.example.data.model.UiState
import com.example.ui.components.CmaBrandLogoImage
import com.example.ui.theme.BrandBrightGold
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandPureWhite
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.viewmodel.CmaViewModel
import com.example.ui.viewmodel.GroupProgressCardItem
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

private val HomeBgDeep = Color(0xFF002421)
private val HomeCardTeal = Color(0xFF043430)
private val HomeCardDark = Color(0xFF022A27)
private val HomeSubCardTeal = Color(0xFF032D29)
private val HomeTealBorder = Color(0xFF1F5D55)
private val HomeProgressGreen = Color(0xFF47C779)

@Composable
fun HubScreen(
    viewModel: CmaViewModel,
    onOpenMcq: () -> Unit,
    onOpenMcqSubject: (groupKey: String, subject: String) -> Unit,
    onOpenSubjective: () -> Unit,
    onOpenFullExam: () -> Unit,
    onOpenStudyMaterial: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenMore: () -> Unit,
    onOpenAnswerKeys: () -> Unit,
    onOpenExamPlanner: () -> Unit,
    onOpenExamAttemptSelection: () -> Unit = onOpenExamPlanner,
    onOpenNotificationPreferences: () -> Unit = onOpenMore,
    modifier: Modifier = Modifier
) {
    val questionsState by viewModel.publishedQuestionsState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val wrongState by viewModel.wrongQuestionsState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferencesState.collectAsStateWithLifecycle()
    val syllabusProgress by viewModel.syllabusProgressState.collectAsStateWithLifecycle()
    val dashboardStats by viewModel.dashboardStatsState.collectAsStateWithLifecycle()
    val activeExam by viewModel.activeExamSelectionState.collectAsStateWithLifecycle()
    val notificationPrefs by viewModel.notificationPrefsState.collectAsStateWithLifecycle()
    val weakTopics by viewModel.weakTopicsState.collectAsStateWithLifecycle()

    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val wrongCount = (wrongState as? UiState.Success)?.data?.size ?: 0
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val practicedToday = remember(attempts) {
        val today = LocalDate.now().toString()
        attempts.any { it.examDateIso == today }
    }
    val activeExamTitle = activeExam.examTitle
    val activeExamDateIso = activeExam.examDateIso

    var showGroupSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var showNotesSheet by remember { mutableStateOf(false) }
    var showStudyTimerDialog by remember { mutableStateOf(false) }

    val (daysToExam, formattedExamDate) = remember(activeExamDateIso) {
        computeExamCountdown(activeExamDateIso)
    }

    val activeGroupMeta = remember(activeExam) {
        activeExam.examLevel to activeExam.selectedGroup
    }
    val countdownGroupSummary = remember(activeExam, dashboardStats) {
        if (dashboardStats.isFoundation) {
            "${dashboardStats.paperCount} Papers"
        } else {
            "${activeExam.selectedGroup} · ${dashboardStats.paperCount} Papers"
        }
    }

    val greetingPrefix = remember {
        val hour = LocalTime.now().hour
        when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    val studentFirstName = remember(viewModel.userDisplayName, viewModel.userEmail) {
        val raw = viewModel.userDisplayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: viewModel.userEmail?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "Student"
        raw.substringBefore(" ")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ENGLISH) else it.toString() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BrandEmeraldTeal, BrandDarkTeal, HomeBgDeep)
                )
            )
            .drawBehind {
                // Subtle golden ambient highlights echoing the reference mockup
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(BrandMetallicGold.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.14f),
                        radius = size.width * 0.36f
                    ),
                    radius = size.width * 0.36f,
                    center = Offset(size.width * 0.08f, size.height * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(BrandMetallicGold.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.94f, size.height * 0.12f),
                        radius = size.width * 0.34f
                    ),
                    radius = size.width * 0.34f,
                    center = Offset(size.width * 0.94f, size.height * 0.12f)
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Branded Header with official uploaded logo, title, tagline, Search & Notifications
            item {
                HomeBrandedHeader(
                    hasUnreadNotifications = prefs.hasUnreadNotifications,
                    onSearchClick = { showSearchSheet = true },
                    onNotificationsClick = {
                        viewModel.markNotificationsRead()
                        showNotificationsSheet = true
                    }
                )
            }

            // 2. Student Greeting & CMA Level/Group Selector
            item {
                StudentGreetingRow(
                    greeting = "$greetingPrefix, $studentFirstName",
                    courseTitle = activeGroupMeta.first,
                    groupSubtitle = activeGroupMeta.second,
                    onChangeGroup = { showGroupSheet = true }
                )
            }

            // 3. Next Exam Countdown Card
            item {
                NextExamCountdownCard(
                    examTitle = activeExamTitle,
                    groupSummary = countdownGroupSummary,
                    formattedDate = formattedExamDate,
                    daysRemaining = daysToExam,
                    onClick = onOpenExamAttemptSelection
                )
            }

            // 4. Four Student-Specific Statistics Cards (Selected Groups, Papers, Questions, Syllabus)
            item {
                val formattedQuestions = remember(dashboardStats.publishedQuestionCount) {
                    NumberFormat.getIntegerInstance(Locale.US).format(dashboardStats.publishedQuestionCount)
                }
                val groupsValue = if (dashboardStats.isFoundation) "—" else "${dashboardStats.selectedGroupsCount}"
                val groupsLabel = when {
                    dashboardStats.isFoundation -> "No Groups"
                    dashboardStats.selectedGroupsCount == 1 -> "Selected Group"
                    else -> "Selected Groups"
                }
                val papersLabel = if (dashboardStats.paperCount == 1) "Paper" else "Papers"
                val questionsLabel = if (dashboardStats.publishedQuestionCount == 1) "Question" else "Questions"
                val syllabusValue = if (dashboardStats.hasSyllabusTracking) {
                    "${dashboardStats.syllabusPercent ?: 0}%"
                } else {
                    "—"
                }
                val syllabusLabel = if (dashboardStats.hasSyllabusTracking) "Syllabus" else "Not Tracked"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardMetricTile(
                        icon = Icons.Outlined.AssignmentTurnedIn,
                        value = groupsValue,
                        label = groupsLabel,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMetricTile(
                        icon = Icons.Outlined.Description,
                        value = "${dashboardStats.paperCount}",
                        label = papersLabel,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMetricTile(
                        icon = Icons.Outlined.HelpOutline,
                        value = formattedQuestions,
                        label = questionsLabel,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMetricTile(
                        icon = Icons.Outlined.BarChart,
                        value = syllabusValue,
                        label = syllabusLabel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 5. Four Main Feature Cards (2x2 Grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeFeatureCard(
                            icon = Icons.Outlined.TrackChanges,
                            title = "MCQ Practice",
                            subtitle = "Chapter-wise Tests",
                            onClick = onOpenMcq,
                            testTag = "hub_open_mcq",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        HomeFeatureCard(
                            icon = Icons.Outlined.Description,
                            title = "Subjective\nQuestion Bank",
                            subtitle = "Questions with Suggested Answers",
                            onClick = onOpenSubjective,
                            testTag = "hub_open_subjective",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeFeatureCard(
                            icon = Icons.Default.Layers,
                            title = "MTP & Mock Tests",
                            subtitle = "ICMAI MTPs & Full Papers",
                            onClick = onOpenFullExam,
                            testTag = "hub_open_exam",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        HomeFeatureCard(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            title = "Study Material",
                            subtitle = "Notes, PDFs & Summaries",
                            onClick = onOpenStudyMaterial,
                            testTag = "hub_open_study",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            // 6. My Progress Section with Overall Gold Bar & Group-wise Completion
            item {
                MyProgressCard(
                    courseGroupSummary = "${activeExam.examLevel} · ${activeExam.selectedGroup}",
                    hasTrackedProgress = syllabusProgress.hasTrackedProgress,
                    overallPercent = syllabusProgress.overallPercent,
                    groupCards = syllabusProgress.groupCards,
                    onViewOverallSyllabus = onOpenStudyMaterial
                )
            }

            // 7. Quick Actions Row
            item {
                QuickActionsSection(
                    bookmarkCount = bookmarks.size,
                    onViewAll = onOpenMore,
                    onExamPlanner = onOpenExamPlanner,
                    onBookmarks = { showBookmarksSheet = true },
                    onMyNotes = { showNotesSheet = true },
                    onReports = onOpenReports,
                    onStudyTimer = { showStudyTimerDialog = true }
                )
            }
        }
    }

    if (showGroupSheet) {
        GroupSelectorSheet(
            currentCourse = activeExam.examLevel,
            currentGroupKeys = activeExam.selectedGroupKeys,
            onSaveSelection = { level, keys ->
                viewModel.saveCourseAndGroupSelection(level, keys)
            },
            onOpenFullExamSettings = {
                showGroupSheet = false
                onOpenExamAttemptSelection()
            },
            onDismiss = { showGroupSheet = false }
        )
    }

    if (showSearchSheet) {
        SearchCatalogueSheet(
            allQuestions = allQuestions,
            onSelectPaper = { paper ->
                val masterSubjects = ChapterMaster.subjectsForGroupKey(paper.groupKey)
                val matched = masterSubjects.firstOrNull {
                    it.equals(paper.subjectName, ignoreCase = true)
                } ?: masterSubjects.firstOrNull {
                    paper.subjectName.contains(it.take(12), ignoreCase = true) ||
                        it.contains(paper.subjectName.take(12), ignoreCase = true)
                } ?: masterSubjects.firstOrNull()
                if (matched != null) {
                    onOpenMcqSubject(paper.groupKey, matched)
                } else {
                    onOpenMcq()
                }
            },
            onDismiss = { showSearchSheet = false }
        )
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            wrongCount = wrongCount,
            bookmarkCount = bookmarks.size,
            daysToExam = daysToExam,
            onOpenWrongPractice = onOpenMcq,
            onOpenAnswerKeys = onOpenAnswerKeys,
            onDismiss = { showNotificationsSheet = false },
            notificationPrefs = notificationPrefs,
            weakTopics = weakTopics,
            practicedToday = practicedToday,
            onOpenNotificationPreferences = onOpenNotificationPreferences
        )
    }

    if (showBookmarksSheet) {
        BookmarksSheet(
            bookmarks = bookmarks,
            onPracticeSubject = onOpenMcqSubject,
            onRemoveBookmark = { viewModel.removeBookmarkByRecord(it) },
            onDismiss = { showBookmarksSheet = false }
        )
    }

    if (showNotesSheet) {
        MyNotesSheet(
            notes = prefs.notes,
            selectedGroupKey = prefs.selectedGroupKey,
            onSaveNote = { id, title, subject, body ->
                viewModel.addOrUpdateNote(id, title, subject, body)
            },
            onDeleteNote = { viewModel.deleteNote(it) },
            onDismiss = { showNotesSheet = false }
        )
    }

    if (showStudyTimerDialog) {
        StudyTimerDialog(onDismiss = { showStudyTimerDialog = false })
    }
}

@Composable
private fun HomeBrandedHeader(
    hasUnreadNotifications: Boolean,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_hero_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            CmaBrandLogoImage(
                modifier = Modifier
                    .width(62.dp)
                    .height(46.dp)
                    .testTag("dashboard_logo_image"),
                contentDescription = "CMA ZONE Official Logo"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "CMA ZONE",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.6.sp,
                    color = BrandBrightGold,
                    maxLines = 1
                )
                Text(
                    text = "Learn • Practice • Evaluate • Improve",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = BrandMetallicGold.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.testTag("home_search_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(HomeCardTeal)
                        .border(1.dp, BrandMetallicGold.copy(alpha = 0.48f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search papers and questions",
                        tint = BrandWarmOffWhite,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.testTag("home_notifications_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(HomeCardTeal)
                        .border(1.dp, BrandMetallicGold.copy(alpha = 0.48f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = BrandWarmOffWhite,
                        modifier = Modifier.size(19.dp)
                    )
                    if (hasUnreadNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-6).dp, y = 6.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentGreetingRow(
    greeting: String,
    courseTitle: String,
    groupSubtitle: String,
    onChangeGroup: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF154E48))
                    .border(1.8.dp, BrandWarmOffWhite.copy(alpha = 0.72f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Student Avatar",
                    tint = BrandWarmOffWhite,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "$greeting \uD83D\uDC4B",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BrandPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = courseTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandWarmOffWhite.copy(alpha = 0.85f)
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(BrandWarmOffWhite.copy(alpha = 0.6f))
                    )
                    Text(
                        text = groupSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandWarmOffWhite.copy(alpha = 0.85f)
                    )
                }
            }
        }

        IconButton(
            onClick = onChangeGroup,
            modifier = Modifier.testTag("group_selector_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(HomeCardTeal)
                    .border(1.dp, BrandMetallicGold.copy(alpha = 0.45f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Switch CMA Group",
                    tint = BrandWarmOffWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun NextExamCountdownCard(
    examTitle: String,
    groupSummary: String,
    formattedDate: String,
    daysRemaining: Long,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = HomeCardDark,
        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.68f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("next_exam_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(HomeCardTeal, HomeCardDark, Color(0xFF072B25))
                    )
                )
        ) {
            // Subtle right-side decorative stacked CMA books vector accent
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(96.dp)
                    .height(86.dp)
            ) {
                val w = size.width
                val h = size.height
                // Top angled spine
                drawRoundRect(
                    color = Color(0xFF0C4840),
                    topLeft = Offset(w * 0.22f, h * 0.16f),
                    size = Size(w * 0.78f, h * 0.19f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = BrandMetallicGold.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.22f, h * 0.16f),
                    size = Size(w * 0.78f, h * 0.19f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 1.5f)
                )
                // Middle spine
                drawRoundRect(
                    color = Color(0xFF083933),
                    topLeft = Offset(w * 0.14f, h * 0.39f),
                    size = Size(w * 0.86f, h * 0.22f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = BrandMetallicGold.copy(alpha = 0.65f),
                    topLeft = Offset(w * 0.14f, h * 0.39f),
                    size = Size(w * 0.86f, h * 0.22f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 1.5f)
                )
                // Bottom prominent spine
                drawRoundRect(
                    color = Color(0xFF042D28),
                    topLeft = Offset(w * 0.08f, h * 0.65f),
                    size = Size(w * 0.92f, h * 0.30f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = BrandMetallicGold.copy(alpha = 0.8f),
                    topLeft = Offset(w * 0.08f, h * 0.65f),
                    size = Size(w * 0.92f, h * 0.30f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 2f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = BrandMetallicGold,
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Next Exam",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandWarmOffWhite.copy(alpha = 0.88f)
                    )
                    Text(
                        text = examTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandBrightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = groupSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandWarmOffWhite.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = BrandWarmOffWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandPureWhite
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrandMetallicGold
                ) {
                    Text(
                        text = "D \u2013 $daysRemaining Days",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandDarkTeal,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.width(18.dp))
            }
        }
    }
}

@Composable
private fun DashboardMetricTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = HomeCardTeal,
        border = BorderStroke(1.dp, HomeTealBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandMetallicGold,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = BrandPureWhite,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = BrandWarmOffWhite.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeFeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = HomeCardTeal,
        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.5f)),
        modifier = modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandMetallicGold,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BrandPureWhite,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandWarmOffWhite.copy(alpha = 0.78f),
                    lineHeight = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(BrandMetallicGold)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open $title",
                    tint = BrandDarkTeal,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun MyProgressCard(
    courseGroupSummary: String,
    hasTrackedProgress: Boolean,
    overallPercent: Int,
    groupCards: List<GroupProgressCardItem>,
    onViewOverallSyllabus: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = HomeCardTeal,
        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.42f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("my_progress_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "My Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandPureWhite
                    )
                    Text(
                        text = courseGroupSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandMetallicGold.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onViewOverallSyllabus)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Overall Syllabus",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandWarmOffWhite.copy(alpha = 0.88f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "View syllabus",
                        tint = BrandWarmOffWhite.copy(alpha = 0.88f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (!hasTrackedProgress) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HomeSubCardTeal,
                    border = BorderStroke(1.dp, HomeTealBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Syllabus tracking is not configured yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandBrightGold
                        )
                        Text(
                            text = "Mark completed chapters in Study Material or complete a practice test to calculate progress for your selected papers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandWarmOffWhite.copy(alpha = 0.82f)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BrandMetallicGold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onViewOverallSyllabus)
                                .testTag("start_syllabus_tracking_button")
                        ) {
                            Text(
                                text = "Start Syllabus Tracking →",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = BrandDarkTeal,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            } else {
                // Golden Horizontal Progress Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(11.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF00211E))
                    ) {
                        val fraction = (overallPercent / 100f).coerceIn(0f, 1f)
                        if (fraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFFD59624), BrandMetallicGold, BrandBrightGold)
                                        )
                                    )
                            )
                        }
                    }
                    Text(
                        text = "$overallPercent%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandPureWhite
                    )
                }

                // Selected Group Progress Cards only
                if (groupCards.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        groupCards.forEachIndexed { idx, item ->
                            val barColor = if (idx == 0) HomeProgressGreen else BrandMetallicGold
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = HomeSubCardTeal,
                                border = BorderStroke(1.dp, HomeTealBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                contentDescription = null,
                                                tint = BrandMetallicGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrandWarmOffWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${item.percentage}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandPureWhite
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color(0xFF00201D))
                                    ) {
                                        val frac = (item.percentage / 100f).coerceIn(0f, 1f)
                                        if (frac > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(frac)
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(barColor)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionsSection(
    bookmarkCount: Int,
    onViewAll: () -> Unit,
    onExamPlanner: () -> Unit,
    onBookmarks: () -> Unit,
    onMyNotes: () -> Unit,
    onReports: () -> Unit,
    onStudyTimer: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BrandPureWhite
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onViewAll)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandWarmOffWhite.copy(alpha = 0.88f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "View all actions",
                    tint = BrandWarmOffWhite.copy(alpha = 0.88f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            QuickActionTile(
                icon = Icons.Outlined.CalendarMonth,
                label = "Exam\nPlanner",
                onClick = onExamPlanner,
                testTag = "quick_exam_planner",
                modifier = Modifier.weight(1f)
            )
            QuickActionTile(
                icon = Icons.Outlined.BookmarkBorder,
                label = "Bookmarks",
                badgeCount = bookmarkCount,
                onClick = onBookmarks,
                testTag = "quick_bookmarks",
                modifier = Modifier.weight(1f)
            )
            QuickActionTile(
                icon = Icons.Outlined.EditNote,
                label = "My\nNotes",
                onClick = onMyNotes,
                testTag = "quick_notes",
                modifier = Modifier.weight(1f)
            )
            QuickActionTile(
                icon = Icons.Outlined.BarChart,
                label = "Reports",
                onClick = onReports,
                testTag = "quick_reports",
                modifier = Modifier.weight(1f)
            )
            QuickActionTile(
                icon = Icons.Outlined.Timer,
                label = "Study\nTimer",
                onClick = onStudyTimer,
                testTag = "quick_timer",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BrandWarmOffWhite,
        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.45f)),
        modifier = modifier
            .heightIn(min = 78.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (badgeCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = BrandEmeraldTeal,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else "$badgeCount",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandBrightGold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label.replace("\n", " "),
                    tint = BrandDarkTeal,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandDarkTeal,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
