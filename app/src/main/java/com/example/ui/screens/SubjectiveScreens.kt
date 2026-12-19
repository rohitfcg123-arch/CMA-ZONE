package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.master.ChapterMaster
import com.example.data.model.SubjectiveSetupConfig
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
import com.example.ui.theme.BrandPureWhite
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.CmaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SubjectiveSetupScreen(
    viewModel: CmaViewModel,
    onStartPaper: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questionsState by viewModel.publishedQuestionsState.collectAsStateWithLifecycle()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    val prefsSnapshot by viewModel.preferencesState.collectAsStateWithLifecycle()
    var mode by remember { mutableStateOf("pyq") } // "pyq" or "mtp"
    var groupKey by remember(prefsSnapshot.selectedGroupKey) { mutableStateOf(prefsSnapshot.selectedGroupKey) }
    val subjects = remember(groupKey) { ChapterMaster.subjectsForGroupKey(groupKey) }
    var subject by remember(groupKey) { mutableStateOf(subjects.firstOrNull().orEmpty()) }
    val chapters = remember(subject) { ChapterMaster.chaptersForSubject(subject) }
    var chapter by remember(subject) { mutableStateOf("all") }
    val verifiedSessions = remember(allQuestions, subject) {
        ChapterMaster.verifiedPyqSessions(allQuestions, subject)
    }
    var attempt by remember(subject, verifiedSessions) {
        mutableStateOf("all")
    }
    var durationMinutes by remember { mutableIntStateOf(180) }
    var validationNotice by remember { mutableStateOf<String?>(null) }

    val durationOptions = listOf(
        "60" to "1 Hour",
        "90" to "1 Hour 30 Minutes",
        "120" to "2 Hours",
        "150" to "2 Hours 30 Minutes",
        "180" to "3 Hours",
        "195" to "3 Hours 15 Minutes",
        "210" to "3 Hours 30 Minutes",
        "240" to "4 Hours"
    )

    val matchingCount = remember(allQuestions, mode, subject, chapter, attempt) {
        allQuestions.count { q ->
            q.questionType != "mcq" &&
                q.subject == subject &&
                (q.surfaces.contains("subjective-pyq") || q.surfaces.contains("subjective-mtp")) &&
                (chapter == "all" || q.chapter == chapter) &&
                (mode != "pyq" || attempt == "all" || q.attempt == attempt)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CmaScreenBanner(
                eyebrow = "SUBJECTIVE PRACTICE CENTRE",
                title = "PYQ & Mock Test Papers",
                subtitle = "Select your CMA level, subject, and chapter. Previous Year Papers and MTPs stay cleanly separated.",
                badgeText = mode.uppercase()
            )

            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModeSelectCard(
                        title = "PYQ",
                        subtitle = "Previous Year Questions",
                        selected = mode == "pyq",
                        onClick = { mode = "pyq" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("subjective_mode_pyq")
                    )
                    ModeSelectCard(
                        title = "MTP",
                        subtitle = "Mock Test Papers",
                        selected = mode == "mtp",
                        onClick = { mode = "mtp" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("subjective_mode_mtp")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                CmaDropdownField(
                    label = "CMA Group",
                    selectedValue = groupKey,
                    options = ChapterMaster.groups.map { it.key to it.label },
                    onSelected = {
                        groupKey = it
                        subject = ChapterMaster.subjectsForGroupKey(it).firstOrNull().orEmpty()
                        chapter = "all"
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                CmaDropdownField(
                    label = "Subject",
                    selectedValue = subject,
                    options = subjects.map { it to ChapterMaster.formatPaperLabel(it) },
                    onSelected = {
                        subject = it
                        chapter = "all"
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                CmaDropdownField(
                    label = "Chapter",
                    selectedValue = chapter,
                    options = listOf("all" to "All Chapters") + chapters.map { it to it },
                    onSelected = { chapter = it }
                )
                if (mode == "pyq") {
                    Spacer(modifier = Modifier.height(10.dp))
                    val sessionOptions = if (verifiedSessions.isEmpty()) {
                        listOf("all" to "All Verified Sessions (None uploaded yet)")
                    } else {
                        listOf("all" to "All Verified Sessions (${verifiedSessions.size})") +
                            verifiedSessions.map { it to it }
                    }
                    CmaDropdownField(
                        label = "PYQ / Paper Attempt",
                        selectedValue = attempt,
                        options = sessionOptions,
                        onSelected = { attempt = it }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                CmaDropdownField(
                    label = "Exam Timing",
                    selectedValue = durationMinutes.toString(),
                    options = durationOptions,
                    onSelected = { durationMinutes = it.toIntOrNull() ?: 180 }
                )

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandDarkTeal,
                    border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${mode.uppercase()} · ${subject.ifBlank { "Select Subject" }} · ${if (chapter == "all") "All Chapters" else chapter} · ${formatDurationLabel(durationMinutes)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandBrightGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$matchingCount matching subjective question(s) available.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandWarmOffWhite
                        )
                    }
                }

                if (!validationNotice.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = validationNotice.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                CmaGoldButton(
                    text = "START SUBJECTIVE PRACTICE →",
                    onClick = {
                        if (subject.isBlank()) {
                            validationNotice = "Please select CMA Group and Subject first."
                            return@CmaGoldButton
                        }
                        validationNotice = null
                        val config = SubjectiveSetupConfig(
                            mode = mode,
                            groupKey = groupKey,
                            masterGroup = ChapterMaster.masterNameForGroupKey(groupKey),
                            subject = subject,
                            chapter = chapter,
                            attempt = if (mode == "pyq") attempt else null,
                            durationMinutes = durationMinutes
                        )
                        viewModel.startSubjectivePractice(config)
                        onStartPaper()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_subjective_button")
                )
            }

            SectionCard {
                EyebrowLabel("CHAPTER MASTER")
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Subject & Chapter Master",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    chapters.forEachIndexed { i, ch ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandWarmOffWhite,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = BrandEmeraldTeal
                                ) {
                                    Text(
                                        text = (i + 1).toString().padStart(2, '0'),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandBrightGold,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = ch, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectiveRunScreen(
    viewModel: CmaViewModel,
    onExit: () -> Unit
) {
    val setup by viewModel.activeSubjectiveSetup.collectAsStateWithLifecycle()
    val questionsState by viewModel.publishedQuestionsState.collectAsStateWithLifecycle()
    val currentSetup = setup
    if (currentSetup == null) {
        LaunchedEffect(Unit) { onExit() }
        return
    }

    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
    val paperQuestions = remember(allQuestions, currentSetup) {
        viewModel.filterSubjectiveQuestions(allQuestions, currentSetup)
    }

    var secondsLeft by remember(currentSetup) { mutableIntStateOf(currentSetup.durationMinutes * 60) }
    var finished by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun submitPaper(reason: String) {
        if (finished) return
        finished = true
        val elapsed = (currentSetup.durationMinutes * 60 - secondsLeft).coerceAtLeast(1)
        viewModel.submitSubjectivePaper(
            setup = currentSetup,
            questions = paperQuestions,
            reason = reason,
            timeTakenSeconds = elapsed
        )
    }

    LaunchedEffect(currentSetup, finished) {
        if (finished) return@LaunchedEffect
        while (!finished && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
            if (secondsLeft <= 0) {
                submitPaper("time")
                break
            }
        }
    }

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "${currentSetup.mode.uppercase()} · ${currentSetup.subject}",
                onBack = onExit,
                trailingAction = {
                    CountdownTimerBadge(
                        label = "${(secondsLeft / 60).toString().padStart(2, '0')}:${(secondsLeft % 60).toString().padStart(2, '0')}",
                        isUrgent = secondsLeft in 1..120,
                        modifier = Modifier.padding(end = 6.dp)
                    )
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
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionCard {
                        EyebrowLabel(if (currentSetup.mode == "mtp") "MTP" else "PYQ · ${currentSetup.attempt ?: "All Attempts"}")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = currentSetup.subject, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "${if (currentSetup.chapter == "all") "All Chapters" else currentSetup.chapter} · ${paperQuestions.size} questions · Solve on paper",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (paperQuestions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            EyebrowLabel("JUMP TO QUESTION / SUB-QUESTION")
                            Spacer(modifier = Modifier.height(8.dp))
                            QuestionNavigatorGrid(
                                labels = paperQuestions.mapIndexed { i, q -> q.questionNo.ifBlank { "${i + 1}" } },
                                activeIndex = -1,
                                answeredIndices = emptySet(),
                                onSelect = { idx ->
                                    scope.launch { listState.animateScrollToItem(idx + 1) }
                                }
                            )
                        }
                    }
                }

                if (paperQuestions.isEmpty()) {
                    item {
                        SectionCard {
                            Text(
                                text = "No matching subjective questions found for this selection.",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Try switching the attempt filter, selecting All Chapters, or choosing Strategic Cost Management (June 2024).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = onExit) { Text("Back to Subjective Setup") }
                        }
                    }
                } else {
                    itemsIndexed(paperQuestions) { idx, q ->
                        var showModelAnswer by remember(q.id) { mutableStateOf(false) }
                        val uriHandler = LocalUriHandler.current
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
                                        text = "Question ${q.questionNo.ifBlank { idx + 1 }}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrandBrightGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = BrandGoldSoft
                                ) {
                                    Text(
                                        text = q.attempt ?: currentSetup.mode.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandDarkTeal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Chapter: ${q.chapter}" + if (q.marks > 0) " · Marks: ${q.marks}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            FormattedQuestionText(plainText = q.questionText, htmlText = q.questionHtml)
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandWarmOffWhite,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Solve this question on paper.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            if (!q.modelAnswer.isNullOrBlank() || !q.answerFileUrl.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(onClick = { showModelAnswer = !showModelAnswer }) {
                                    Text(
                                        text = if (showModelAnswer) "Hide Model Answer" else "Show Model Answer",
                                        color = BrandEmeraldTeal,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (showModelAnswer) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = BrandGreenSoft,
                                        border = BorderStroke(1.dp, BrandGreen.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            if (!q.modelAnswer.isNullOrBlank()) {
                                                FormattedQuestionText(
                                                    plainText = q.modelAnswer,
                                                    htmlText = q.modelAnswer,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            if (!q.answerFileUrl.isNullOrBlank()) {
                                                TextButton(onClick = { q.answerFileUrl?.let { uriHandler.openUri(it) } }) {
                                                    Text(q.answerFileName?.let { "Open suggested answer: $it" } ?: "Open suggested answer attachment")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SectionCard {
                            if (finished) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BrandGreenSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Paper submitted. Exam session completed and saved.",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrandGreen,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                            CmaGoldButton(
                                text = if (finished) "SUBMITTED" else "SUBMIT PAPER",
                                onClick = { submitPaper("submitted") },
                                enabled = !finished,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_subjective_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSelectCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) BrandEmeraldTeal else BrandWarmOffWhite,
        contentColor = if (selected) BrandPureWhite else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) BrandMetallicGold else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = if (selected) BrandBrightGold else BrandEmeraldTeal
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) BrandWarmOffWhite else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun formatDurationLabel(mins: Int): String {
    val h = mins / 60
    val m = mins % 60
    return "$h Hour" + (if (h != 1) "s" else "") + (if (m > 0) " $m Minutes" else "")
}
