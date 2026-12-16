package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.StudentPreferencesStore
import com.example.data.master.ChapterMaster
import com.example.data.model.PracticeAttempt
import com.example.data.model.UiState
import com.example.ui.components.CmaGoldButton
import com.example.ui.components.CmaScreenBanner
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.SectionCard
import com.example.ui.theme.BrandBrightGold
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandPureWhite
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandRedSoft
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.BrandTextPrimary
import com.example.ui.theme.BrandTextSecondary
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.CmaViewModel

@Composable
fun PracticeTabScreen(
    viewModel: CmaViewModel,
    onOpenMcqGroup: () -> Unit,
    onOpenMcqSubject: (groupKey: String, subject: String) -> Unit,
    onOpenSubjective: () -> Unit,
    onOpenFullExam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeExam by viewModel.activeExamSelectionState.collectAsStateWithLifecycle()
    val questionsState by viewModel.publishedQuestionsState.collectAsStateWithLifecycle()
    val wrongState by viewModel.wrongQuestionsState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()

    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
    val wrongCount = (wrongState as? UiState.Success)?.data?.size ?: 0
    val bookmarkCount = (bookmarksState as? UiState.Success)?.data?.size ?: 0
    val activePaperSubjects = remember(activeExam.selectedGroupKeys) {
        activeExam.selectedGroupKeys.flatMap { gKey ->
            ChapterMaster.subjectsForGroupKey(gKey).map { subj -> gKey to subj }
        }.distinctBy { it.second }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CmaScreenBanner(
                    eyebrow = "PRACTICE HUB",
                    title = "MCQ, Subjective & Mock Tests",
                    subtitle = "Showing papers for ${activeExam.examLevel} (${activeExam.selectedGroup}).",
                    badgeText = "${activeExam.examLevel.replace("CMA ", "")} · ${activeExam.selectedGroup}"
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChapterMaster.groups.forEach { group ->
                        val isGroupActive = group.key in activeExam.selectedGroupKeys
                        FilterChip(
                            selected = isGroupActive,
                            onClick = { viewModel.selectActiveGroup(group.key) },
                            label = {
                                Text(
                                    text = group.masterName.replace("Intermediate ", "Inter "),
                                    fontWeight = if (isGroupActive) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandMetallicGold,
                                selectedLabelColor = BrandDarkTeal
                            )
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PracticeModeActionCard(
                        icon = Icons.Default.Quiz,
                        title = "MCQ Practice",
                        subtitle = "Chapter-wise & PYQ timed MCQ rounds ($wrongCount wrong, $bookmarkCount saved)",
                        cta = "Browse All MCQ Groups",
                        onClick = onOpenMcqGroup,
                        testTag = "practice_open_mcq"
                    )
                    PracticeModeActionCard(
                        icon = Icons.Default.Description,
                        title = "Subjective Question Bank",
                        subtitle = "Descriptive PYQ & MTP questions with model answers",
                        cta = "Open Subjective Setup",
                        onClick = onOpenSubjective,
                        testTag = "practice_open_subjective"
                    )
                    PracticeModeActionCard(
                        icon = Icons.Default.Assignment,
                        title = "MTP & Full-Length Mock Exam",
                        subtitle = "Combined 15-MCQ + Subjective exam simulation",
                        cta = "Open Exam Simulator",
                        onClick = onOpenFullExam,
                        testTag = "practice_open_exam"
                    )
                }
            }

            item {
                SectionCard {
                    EyebrowLabel("ACTIVE COURSE & GROUP PAPERS")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${activeExam.examLevel} · ${activeExam.selectedGroup}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activePaperSubjects.forEach { (groupKey, subject) ->
                            val officialTarget = ChapterMaster.officialSubjectName(subject)
                            val count = allQuestions.count {
                                ChapterMaster.officialSubjectName(it.subject)
                                    .equals(officialTarget, ignoreCase = true)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrandWarmOffWhite,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenMcqSubject(groupKey, subject) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ChapterMaster.formatPaperLabel(subject),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandTextPrimary
                                        )
                                        Text(
                                            text = if (count > 0) "$count verified question(s) available" else "0 published questions · Syllabus & setup",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BrandTextSecondary
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = BrandMetallicGold
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Practice $subject",
                                            tint = BrandDarkTeal,
                                            modifier = Modifier
                                                .padding(7.dp)
                                                .size(16.dp)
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

@Composable
fun StudyTabScreen(
    viewModel: CmaViewModel,
    onOpenMcqSubject: (groupKey: String, subject: String) -> Unit,
    onOpenAnswerKeys: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.preferencesState.collectAsStateWithLifecycle()
    val activeExam by viewModel.activeExamSelectionState.collectAsStateWithLifecycle()
    val progress by viewModel.syllabusProgressState.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableStateOf("selected") }
    var showNotesSheet by remember { mutableStateOf(false) }

    val papers = remember(selectedFilter, activeExam.selectedGroupKeys) {
        when (selectedFilter) {
            "selected" -> {
                val keys = activeExam.selectedGroupKeys.toSet()
                ChapterMaster.cataloguePapers.filter { it.groupKey in keys }
            }
            "all" -> ChapterMaster.cataloguePapers
            else -> ChapterMaster.cataloguePapers.filter { it.groupKey == selectedFilter }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CmaScreenBanner(
                    eyebrow = "STUDY MATERIAL & SYLLABUS",
                    title = "Course Catalogue & Notes",
                    subtitle = "Explore ICMAI papers for ${activeExam.examLevel} (${activeExam.selectedGroup}), tick completed chapters, and manage notes.",
                    badgeText = if (progress.hasTrackedProgress) "${progress.overallPercent}% DONE" else "NOT TRACKED"
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BrandEmeraldTeal,
                        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenAnswerKeys)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Default.Key, contentDescription = null, tint = BrandMetallicGold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Answer Keys",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrandPureWhite
                            )
                            Text(
                                text = "Paper 16 ICMAI keys",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandWarmOffWhite.copy(alpha = 0.78f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BrandEmeraldTeal,
                        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showNotesSheet = true }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Default.EditNote, contentDescription = null, tint = BrandMetallicGold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "My Notes (${prefs.notes.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrandPureWhite
                            )
                            Text(
                                text = "Summaries & formulae",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandWarmOffWhite.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf(
                        "selected" to "My Papers (${activeExam.selectedGroup})",
                        "all" to "All Levels"
                    ) + ChapterMaster.groups.map {
                        it.key to it.masterName.replace("Intermediate ", "Inter ")
                    }
                    filters.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedFilter == key,
                            onClick = { selectedFilter = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandMetallicGold,
                                selectedLabelColor = BrandDarkTeal
                            )
                        )
                    }
                }
            }

            items(papers, key = { "${it.groupKey}_${it.paperNumber}" }) { paper ->
                val matchedSubject = remember(paper) {
                    val masterSubjects = ChapterMaster.subjectsForGroupKey(paper.groupKey)
                    masterSubjects.firstOrNull { it.equals(paper.subjectName, ignoreCase = true) }
                        ?: masterSubjects.firstOrNull {
                            paper.subjectName.contains(it.take(12), ignoreCase = true) ||
                                it.contains(paper.subjectName.take(12), ignoreCase = true)
                        }
                        ?: masterSubjects.firstOrNull()
                        ?: paper.subjectName
                }
                val chapters = remember(matchedSubject) {
                    ChapterMaster.chaptersForSubject(matchedSubject)
                }
                val subjectPct = progress.subjectPercentages[matchedSubject] ?: 0
                var expanded by remember { mutableStateOf(false) }

                SectionCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(10.dp), color = BrandEmeraldTeal) {
                            Text(
                                text = paper.paperNumber.replace("Paper ", "P"),
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = BrandBrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (subjectPct > 0) {
                                    "${paper.levelLabel.uppercase()} · $subjectPct% COVERED"
                                } else {
                                    "${paper.levelLabel.uppercase()} · NOT TRACKED"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandEmeraldTeal
                            )
                            Text(
                                text = "${paper.paperNumber} – ${paper.subjectName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${chapters.size} chapters · Tap to ${if (expanded) "collapse" else "view & track chapters"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandTextSecondary
                            )
                        }
                    }

                    if (expanded && chapters.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap any chapter to mark syllabus completion:",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        chapters.forEachIndexed { i, ch ->
                            val token = StudentPreferencesStore.chapterToken(matchedSubject, ch)
                            val isTracked = token in prefs.trackedChapters
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.toggleTrackedChapter(matchedSubject, ch) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isTracked,
                                    onCheckedChange = { viewModel.toggleTrackedChapter(matchedSubject, ch) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = BrandEmeraldTeal,
                                        checkmarkColor = BrandBrightGold
                                    )
                                )
                                Text(
                                    text = "${i + 1}. $ch",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        CmaGoldButton(
                            text = "Practice This Paper",
                            onClick = { onOpenMcqSubject(paper.groupKey, matchedSubject) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (showNotesSheet) {
        MyNotesSheet(
            notes = prefs.notes,
            selectedGroupKey = activeExam.selectedGroupKey,
            onSaveNote = { id, title, subject, body ->
                viewModel.addOrUpdateNote(id, title, subject, body)
            },
            onDeleteNote = { viewModel.deleteNote(it) },
            onDismiss = { showNotesSheet = false }
        )
    }
}

@Composable
fun ReportsTabScreen(
    viewModel: CmaViewModel,
    onOpenMcqSubject: (groupKey: String, subject: String) -> Unit,
    onOpenExamHistory: () -> Unit = {},
    onOpenWrongAnswers: () -> Unit = {},
    onOpenAnswerKey: (String?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeExam by viewModel.activeExamSelectionState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val icmaiRecordsState by viewModel.icmaiRecordsState.collectAsStateWithLifecycle()
    val wrongState by viewModel.wrongQuestionsState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val progress by viewModel.syllabusProgressState.collectAsStateWithLifecycle()

    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val icmaiRecords = (icmaiRecordsState as? UiState.Success)?.data.orEmpty()
    val wrongQuestions = (wrongState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()

    val mcqAttempts = remember(attempts) { attempts.filter { it.mode == "mcq" || it.mode == "full_exam" } }
    val avgAccuracy = remember(mcqAttempts) {
        if (mcqAttempts.isEmpty()) 0 else mcqAttempts.map { it.percentage.toInt() }.average().toInt()
    }

    var showBookmarksSheet by remember { mutableStateOf(false) }
    var selectedAttempt by remember { mutableStateOf<PracticeAttempt?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CmaScreenBanner(
                    eyebrow = "PERFORMANCE & REPORTS",
                    title = "Student Analytics",
                    subtitle = "Live accuracy, syllabus completion for ${activeExam.examLevel} (${activeExam.selectedGroup}), and exam history.",
                    badgeText = "${attempts.size} ROUNDS"
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportMetricBox(
                        value = "$avgAccuracy%",
                        label = "Avg Accuracy",
                        modifier = Modifier.weight(1f)
                    )
                    ReportMetricBox(
                        value = if (progress.hasTrackedProgress) "${progress.overallPercent}%" else "—",
                        label = if (progress.hasTrackedProgress) "Syllabus" else "Not Tracked",
                        modifier = Modifier.weight(1f)
                    )
                    ReportMetricBox(
                        value = "${wrongQuestions.size}",
                        label = "To Review",
                        modifier = Modifier.weight(1f)
                    )
                    ReportMetricBox(
                        value = "${bookmarks.size}",
                        label = "Bookmarks",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                SectionCard {
                    EyebrowLabel("SYLLABUS COMPLETION (${activeExam.selectedGroup.uppercase()})")
                    Spacer(modifier = Modifier.height(10.dp))
                    if (!progress.hasTrackedProgress) {
                        Text(
                            text = "Syllabus tracking is not configured yet for ${activeExam.examLevel} (${activeExam.selectedGroup}). Tick chapters in the Study tab or complete practice tests to track completion.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandTextSecondary
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            progress.groupCards.forEach { card ->
                                val title = ChapterMaster.groups.firstOrNull { it.key == card.key }?.masterName
                                    ?: card.label
                                val pct = card.percentage
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "$title (${card.completedChapters}/${card.totalChapters} ch.)",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (card.completedChapters > 0) "$pct%" else "Not tracked",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = BrandEmeraldTeal
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(BrandWarmOffWhite)
                                    ) {
                                        if (pct > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(pct / 100f)
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(BrandEmeraldTeal, BrandMetallicGold)
                                                        )
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (wrongQuestions.isNotEmpty() || bookmarks.isNotEmpty()) {
                item {
                    SectionCard {
                        EyebrowLabel("REVISION QUEUE")
                        Spacer(modifier = Modifier.height(8.dp))
                        if (wrongQuestions.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandRedSoft,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onOpenWrongAnswers()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = BrandRed)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${wrongQuestions.size} Wrong Question(s) Recorded",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = BrandRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Tap to launch ${wrongQuestions.first().subject} MCQ Setup",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BrandTextSecondary
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (bookmarks.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { showBookmarksSheet = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Review ${bookmarks.size} Saved Bookmark(s)")
                            }
                        }
                    }
                }
            }

            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, contentDescription = null, tint = BrandEmeraldTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Exam History",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Surface(shape = RoundedCornerShape(999.dp), color = BrandTealSoft) {
                            Text(
                                text = "${icmaiRecords.size} ICMAI · ${attempts.size} Practice",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandEmeraldTeal,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    CmaGoldButton(
                        text = "OPEN FULL EXAM HISTORY & ICMAI RESULTS →",
                        onClick = onOpenExamHistory,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (attempts.isEmpty()) {
                        Text(
                            text = "Complete an MCQ round, Subjective paper, or Mock Test to see your live scores and chapter analytics here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandTextSecondary
                        )
                    } else {
                        attempts.take(8).forEachIndexed { idx, attempt ->
                            if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            AttemptReportRow(
                                attempt = attempt,
                                onClick = { selectedAttempt = attempt }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedAttempt?.let { att ->
        AttemptDetailDialog(
            attempt = att,
            onOpenAnswerKey = onOpenAnswerKey,
            onDismiss = { selectedAttempt = null }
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
}

@Composable
fun MoreTabScreen(
    viewModel: CmaViewModel,
    onOpenMcqSubject: (groupKey: String, subject: String) -> Unit,
    onOpenExamAttemptSelection: () -> Unit,
    onOpenExamHistory: () -> Unit,
    onOpenWrongAnswers: () -> Unit,
    onOpenNotificationPreferences: () -> Unit,
    onOpenHelpSupport: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.preferencesState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val wrongState by viewModel.wrongQuestionsState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val icmaiState by viewModel.icmaiRecordsState.collectAsStateWithLifecycle()
    val activeExam by viewModel.activeExamSelectionState.collectAsStateWithLifecycle()

    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val wrongCount = (wrongState as? UiState.Success)?.data?.size ?: 0
    val historyCount = ((attemptsState as? UiState.Success)?.data?.size ?: 0) +
        ((icmaiState as? UiState.Success)?.data?.size ?: 0)

    var showProfileSheet by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var showNotesSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard {
                    EyebrowLabel("STUDENT MENU")
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MoreActionRow(
                            icon = Icons.Default.Person,
                            title = "My Profile",
                            subtitle = viewModel.userDisplayName?.takeIf { it.isNotBlank() }
                                ?: viewModel.userEmail?.takeIf { it.isNotBlank() }
                                ?: "CMA Student Account",
                            onClick = { showProfileSheet = true }
                        )
                        MoreActionRow(
                            icon = Icons.Default.CalendarMonth,
                            title = "Exam Attempt Selection",
                            subtitle = "${activeExam.examTitle} · ${activeExam.selectedGroup}",
                            onClick = onOpenExamAttemptSelection
                        )
                        MoreActionRow(
                            icon = Icons.Default.History,
                            title = "Exam History",
                            subtitle = "$historyCount saved practice & ICMAI record(s)",
                            onClick = onOpenExamHistory
                        )
                        MoreActionRow(
                            icon = Icons.Default.Bookmark,
                            title = "Bookmarks",
                            subtitle = "${bookmarks.size} bookmarked question(s)",
                            onClick = { showBookmarksSheet = true }
                        )
                        MoreActionRow(
                            icon = Icons.Default.WarningAmber,
                            title = "Wrong Answers",
                            subtitle = "$wrongCount question(s) in revision queue",
                            onClick = onOpenWrongAnswers
                        )
                        MoreActionRow(
                            icon = Icons.Default.EditNote,
                            title = "My Notes",
                            subtitle = "${prefs.notes.size} saved note(s)",
                            onClick = { showNotesSheet = true }
                        )
                        MoreActionRow(
                            icon = Icons.Default.Notifications,
                            title = "Notification Preferences",
                            subtitle = "Manage opt-in study & revision alerts",
                            onClick = onOpenNotificationPreferences
                        )
                        MoreActionRow(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = "Help & Support",
                            subtitle = "Guide, question bank scope & contact",
                            onClick = onOpenHelpSupport
                        )
                        MoreActionRow(
                            icon = Icons.Default.Settings,
                            title = "Settings",
                            subtitle = "Practice defaults & exam planner",
                            onClick = onOpenSettings
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandRedSoft,
                        contentColor = BrandRed
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("more_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Logout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showProfileSheet) {
        MyProfileSheet(
            displayName = viewModel.userDisplayName,
            email = viewModel.userEmail,
            activeExam = activeExam,
            onChangeExamAttempt = onOpenExamAttemptSelection,
            onDismiss = { showProfileSheet = false }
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
}

@Composable
private fun PracticeModeActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    cta: String,
    onClick: () -> Unit,
    testTag: String
) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(12.dp), color = BrandEmeraldTeal) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandMetallicGold,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = BrandTextSecondary)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        CmaGoldButton(
            text = cta,
            onClick = onClick,
            trailingIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun ReportMetricBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BrandEmeraldTeal,
        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = BrandBrightGold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = BrandWarmOffWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AttemptReportRow(
    attempt: PracticeAttempt,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ChapterMaster.formatPaperLabel(attempt.subject),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${attempt.testType ?: attempt.mode.uppercase()} · ${attempt.chapter}" +
                    (attempt.attemptName?.let { " · $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = BrandTextSecondary
            )
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (attempt.mode == "mcq" || attempt.mode == "full_exam") BrandGreenSoft else BrandTealSoft
        ) {
            Text(
                text = if (attempt.mode == "mcq" || attempt.mode == "full_exam") "${attempt.percentage}% (${attempt.correctCount}/${attempt.totalQuestions})"
                else "${attempt.totalQuestions} Qs",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMonoFontFamily,
                color = if (attempt.mode == "mcq" || attempt.mode == "full_exam") BrandGreen else BrandEmeraldTeal,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun MoreActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BrandWarmOffWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = BrandEmeraldTeal) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandMetallicGold,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = BrandTextSecondary)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $title",
                tint = BrandEmeraldTeal,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
