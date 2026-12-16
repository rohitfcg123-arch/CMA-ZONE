package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.master.ChapterMaster
import com.example.data.model.McqSetupConfig
import com.example.data.model.TimerMode
import com.example.data.model.UiState
import com.example.ui.components.CmaDropdownField
import com.example.ui.components.CmaGoldButton
import com.example.ui.components.CmaScreenBanner
import com.example.ui.components.CmaTopBar
import com.example.ui.components.CountdownTimerBadge
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.FormattedQuestionText
import com.example.ui.components.QuestionNavigatorGrid
import com.example.ui.components.SectionCard
import com.example.ui.theme.BrandBrightGold
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandMidTeal
import com.example.ui.theme.BrandPureWhite
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.CmaViewModel
import kotlinx.coroutines.delay

@Composable
fun McqGroupScreen(
    onSelectSubject: (groupKey: String, subject: String) -> Unit,
    initialGroupKey: String = "final3",
    modifier: Modifier = Modifier
) {
    var selectedGroupKey by remember(initialGroupKey) { mutableStateOf(initialGroupKey) }
    val subjects = remember(selectedGroupKey) {
        ChapterMaster.subjectsForGroupKey(selectedGroupKey)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CmaScreenBanner(
                    eyebrow = "MCQ PRACTICE CENTRE",
                    title = "Choose Your CMA Group & Subject",
                    subtitle = "Select a CMA level first, then pick any paper to customize chapters, attempts, and timer settings.",
                    badgeText = "${subjects.size} SUBJECTS"
                )
            }

            item {
                SectionCard {
                    EyebrowLabel("SELECT LEVEL")
                    Spacer(modifier = Modifier.height(8.dp))
                    CmaDropdownField(
                        label = "CMA Group",
                        selectedValue = selectedGroupKey,
                        options = ChapterMaster.groups.map { it.key to it.label },
                        onSelected = { selectedGroupKey = it },
                        testTag = "mcq_group_dropdown"
                    )
                }
            }

            itemsIndexed(subjects) { idx, subject ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectSubject(selectedGroupKey, subject) }
                        .testTag("mcq_subject_card_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandEmeraldTeal
                        ) {
                            Text(
                                text = (idx + 1).toString().padStart(2, '0'),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = BrandBrightGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ChapterMaster.formatPaperLabel(subject),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Configure source, chapter, timer & start",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrandGoldSoft
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open $subject setup",
                                tint = BrandEmeraldTeal,
                                modifier = Modifier.padding(8.dp).size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun McqSetupScreen(
    groupKey: String,
    subject: String,
    viewModel: CmaViewModel,
    onBack: () -> Unit,
    onStartRound: () -> Unit
) {
    val questionsState by viewModel.publishedQuestionsState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val wrongState by viewModel.wrongQuestionsState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferencesState.collectAsStateWithLifecycle()

    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val wrongList = (wrongState as? UiState.Success)?.data.orEmpty()

    val masterGroup = remember(groupKey) { ChapterMaster.masterNameForGroupKey(groupKey) }
    val paperLabel = remember(subject) { ChapterMaster.formatPaperLabel(subject) }
    val chapters = remember(subject) { ChapterMaster.chaptersForSubject(subject) }
    val availableAttempts = remember(allQuestions, subject) {
        ChapterMaster.verifiedPyqSessions(allQuestions, subject, "mcq")
    }

    var source by remember { mutableStateOf(if (availableAttempts.isNotEmpty()) "pyq" else "bank") }
    var chapter by remember { mutableStateOf("all") }
    var attempt by remember { mutableStateOf("all") }
    var timerOption by remember { mutableStateOf("none") }
    var questionCount by remember(prefs.defaultMcqCount) { mutableIntStateOf(prefs.defaultMcqCount) }
    var order by remember(prefs.defaultQuestionOrder) { mutableStateOf(prefs.defaultQuestionOrder) }
    var specialFilter by remember { mutableStateOf<String?>(null) }

    val matchingCount = remember(allQuestions, source, chapter, attempt, specialFilter, bookmarks, wrongList) {
        val targetSurface = if (source == "pyq") "mcq-pyq" else "mcq-bank"
        var list = allQuestions.filter { q ->
            q.questionType == "mcq" &&
                q.subject == subject &&
                q.surfaces.contains(targetSurface) &&
                (chapter == "all" || q.chapter == chapter) &&
                (source != "pyq" || attempt == "all" || q.attempt == attempt)
        }
        if (specialFilter == "wrong") {
            val keys = wrongList.map { it.questionKey }.toSet()
            list = list.filter { it.uniqueKey() in keys }
        } else if (specialFilter == "bookmark") {
            val keys = bookmarks.map { it.questionKey }.toSet()
            list = list.filter { it.uniqueKey() in keys }
        }
        list.size
    }

    val wrongForSubject = remember(wrongList, subject) { wrongList.count { it.subject == subject } }
    val bookmarksForSubject = remember(bookmarks, subject) { bookmarks.count { it.subject == subject } }

    val timerOptions = listOf(
        "none" to "Off",
        "whole:20" to "20 Minutes",
        "whole:30" to "30 Minutes",
        "whole:45" to "45 Minutes",
        "whole:60" to "60 Minutes",
        "whole:90" to "90 Minutes",
        "question:60" to "60 Seconds / Question",
        "question:90" to "90 Seconds / Question",
        "question:120" to "120 Seconds / Question"
    )

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "MCQ Setup · $masterGroup",
                onBack = onBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CmaScreenBanner(
                    eyebrow = "EXAM SETUP · $masterGroup",
                    title = paperLabel,
                    subtitle = if (subject.equals("Strategic Cost Management", ignoreCase = true)) {
                        "Verified PYQ MCQs: ${availableAttempts.ifEmpty { listOf("None") }.joinToString(", ")} · Answer Keys: Dec 2023 – June 2026 (June 2026 question paper pending upload)."
                    } else {
                        "Configure your round parameters before launching the timed MCQ engine."
                    },
                    badgeText = "$matchingCount AVAILABLE"
                )

                SectionCard {
                    EyebrowLabel("ROUND CONFIGURATION")
                    Spacer(modifier = Modifier.height(12.dp))

                    CmaDropdownField(
                        label = "Question Source",
                        selectedValue = source,
                        options = listOf(
                            "bank" to "MCQ Bank",
                            "pyq" to "PYQ · Previous Year MCQ"
                        ),
                        onSelected = {
                            source = it
                            if (it != "pyq") attempt = "all"
                        },
                        testTag = "mcq_source_dropdown"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    CmaDropdownField(
                        label = "Chapter",
                        selectedValue = chapter,
                        options = listOf("all" to "All Chapters") + chapters.map { it to it },
                        onSelected = { chapter = it },
                        testTag = "mcq_chapter_dropdown"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    CmaDropdownField(
                        label = "PYQ Attempt",
                        selectedValue = attempt,
                        options = listOf("all" to "All Attempts") + availableAttempts.map { it to it },
                        onSelected = { attempt = it },
                        enabled = source == "pyq",
                        testTag = "mcq_attempt_dropdown"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    CmaDropdownField(
                        label = "Timer",
                        selectedValue = timerOption,
                        options = timerOptions,
                        onSelected = { timerOption = it },
                        testTag = "mcq_timer_dropdown"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    CmaDropdownField(
                        label = "Question Order",
                        selectedValue = order,
                        options = listOf("random" to "Random", "same" to "Same Order"),
                        onSelected = { order = it },
                        testTag = "mcq_order_dropdown"
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Number of Questions",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilledTonalIconButton(
                                onClick = { questionCount = (questionCount - 5).coerceAtLeast(5) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = BrandEmeraldTeal,
                                    contentColor = BrandBrightGold
                                ),
                                modifier = Modifier.testTag("mcq_minus_questions")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease questions")
                            }
                            Text(
                                text = "$questionCount",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                color = BrandEmeraldTeal,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            FilledTonalIconButton(
                                onClick = { questionCount = (questionCount + 5).coerceAtMost(100) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = BrandEmeraldTeal,
                                    contentColor = BrandBrightGold
                                ),
                                modifier = Modifier.testTag("mcq_plus_questions")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase questions")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = specialFilter == "wrong",
                            onClick = {
                                specialFilter = if (specialFilter == "wrong") null else "wrong"
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Reattempt Wrong ($wrongForSubject)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandMetallicGold,
                                selectedLabelColor = BrandDarkTeal
                            )
                        )
                        FilterChip(
                            selected = specialFilter == "bookmark",
                            onClick = {
                                specialFilter = if (specialFilter == "bookmark") null else "bookmark"
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Bookmarked ($bookmarksForSubject)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandMetallicGold,
                                selectedLabelColor = BrandDarkTeal
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandDarkTeal,
                        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (source == "pyq") "PYQ · PREVIOUS YEAR MCQ" else "MCQ BANK",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandBrightGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${if (chapter == "all") "All Chapters" else chapter} · $questionCount Questions · ${timerOptions.firstOrNull { it.first == timerOption }?.second ?: "Off"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandWarmOffWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$matchingCount matching question(s) ready.",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandMetallicGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    CmaGoldButton(
                        text = "START PRACTICE ROUND →",
                        onClick = {
                            val parts = timerOption.split(":")
                            val mode = when (parts[0]) {
                                "whole" -> TimerMode.WHOLE
                                "question" -> TimerMode.PER_QUESTION
                                else -> TimerMode.NONE
                            }
                            val config = McqSetupConfig(
                                groupKey = groupKey,
                                masterGroup = masterGroup,
                                subject = subject,
                                source = source,
                                chapter = chapter,
                                attempt = if (source == "pyq") attempt else null,
                                questionCount = questionCount,
                                order = order,
                                timerMode = mode,
                                wholeDurationMinutes = if (mode == TimerMode.WHOLE) parts.getOrNull(1)?.toIntOrNull() ?: 30 else 0,
                                perQuestionSeconds = if (mode == TimerMode.PER_QUESTION) parts.getOrNull(1)?.toIntOrNull() ?: 60 else 0,
                                specialFilter = specialFilter
                            )
                            viewModel.startMcqRound(config)
                            onStartRound()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_mcq_round_button")
                    )
                }
            }
        }
    }
}

@Composable
fun McqRunScreen(
    viewModel: CmaViewModel,
    onExit: () -> Unit,
    onOpenAnswerKey: (attemptName: String?) -> Unit
) {
    val setup by viewModel.activeMcqSetup.collectAsStateWithLifecycle()
    val questionsState by viewModel.publishedQuestionsState.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val wrongState by viewModel.wrongQuestionsState.collectAsStateWithLifecycle()
    val lastResult by viewModel.lastMcqResult.collectAsStateWithLifecycle()

    val currentSetup = setup
    if (currentSetup == null) {
        LaunchedEffect(Unit) { onExit() }
        return
    }

    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val wrongRecords = (wrongState as? UiState.Success)?.data.orEmpty()

    val roundQuestions = remember(currentSetup) {
        viewModel.filterMcqQuestions(allQuestions, currentSetup, bookmarks, wrongRecords)
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    var isFinished by remember { mutableStateOf(false) }
    var elapsedSeconds by remember(currentSetup) { mutableIntStateOf(0) }

    var wholeSecondsLeft by remember(currentSetup) {
        mutableIntStateOf(currentSetup.wholeDurationMinutes * 60)
    }
    var questionSecondsLeft by remember(currentSetup, currentIndex) {
        mutableIntStateOf(currentSetup.perQuestionSeconds)
    }

    fun finishRound(reason: String) {
        if (isFinished) return
        isFinished = true
        viewModel.submitMcqRound(
            setup = currentSetup,
            questions = roundQuestions,
            answers = answers.toMap(),
            reason = reason,
            timeTakenSeconds = elapsedSeconds
        )
    }

    LaunchedEffect(currentSetup, isFinished, roundQuestions.size) {
        if (isFinished || roundQuestions.isEmpty()) return@LaunchedEffect
        while (!isFinished) {
            delay(1000L)
            elapsedSeconds++
            if (currentSetup.timerMode == TimerMode.WHOLE) {
                wholeSecondsLeft--
                if (wholeSecondsLeft <= 0) {
                    finishRound("time")
                    break
                }
            } else if (currentSetup.timerMode == TimerMode.PER_QUESTION) {
                questionSecondsLeft--
                if (questionSecondsLeft <= 0) {
                    if (currentIndex < roundQuestions.lastIndex) {
                        currentIndex++
                        questionSecondsLeft = currentSetup.perQuestionSeconds
                    } else {
                        finishRound("time")
                        break
                    }
                }
            }
        }
    }

    val timerLabel = when (currentSetup.timerMode) {
        TimerMode.NONE -> "NO TIMER"
        TimerMode.WHOLE -> formatMmSs(wholeSecondsLeft)
        TimerMode.PER_QUESTION -> formatMmSs(questionSecondsLeft)
    }
    val isUrgent = (currentSetup.timerMode == TimerMode.WHOLE && wholeSecondsLeft in 1..60) ||
        (currentSetup.timerMode == TimerMode.PER_QUESTION && questionSecondsLeft in 1..10)

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "${currentSetup.subject} · MCQ",
                onBack = onExit,
                trailingAction = {
                    if (!isFinished && roundQuestions.isNotEmpty()) {
                        CountdownTimerBadge(
                            label = timerLabel,
                            isUrgent = isUrgent,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (roundQuestions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionCard {
                        EyebrowLabel("NO MATCHING QUESTIONS")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("No questions found", style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "No matching MCQ questions were found for this subject, chapter, or attempt filter. Try Strategic Cost Management (June 2024) or adjust your chapter/attempt filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        CmaGoldButton(
                            text = "Back to MCQ Setup",
                            onClick = onExit,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else if (isFinished && lastResult != null) {
                val res = lastResult!!
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Deep Emerald Teal Result Scorecard
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = BrandEmeraldTeal,
                        border = BorderStroke(1.5.dp, BrandMetallicGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(BrandEmeraldTeal, BrandMidTeal, BrandDarkTeal)
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = BrandMetallicGold
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = BrandDarkTeal,
                                            modifier = Modifier.padding(10.dp).size(26.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "PRACTICE EVALUATED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandBrightGold
                                        )
                                        Text(
                                            text = "${res.percentage}% Score",
                                            style = MaterialTheme.typography.headlineLarge,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = BrandPureWhite
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BrandDarkTeal.copy(alpha = 0.78f),
                                    border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (res.reason == "time") "Time elapsed · Attempt auto-submitted" else "Submitted · Attempt saved to Cloud Firestore",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BrandBrightGold
                                        )
                                        Text(
                                            text = "Answered: ${res.answered}/${res.total} · Correct: ${res.correct} · Wrong/Skipped: ${res.wrong}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = BrandWarmOffWhite
                                        )
                                    }
                                }

                                if (currentSetup.source == "pyq" && currentSetup.subject == "Strategic Cost Management") {
                                    OutlinedButton(
                                        onClick = { onOpenAnswerKey(res.attemptNames.firstOrNull()) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandBrightGold),
                                        border = BorderStroke(1.dp, BrandMetallicGold),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Open Verified Answer Key", fontWeight = FontWeight.Bold)
                                    }
                                }

                                CmaGoldButton(
                                    text = "BACK TO MCQ PORTAL",
                                    onClick = onExit,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Review breakdown on Pure White cards
                    roundQuestions.forEachIndexed { idx, q ->
                        val picked = answers[idx]
                        val isRight = picked != null && picked == q.correctAnswerIndex
                        SectionCard(
                            borderColor = if (isRight) BrandGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isRight) BrandGreenSoft else MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    text = "Q${q.questionNo.ifBlank { idx + 1 }} · ${if (isRight) "CORRECT" else "INCORRECT / SKIPPED"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isRight) BrandGreen else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            FormattedQuestionText(plainText = q.questionText, htmlText = q.questionHtml)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (picked != null && picked in q.options.indices) {
                                Text(
                                    text = "Your answer: ${q.options[picked]}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (q.correctAnswerIndex in q.options.indices) {
                                Text(
                                    text = "Correct answer: ${q.options[q.correctAnswerIndex]}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandGreen
                                )
                            }
                            if (!q.explanation.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BrandWarmOffWhite,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = q.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val q = roundQuestions[currentIndex]
                val bookmarkedKeys = remember(bookmarks) { bookmarks.map { it.questionKey }.toSet() }
                val isBookmarked = q.uniqueKey() in bookmarkedKeys

                Column(
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                EyebrowLabel(if (currentSetup.source == "pyq") "PYQ · PREVIOUS YEAR MCQ" else "MCQ BANK")
                                Text(
                                    text = "Question ${currentIndex + 1} of ${roundQuestions.size}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = BrandTealSoft
                            ) {
                                Text(
                                    text = currentSetup.chapter.let { if (it == "all") "All Chapters" else it },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandEmeraldTeal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        EyebrowLabel("JUMP TO QUESTION")
                        Spacer(modifier = Modifier.height(8.dp))
                        QuestionNavigatorGrid(
                            labels = roundQuestions.mapIndexed { i, item -> item.questionNo.ifBlank { "${i + 1}" } },
                            activeIndex = currentIndex,
                            answeredIndices = answers.keys,
                            onSelect = { currentIndex = it }
                        )
                    }

                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrandEmeraldTeal
                            ) {
                                Text(
                                    text = "Question ${q.questionNo.ifBlank { currentIndex + 1 }}" +
                                        (if (q.marks > 0) " · ${q.marks} Marks" else ""),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandBrightGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            if (!q.attempt.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = BrandGoldSoft
                                ) {
                                    Text(
                                        text = q.attempt,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandDarkTeal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        FormattedQuestionText(plainText = q.questionText, htmlText = q.questionHtml)
                        Spacer(modifier = Modifier.height(14.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            q.options.forEachIndexed { optIdx, optionText ->
                                val selected = answers[currentIndex] == optIdx
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) BrandTealSoft else BrandWarmOffWhite,
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) BrandEmeraldTeal else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { answers[currentIndex] = optIdx }
                                        .testTag("mcq_option_$optIdx")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { answers[currentIndex] = optIdx },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = BrandEmeraldTeal
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${('A' + optIdx)}. $optionText",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.toggleBookmark(q, isBookmarked) },
                                border = BorderStroke(
                                    1.dp,
                                    if (isBookmarked) BrandMetallicGold else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null,
                                    tint = if (isBookmarked) BrandMetallicGold else BrandEmeraldTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isBookmarked) "Bookmarked" else "Bookmark")
                            }
                            OutlinedButton(
                                onClick = { answers.remove(currentIndex) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clear")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (currentIndex > 0) currentIndex-- },
                                enabled = currentIndex > 0,
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Previous")
                            }
                            CmaGoldButton(
                                text = if (currentIndex == roundQuestions.lastIndex) "SUBMIT" else "Next →",
                                onClick = {
                                    if (currentIndex < roundQuestions.lastIndex) currentIndex++
                                    else finishRound("manual")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mcq_next_or_submit")
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatMmSs(totalSeconds: Int): String {
    val s = totalSeconds.coerceAtLeast(0)
    val m = s / 60
    val rem = s % 60
    return "${m.toString().padStart(2, '0')}:${rem.toString().padStart(2, '0')}"
}
