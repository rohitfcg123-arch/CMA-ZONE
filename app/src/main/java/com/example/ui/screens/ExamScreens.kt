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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.master.ChapterMaster
import com.example.data.model.FullExamSetupConfig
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
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.viewmodel.CmaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ExamSetupScreen(
    viewModel: CmaViewModel,
    onStartExam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questionsState by viewModel.publishedQuestionsState.collectAsStateWithLifecycle()
    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()

    val prefsSnapshot by viewModel.preferencesState.collectAsStateWithLifecycle()
    var groupKey by remember(prefsSnapshot.selectedGroupKey) { mutableStateOf(prefsSnapshot.selectedGroupKey) }
    val subjects = remember(groupKey) { ChapterMaster.subjectsForGroupKey(groupKey) }
    var subject by remember(groupKey) {
        mutableStateOf(
            if (groupKey == "final3" && subjects.contains("Strategic Cost Management")) "Strategic Cost Management"
            else subjects.firstOrNull().orEmpty()
        )
    }
    val chapters = remember(subject) { ChapterMaster.chaptersForSubject(subject) }
    var chapter by remember(subject) { mutableStateOf("all") }
    val verifiedSessions = remember(allQuestions, subject) {
        ChapterMaster.verifiedPyqSessions(allQuestions, subject)
    }
    var sourceCategory by remember { mutableStateOf("PYQ") }
    var attempt by remember(subject, verifiedSessions) { mutableStateOf("suggested") }
    var durationMinutes by remember { mutableIntStateOf(195) }
    var notice by remember { mutableStateOf<String?>(null) }

    val matchingQuestions = remember(allQuestions, subject, chapter, attempt, groupKey, sourceCategory) {
        allQuestions.filter { q ->
            q.subject == subject &&
                q.groupName == ChapterMaster.masterNameForGroupKey(groupKey) &&
                (chapter == "all" || q.chapter == chapter) &&
                q.surfaces.contains("full-exam") &&
                q.sourceCategory.equals(sourceCategory, ignoreCase = true) &&
                (sourceCategory != "PYQ" || attempt == "suggested" || q.attempt == attempt)
        }
    }
    val matchingMcqCount = matchingQuestions.count { it.questionType == "mcq" }
    val matchingSubjectiveCount = matchingQuestions.count { it.questionType == "subjective" }
    val matchingCount = matchingMcqCount + matchingSubjectiveCount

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
                eyebrow = "FULL-LENGTH EXAM ENGINE",
                title = "Full-Length CMA Exam",
                subtitle = "15 MCQs on screen + Subjective section on paper. The timer begins only when you press Start Full Exam.",
                badgeText = formatDurationLabel(durationMinutes).uppercase()
            )

            SectionCard {
                EyebrowLabel("EXAM PAPER CONFIGURATION")
                Spacer(modifier = Modifier.height(12.dp))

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
                    label = "Chapter Scope",
                    selectedValue = chapter,
                    options = listOf("all" to "All Chapters") + chapters.map { it to it },
                    onSelected = { chapter = it }
                )
                Spacer(modifier = Modifier.height(10.dp))
                CmaDropdownField(
                    label = "Paper Category",
                    selectedValue = sourceCategory,
                    options = listOf("PYQ" to "Previous Year Paper", "MTP" to "Mock Test Paper", "MODEL" to "Model Question Paper"),
                    onSelected = { sourceCategory = it; attempt = "suggested" }
                )
                Spacer(modifier = Modifier.height(10.dp))
                CmaDropdownField(
                    label = "Question Source / Attempt",
                    selectedValue = attempt,
                    options = listOf("suggested" to if (sourceCategory == "PYQ") "All available PYQ attempts" else "All $sourceCategory questions") +
                        if (sourceCategory == "PYQ") verifiedSessions.map { it to "$it (Verified)" } else emptyList(),
                    onSelected = { attempt = it }
                )
                Spacer(modifier = Modifier.height(10.dp))
                CmaDropdownField(
                    label = "Exam Timing",
                    selectedValue = durationMinutes.toString(),
                    options = listOf(
                        "60" to "1 Hour",
                        "120" to "2 Hours",
                        "180" to "3 Hours",
                        "195" to "3 Hours 15 Minutes",
                        "210" to "3 Hours 30 Minutes",
                        "240" to "4 Hours"
                    ),
                    onSelected = { durationMinutes = it.toIntOrNull() ?: 195 }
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
                            text = "${subject.ifBlank { "Select Subject" }} · ${if (chapter == "all") "All Chapters" else chapter} · ${formatDurationLabel(durationMinutes)} · 15 MCQ + Subjective",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandBrightGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$matchingMcqCount MCQ + $matchingSubjectiveCount Subjective = $matchingCount matching question(s) available.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandWarmOffWhite
                        )
                    }
                }

                if (!notice.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = notice.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                CmaGoldButton(
                    text = "START FULL EXAM →",
                    onClick = {
                        if (subject.isBlank()) {
                            notice = "Please select CMA Group and Subject first."
                            return@CmaGoldButton
                        }
                        if (matchingCount == 0 || matchingMcqCount == 0 || matchingSubjectiveCount == 0) {
                            notice = "This paper is incomplete. Available: $matchingMcqCount MCQ and $matchingSubjectiveCount Subjective. Upload both sections for the same attempt before starting a full exam."
                            return@CmaGoldButton
                        }
                        notice = null
                        viewModel.startFullExam(
                            FullExamSetupConfig(
                                groupKey = groupKey,
                                masterGroup = ChapterMaster.masterNameForGroupKey(groupKey),
                                subject = subject,
                                chapter = chapter,
                                attempt = attempt,
                                durationMinutes = durationMinutes,
                                mcqCount = 15,
                                sourceCategory = sourceCategory
                            )
                        )
                        onStartExam()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_full_exam_button")
                )
            }

            SectionCard {
                EyebrowLabel("PAPER STRUCTURE")
                Spacer(modifier = Modifier.height(4.dp))
                Text("How the full-length paper works", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandWarmOffWhite,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("01 · MCQ Section", style = MaterialTheme.typography.titleMedium, color = BrandEmeraldTeal)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "First 15 questions. Options are selectable directly on screen and scored automatically on submission.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandWarmOffWhite,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("02 · Subjective Section", style = MaterialTheme.typography.titleMedium, color = BrandEmeraldTeal)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Displayed after MCQs with marks and chapter tags for solving on paper.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExamRunScreen(
    viewModel: CmaViewModel,
    onExit: () -> Unit
) {
    val setup by viewModel.activeFullExamSetup.collectAsStateWithLifecycle()
    val questionsState by viewModel.publishedQuestionsState.collectAsStateWithLifecycle()
    val currentSetup = setup
    if (currentSetup == null) {
        LaunchedEffect(Unit) { onExit() }
        return
    }

    val allQuestions = (questionsState as? UiState.Success)?.data.orEmpty()
    val (mcqQuestions, subjectiveQuestions) = remember(allQuestions, currentSetup) {
        viewModel.filterFullExamQuestions(allQuestions, currentSetup)
    }
    val combinedQuestions = remember(mcqQuestions, subjectiveQuestions) {
        mcqQuestions + subjectiveQuestions
    }

    var mcqIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    var secondsLeft by remember(currentSetup) { mutableIntStateOf(currentSetup.durationMinutes * 60) }
    var finished by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun finishExam(reason: String) {
        if (finished) return
        finished = true
        val elapsed = (currentSetup.durationMinutes * 60 - secondsLeft).coerceAtLeast(1)
        viewModel.submitFullExam(
            setup = currentSetup,
            mcqQuestions = mcqQuestions,
            subjectiveQuestions = subjectiveQuestions,
            totalQuestions = combinedQuestions.size,
            answers = answers.toMap(),
            reason = reason,
            timeTakenSeconds = elapsed
        )
    }

    LaunchedEffect(currentSetup, finished) {
        if (finished || combinedQuestions.isEmpty()) return@LaunchedEffect
        while (!finished && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
            if (secondsLeft <= 0) {
                finishExam("time")
                break
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit Full-Length Exam?") },
            text = { Text("If you exit now without submitting, your current attempt will not be recorded.") },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onExit()
                }) { Text("Exit Exam") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Continue Exam") }
            }
        )
    }

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "Full Exam · ${currentSetup.subject}",
                onBack = { if (finished) onExit() else showExitDialog = true },
                trailingAction = {
                    CountdownTimerBadge(
                        label = formatHhMmSs(secondsLeft),
                        isUrgent = secondsLeft in 1..300,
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
                        EyebrowLabel("FULL-LENGTH EXAM")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(currentSetup.subject, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "${if (currentSetup.chapter == "all") "All Chapters" else currentSetup.chapter} · ${combinedQuestions.size} Questions",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (combinedQuestions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            EyebrowLabel("JUMP TO QUESTION / SUB-QUESTION")
                            Spacer(modifier = Modifier.height(8.dp))
                            QuestionNavigatorGrid(
                                labels = combinedQuestions.mapIndexed { i, q -> q.questionNo.ifBlank { "${i + 1}" } },
                                activeIndex = mcqIndex,
                                answeredIndices = answers.keys,
                                onSelect = { idx ->
                                    if (idx < mcqQuestions.size) {
                                        mcqIndex = idx
                                        scope.launch { listState.animateScrollToItem(1) }
                                    } else {
                                        val subIdx = idx - mcqQuestions.size
                                        scope.launch { listState.animateScrollToItem(2 + subIdx) }
                                    }
                                }
                            )
                        }
                    }
                }

                if (mcqQuestions.isNotEmpty()) {
                    item {
                        val q = mcqQuestions[mcqIndex]
                        SectionCard {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrandEmeraldTeal
                            ) {
                                Text(
                                    text = "MCQ Question ${mcqIndex + 1} of ${mcqQuestions.size} · ${q.questionNo}" +
                                        if (q.marks > 0) " (${q.marks} Marks)" else "",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrandBrightGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            FormattedQuestionText(plainText = q.questionText, htmlText = q.questionHtml)
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                q.options.forEachIndexed { optIdx, text ->
                                    val selected = answers[mcqIndex] == optIdx
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) BrandTealSoft else BrandWarmOffWhite,
                                        border = BorderStroke(
                                            if (selected) 2.dp else 1.dp,
                                            if (selected) BrandEmeraldTeal else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !finished) { answers[mcqIndex] = optIdx }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            RadioButton(
                                                selected = selected,
                                                enabled = !finished,
                                                onClick = { answers[mcqIndex] = optIdx },
                                                colors = RadioButtonDefaults.colors(selectedColor = BrandEmeraldTeal)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${('A' + optIdx)}. $text",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { if (mcqIndex > 0) mcqIndex-- },
                                    enabled = mcqIndex > 0,
                                    modifier = Modifier.weight(1f).height(50.dp)
                                ) { Text("← Previous") }
                                CmaGoldButton(
                                    text = if (mcqIndex == mcqQuestions.lastIndex) "To Subjective ↓" else "Next MCQ →",
                                    onClick = {
                                        if (mcqIndex < mcqQuestions.lastIndex) mcqIndex++
                                        else scope.launch { listState.animateScrollToItem(2) }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (subjectiveQuestions.isEmpty()) {
                    item {
                        SectionCard {
                            EyebrowLabel("SUBJECTIVE SECTION")
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "No subjective questions are currently published for this filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    itemsIndexed(subjectiveQuestions) { idx, q ->
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(8.dp), color = BrandEmeraldTeal) {
                                    Text(
                                        text = "Subjective ${q.questionNo.ifBlank { idx + 1 }}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrandBrightGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                if (q.marks > 0) {
                                    Surface(shape = RoundedCornerShape(999.dp), color = BrandGoldSoft) {
                                        Text(
                                            text = "${q.marks} Marks",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BrandDarkTeal,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Chapter: ${q.chapter}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            FormattedQuestionText(plainText = q.questionText, htmlText = q.questionHtml)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Solve this question on paper.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    SectionCard {
                        if (finished) {
                            val correct = mcqQuestions.indices.count { i -> answers[i] == mcqQuestions[i].correctAnswerIndex }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandGreenSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Full Exam completed and saved. MCQ score: $correct/${mcqQuestions.size}.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrandGreen,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        CmaGoldButton(
                            text = if (finished) "RETURN TO EXAM SETUP" else "SUBMIT FULL EXAM",
                            onClick = { if (finished) onExit() else finishExam("manual") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_full_exam_button")
                        )
                    }
                }
            }
        }
    }
}

private fun formatHhMmSs(totalSeconds: Int): String {
    val s = totalSeconds.coerceAtLeast(0)
    val h = s / 3600
    val m = (s % 3600) / 60
    val rem = s % 60
    return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${rem.toString().padStart(2, '0')}"
}
