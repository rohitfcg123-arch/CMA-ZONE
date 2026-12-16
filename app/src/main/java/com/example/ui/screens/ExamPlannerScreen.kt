package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.master.ChapterMaster
import com.example.data.model.ExamTargetRecord
import com.example.data.model.RevisionTaskRecord
import com.example.data.model.UiState
import com.example.ui.components.CmaBrandLogoImage
import com.example.ui.components.CmaDropdownField
import com.example.ui.theme.BrandBrightGold
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandPureWhite
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandRedSoft
import com.example.ui.theme.BrandTextPrimary
import com.example.ui.theme.BrandTextSecondary
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.theme.InterFontFamily
import com.example.ui.viewmodel.CmaViewModel
import com.example.ui.viewmodel.PlannerSaveState
import java.time.LocalDate

private val PlannerBgDeep = Color(0xFF00211E)
private val PlannerCardDark = Color(0xFF043430)
private val PlannerFieldBorderLight = Color(0xFFD9D3C4)
private val PlannerFieldMuted = Color(0xFF6A7B77)
private val PlannerTaskGreen = Color(0xFF22A05B)
private val PlannerProgressTrack = Color(0xFFE3DEC8)

private data class ExamSessionPreset(
    val title: String,
    val dateIso: String
)

private val DefaultExamPresets = listOf(
    ExamSessionPreset("CMA Final – Dec 2026", "2026-12-25"),
    ExamSessionPreset("CMA Final – June 2027", "2027-06-11"),
    ExamSessionPreset("CMA Inter – Dec 2026", "2026-12-25"),
    ExamSessionPreset("CMA Inter – June 2027", "2027-06-11"),
    ExamSessionPreset("CMA Foundation – Dec 2026", "2026-12-20"),
    ExamSessionPreset("CMA Foundation – June 2027", "2027-06-14")
)

@Composable
fun ExamPlannerScreen(
    viewModel: CmaViewModel,
    onBack: () -> Unit,
    onOpenMcq: () -> Unit,
    onOpenAnswerKeys: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs by viewModel.preferencesState.collectAsStateWithLifecycle()
    val examTargetUi by viewModel.examTargetState.collectAsStateWithLifecycle()
    val tasksUi by viewModel.revisionTasksState.collectAsStateWithLifecycle()
    val saveState by viewModel.plannerSaveState.collectAsStateWithLifecycle()
    val bookmarksUi by viewModel.bookmarksState.collectAsStateWithLifecycle()
    val wrongUi by viewModel.wrongQuestionsState.collectAsStateWithLifecycle()
    val notificationPrefs by viewModel.notificationPrefsState.collectAsStateWithLifecycle()
    val weakTopics by viewModel.weakTopicsState.collectAsStateWithLifecycle()

    val bookmarkCount = (bookmarksUi as? UiState.Success)?.data?.size ?: 0
    val wrongCount = (wrongUi as? UiState.Success)?.data?.size ?: 0

    var examTitle by remember { mutableStateOf(prefs.targetExamTitle) }
    var examDateIso by remember { mutableStateOf(prefs.targetExamDateIso) }
    var targetAttempt by remember { mutableStateOf("Group 3 & 4") }
    var totalMarksInput by remember { mutableStateOf("400") }
    var group3MarksInput by remember { mutableStateOf("200") }
    var group4MarksInput by remember { mutableStateOf("200") }
    var focusAreasInput by remember { mutableStateOf("") }
    var dailyStudyHours by remember { mutableIntStateOf(4) }
    var hasLoadedSavedTarget by remember { mutableStateOf(false) }

    var validationError by remember { mutableStateOf<String?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showCustomExamDialog by remember { mutableStateOf(false) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<RevisionTaskRecord?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearPlannerSaveState()
        }
    }

    LaunchedEffect(examTargetUi) {
        val loaded: ExamTargetRecord? = (examTargetUi as? UiState.Success)?.data
        if (examTargetUi is UiState.Success && !hasLoadedSavedTarget) {
            if (loaded != null) {
                examTitle = loaded.examTitle.ifBlank { prefs.targetExamTitle }
                examDateIso = loaded.examDateIso.ifBlank { prefs.targetExamDateIso }
                targetAttempt = loaded.targetAttempt.ifBlank { "Group 3 & 4" }
                totalMarksInput = loaded.targetTotalMarks.toString()
                group3MarksInput = loaded.group3TargetMarks.toString()
                group4MarksInput = loaded.group4TargetMarks.toString()
                focusAreasInput = loaded.focusAreas
                dailyStudyHours = loaded.dailyStudyHours.toInt().coerceIn(1, 24)
            } else {
                examTitle = prefs.targetExamTitle
                examDateIso = prefs.targetExamDateIso
                targetAttempt = when (prefs.selectedGroupKey) {
                    "foundation" -> "All 4 Papers"
                    "inter1" -> "Group 1"
                    "inter2" -> "Group 2"
                    "final4" -> "Group 4"
                    else -> "Group 3 & 4"
                }
                val isSingle = targetAttempt == "Group 3" || targetAttempt == "Group 4" ||
                    targetAttempt == "Group 1" || targetAttempt == "Group 2" ||
                    targetAttempt == "All 4 Papers"
                totalMarksInput = if (isSingle) "200" else "400"
                group3MarksInput = "200"
                group4MarksInput = if (isSingle) "0" else "200"
            }
            hasLoadedSavedTarget = true
        }
    }

    val attemptOptions = remember(examTitle) {
        when {
            examTitle.contains("Foundation", ignoreCase = true) -> listOf("All 4 Papers")
            examTitle.contains("Inter", ignoreCase = true) -> listOf("Group 1", "Group 2", "Group 1 & 2")
            else -> listOf("Group 3", "Group 4", "Group 3 & 4")
        }
    }

    val isBothGroups = targetAttempt == "Group 3 & 4" || targetAttempt == "Group 1 & 2"
    val maxTotalMarks = if (isBothGroups) 800 else 400
    val firstGroupLabel = if (examTitle.contains("Inter", ignoreCase = true)) "Group 1 Target"
    else if (examTitle.contains("Foundation", ignoreCase = true)) "Foundation Target"
    else "Group 3 Target"
    val secondGroupLabel = if (examTitle.contains("Inter", ignoreCase = true)) "Group 2 Target"
    else "Group 4 Target"

    val (daysRemaining, formattedExamDate) = remember(examDateIso) {
        computeExamCountdown(examDateIso)
    }

    val tasks = (tasksUi as? UiState.Success)?.data.orEmpty()
    val completedTasksCount = remember(tasks) { tasks.count { it.completed } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BrandEmeraldTeal, BrandDarkTeal, PlannerBgDeep)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(BrandMetallicGold.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.1f),
                        radius = size.width * 0.34f
                    ),
                    radius = size.width * 0.34f,
                    center = Offset(size.width * 0.12f, size.height * 0.1f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(BrandMetallicGold.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.12f),
                        radius = size.width * 0.32f
                    ),
                    radius = size.width * 0.32f,
                    center = Offset(size.width * 0.92f, size.height * 0.12f)
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // A. HEADER
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    PlannerTopBar(
                        hasUnreadNotifications = prefs.hasUnreadNotifications,
                        onBack = onBack,
                        onNotificationsClick = {
                            viewModel.markNotificationsRead()
                            showNotificationsSheet = true
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = BrandMetallicGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Exam Planner & Target Attempt",
                                style = MaterialTheme.typography.headlineMedium,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPureWhite
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Plan your preparation and set realistic targets",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandWarmOffWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // B. EXAM SELECTION
            item {
                ExamSelectionBannerCard(
                    examTitle = examTitle,
                    formattedDate = formattedExamDate,
                    daysRemaining = daysRemaining,
                    onSelectPreset = { preset ->
                        examTitle = preset.title
                        examDateIso = preset.dateIso
                        targetAttempt = when {
                            preset.title.contains("Foundation", ignoreCase = true) -> "All 4 Papers"
                            preset.title.contains("Inter", ignoreCase = true) -> "Group 1 & 2"
                            else -> "Group 3 & 4"
                        }
                        if (targetAttempt == "All 4 Papers") {
                            totalMarksInput = "200"
                            group3MarksInput = "200"
                            group4MarksInput = "0"
                        } else {
                            totalMarksInput = "400"
                            group3MarksInput = "200"
                            group4MarksInput = "200"
                        }
                        validationError = null
                        viewModel.clearPlannerSaveState()
                    },
                    onOpenCustomExam = { showCustomExamDialog = true }
                )
            }

            // C. MY EXAM TARGET
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BrandWarmOffWhite,
                    border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.45f)),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_target_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.TrackChanges,
                                    contentDescription = null,
                                    tint = BrandTextPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "My Exam Target",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandTextPrimary
                                )
                            }
                            if (examTargetUi is UiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = BrandEmeraldTeal,
                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        if (examTargetUi is UiState.Error) {
                            PlannerFeedbackBanner(
                                message = (examTargetUi as UiState.Error).message,
                                isError = true
                            )
                        }

                        // Row 1: Target Attempt & Target Marks (Total)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Target Attempt",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandTextPrimary
                                )
                                CompactWarmDropdown(
                                    value = targetAttempt,
                                    options = attemptOptions,
                                    onSelected = { selected ->
                                        targetAttempt = selected
                                        validationError = null
                                        viewModel.clearPlannerSaveState()
                                        if (selected == "Group 3" || selected == "Group 1" || selected == "All 4 Papers") {
                                            group4MarksInput = "0"
                                            val g3 = group3MarksInput.toIntOrNull()?.coerceIn(0, 400) ?: 200
                                            totalMarksInput = g3.toString()
                                        } else if (selected == "Group 4" || selected == "Group 2") {
                                            group3MarksInput = "0"
                                            val g4 = (group4MarksInput.toIntOrNull()?.takeIf { it > 0 } ?: 200).coerceIn(0, 400)
                                            group4MarksInput = g4.toString()
                                            totalMarksInput = g4.toString()
                                        } else {
                                            val g3 = (group3MarksInput.toIntOrNull()?.takeIf { it > 0 } ?: 200).coerceIn(0, 400)
                                            val g4 = (group4MarksInput.toIntOrNull()?.takeIf { it > 0 } ?: 200).coerceIn(0, 400)
                                            group3MarksInput = g3.toString()
                                            group4MarksInput = g4.toString()
                                            totalMarksInput = (g3 + g4).coerceIn(0, 800).toString()
                                        }
                                    },
                                    testTag = "target_attempt_dropdown"
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Target Marks (Total)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandTextPrimary
                                )
                                TargetMarksBoxField(
                                    value = totalMarksInput,
                                    onValueChange = { raw ->
                                        if (raw.length <= 3 && raw.all { it.isDigit() }) {
                                            totalMarksInput = raw
                                            validationError = null
                                            viewModel.clearPlannerSaveState()
                                        }
                                    },
                                    maxLabel = "/ $maxTotalMarks",
                                    testTag = "target_total_marks_input"
                                )
                            }
                        }

                        // Row 2: Group 3 & Group 4 Targets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val showFirstEnabled = targetAttempt != "Group 4" && targetAttempt != "Group 2"
                            val showSecondEnabled = targetAttempt != "Group 3" && targetAttempt != "Group 1" && targetAttempt != "All 4 Papers"

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = firstGroupLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (showFirstEnabled) BrandTextPrimary else BrandTextSecondary
                                )
                                TargetMarksBoxField(
                                    value = if (showFirstEnabled) group3MarksInput else "0",
                                    onValueChange = { raw ->
                                        if (raw.length <= 3 && raw.all { it.isDigit() }) {
                                            group3MarksInput = raw
                                            val g3 = raw.toIntOrNull() ?: 0
                                            val g4 = if (isBothGroups) (group4MarksInput.toIntOrNull() ?: 0) else 0
                                            totalMarksInput = (g3 + g4).toString()
                                            validationError = null
                                            viewModel.clearPlannerSaveState()
                                        }
                                    },
                                    enabled = showFirstEnabled,
                                    maxLabel = "/ 400",
                                    testTag = "target_group3_input"
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = secondGroupLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (showSecondEnabled) BrandTextPrimary else BrandTextSecondary
                                )
                                TargetMarksBoxField(
                                    value = if (showSecondEnabled) group4MarksInput else "0",
                                    onValueChange = { raw ->
                                        if (raw.length <= 3 && raw.all { it.isDigit() }) {
                                            group4MarksInput = raw
                                            val g3 = if (isBothGroups) (group3MarksInput.toIntOrNull() ?: 0) else 0
                                            val g4 = raw.toIntOrNull() ?: 0
                                            totalMarksInput = (g3 + g4).toString()
                                            validationError = null
                                            viewModel.clearPlannerSaveState()
                                        }
                                    },
                                    enabled = showSecondEnabled,
                                    maxLabel = "/ 400",
                                    testTag = "target_group4_input"
                                )
                            }
                        }

                        // Focus Areas / Targets multiline input
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.TrackChanges,
                                    contentDescription = null,
                                    tint = BrandTextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Focus Areas / Targets",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandTextPrimary
                                )
                            }
                            OutlinedTextField(
                                value = focusAreasInput,
                                onValueChange = {
                                    if (it.length <= 1000) {
                                        focusAreasInput = it
                                        validationError = null
                                        viewModel.clearPlannerSaveState()
                                    }
                                },
                                placeholder = {
                                    Text(
                                        text = "Add subjects, weak chapters, or past paper goals...",
                                        color = PlannerFieldMuted
                                    )
                                },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = BrandPureWhite,
                                    unfocusedContainerColor = BrandPureWhite,
                                    focusedBorderColor = BrandEmeraldTeal,
                                    unfocusedBorderColor = PlannerFieldBorderLight,
                                    focusedTextColor = BrandTextPrimary,
                                    unfocusedTextColor = BrandTextPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("focus_areas_input")
                            )
                        }

                        // Daily Study Target (Hours / Day)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                tint = BrandTextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Daily Study Target",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrandTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Box(modifier = Modifier.width(86.dp)) {
                                CompactWarmDropdown(
                                    value = "$dailyStudyHours",
                                    options = (1..16).map { it.toString() },
                                    onSelected = {
                                        dailyStudyHours = it.toIntOrNull() ?: 4
                                        validationError = null
                                        viewModel.clearPlannerSaveState()
                                    },
                                    testTag = "daily_study_hours_dropdown"
                                )
                            }
                            Text(
                                text = "Hours / Day",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = BrandTextPrimary
                            )
                        }

                        if (!validationError.isNullOrBlank()) {
                            PlannerFeedbackBanner(
                                message = validationError.orEmpty(),
                                isError = true
                            )
                        } else if (saveState is PlannerSaveState.Error) {
                            PlannerFeedbackBanner(
                                message = (saveState as PlannerSaveState.Error).message,
                                isError = true
                            )
                        } else if (saveState is PlannerSaveState.Success) {
                            PlannerFeedbackBanner(
                                message = (saveState as PlannerSaveState.Success).message,
                                isError = false
                            )
                        }

                        // Save Exam Target Gold Button
                        val isSaving = saveState is PlannerSaveState.Saving
                        Button(
                            onClick = {
                                val parsedDate = runCatching { LocalDate.parse(examDateIso.trim()) }.getOrNull()
                                val total = totalMarksInput.toIntOrNull()
                                val g3 = group3MarksInput.toIntOrNull() ?: 0
                                val g4 = group4MarksInput.toIntOrNull() ?: 0
                                validationError = when {
                                    parsedDate == null -> "Please select a valid exam date."
                                    total == null -> "Enter a numeric Total Target Marks value."
                                    total < 0 || total > maxTotalMarks ->
                                        "Total Target Marks must be between 0 and $maxTotalMarks."
                                    g3 < 0 || g3 > 400 -> "$firstGroupLabel must be between 0 and 400."
                                    g4 < 0 || g4 > 400 -> "$secondGroupLabel must be between 0 and 400."
                                    else -> null
                                }
                                if (validationError == null && total != null) {
                                    viewModel.saveExamTargetToFirestore(
                                        examTitle = examTitle,
                                        examDateIso = examDateIso,
                                        targetAttempt = targetAttempt,
                                        targetTotalMarks = total,
                                        group3TargetMarks = g3,
                                        group4TargetMarks = g4,
                                        focusAreas = focusAreasInput,
                                        dailyStudyHours = dailyStudyHours
                                    )
                                }
                            },
                            enabled = !isSaving,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = BrandDarkTeal
                            ),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("save_exam_target_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFFD99E26),
                                                BrandMetallicGold,
                                                BrandBrightGold
                                            )
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = BrandDarkTeal,
                                            strokeWidth = 2.2.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Saving Exam Target…",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandDarkTeal
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = BrandDarkTeal,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Save Exam Target",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandDarkTeal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // D. DAILY REVISION CHECKLIST
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BrandWarmOffWhite,
                    border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.45f)),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_checklist_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FactCheck,
                                    contentDescription = null,
                                    tint = BrandTextPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Daily Revision Checklist",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandTextPrimary
                                )
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(BrandEmeraldTeal)
                                    .clickable {
                                        editingTask = null
                                        showTaskDialog = true
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("add_revision_task_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = BrandPureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Add",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrandPureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        when (tasksUi) {
                            is UiState.Loading -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = BrandEmeraldTeal,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Loading checklist…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BrandTextSecondary
                                    )
                                }
                            }

                            is UiState.Error -> {
                                PlannerFeedbackBanner(
                                    message = (tasksUi as UiState.Error).message,
                                    isError = true
                                )
                            }

                            is UiState.Success -> {
                                if (tasks.isEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = BrandPureWhite,
                                        border = BorderStroke(1.dp, PlannerFieldBorderLight),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "No revision tasks yet",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandTextPrimary
                                            )
                                            Text(
                                                text = "Tap + Add to create your daily study checklist. Your tasks and completion progress sync privately to your account.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = BrandTextSecondary
                                            )
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        tasks.forEach { task ->
                                            RevisionChecklistItemCard(
                                                task = task,
                                                onToggle = { viewModel.toggleRevisionTask(task) },
                                                onEdit = {
                                                    editingTask = task
                                                    showTaskDialog = true
                                                },
                                                onDelete = { viewModel.deleteRevisionTask(task.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Today's Progress Bar
                        val targetFraction = if (tasks.isEmpty()) 0f else {
                            completedTasksCount.toFloat() / tasks.size.toFloat()
                        }
                        val animatedFraction by animateFloatAsState(
                            targetValue = targetFraction.coerceIn(0f, 1f),
                            label = "checklist_progress"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Today's Progress",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandTextPrimary
                                )
                                Text(
                                    text = "$completedTasksCount / ${tasks.size} Completed",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandTextPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(PlannerProgressTrack)
                            ) {
                                if (animatedFraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(animatedFraction)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(PlannerTaskGreen)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            wrongCount = wrongCount,
            bookmarkCount = bookmarkCount,
            daysToExam = daysRemaining,
            onOpenWrongPractice = onOpenMcq,
            onOpenAnswerKeys = onOpenAnswerKeys,
            onDismiss = { showNotificationsSheet = false },
            notificationPrefs = notificationPrefs,
            weakTopics = weakTopics
        )
    }

    if (showCustomExamDialog) {
        CustomExamDateDialog(
            initialTitle = examTitle,
            initialDateIso = examDateIso,
            onConfirm = { newTitle, newIso ->
                examTitle = newTitle
                examDateIso = newIso
                validationError = null
                viewModel.clearPlannerSaveState()
                showCustomExamDialog = false
            },
            onDismiss = { showCustomExamDialog = false }
        )
    }

    if (showTaskDialog) {
        AddOrEditRevisionTaskDialog(
            existingTask = editingTask,
            selectedGroupKey = prefs.selectedGroupKey,
            onConfirm = { title, subject ->
                val existing = editingTask
                if (existing == null) {
                    viewModel.createRevisionTask(title, subject)
                } else {
                    viewModel.updateRevisionTask(existing.id, title, subject, existing.completed)
                }
                showTaskDialog = false
                editingTask = null
            },
            onDismiss = {
                showTaskDialog = false
                editingTask = null
            }
        )
    }
}

@Composable
private fun PlannerTopBar(
    hasUnreadNotifications: Boolean,
    onBack: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("planner_back_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PlannerCardDark)
                    .border(1.dp, BrandMetallicGold.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = BrandPureWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CmaBrandLogoImage(
                modifier = Modifier
                    .width(46.dp)
                    .height(34.dp),
                contentDescription = "CMA ZONE Logo"
            )
            Text(
                text = "CMA ZONE",
                fontFamily = InterFontFamily,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.6.sp,
                color = BrandBrightGold
            )
        }

        IconButton(
            onClick = onNotificationsClick,
            modifier = Modifier.testTag("planner_notifications_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PlannerCardDark)
                    .border(1.dp, BrandMetallicGold.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = BrandWarmOffWhite,
                    modifier = Modifier.size(20.dp)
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

@Composable
private fun ExamSelectionBannerCard(
    examTitle: String,
    formattedDate: String,
    daysRemaining: Long,
    onSelectPreset: (ExamSessionPreset) -> Unit,
    onOpenCustomExam: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PlannerCardDark,
        border = BorderStroke(1.2.dp, BrandMetallicGold.copy(alpha = 0.68f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(PlannerCardDark, Color(0xFF022925))
                    )
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = BrandMetallicGold,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Target Exam",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandWarmOffWhite.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF073E39),
                        border = BorderStroke(1.dp, Color(0xFF286961)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { menuExpanded = true }
                            .testTag("exam_session_dropdown")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = examTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandPureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select exam session",
                                tint = BrandWarmOffWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DefaultExamPresets.forEach { preset ->
                            DropdownMenuItem(
                                text = { Text(preset.title) },
                                onClick = {
                                    menuExpanded = false
                                    onSelectPreset(preset)
                                }
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Custom Exam Date…",
                                    fontWeight = FontWeight.Bold,
                                    color = BrandEmeraldTeal
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onOpenCustomExam()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(54.dp)
                    .background(BrandWarmOffWhite.copy(alpha = 0.2f))
            )
            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenCustomExam)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(BrandBrightGold, BrandMetallicGold)
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "D - $daysRemaining Days",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandDarkTeal
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = BrandDarkTeal,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandDarkTeal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactWarmDropdown(
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = BrandPureWhite,
            border = BorderStroke(1.dp, PlannerFieldBorderLight),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = true }
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = BrandTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand options",
                    tint = BrandTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun TargetMarksBoxField(
    value: String,
    onValueChange: (String) -> Unit,
    maxLabel: String,
    testTag: String,
    enabled: Boolean = true
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (enabled) BrandPureWhite else BrandWarmOffWhite,
        border = BorderStroke(1.dp, PlannerFieldBorderLight),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = InterFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) BrandTextPrimary else BrandTextSecondary
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                cursorBrush = SolidColor(BrandEmeraldTeal),
                modifier = Modifier
                    .weight(1f)
                    .testTag(testTag)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = maxLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = PlannerFieldMuted
            )
        }
    }
}

@Composable
private fun RevisionChecklistItemCard(
    task: RevisionTaskRecord,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BrandPureWhite,
        border = BorderStroke(1.dp, PlannerFieldBorderLight.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggle) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (task.completed) PlannerTaskGreen else Color.Transparent)
                        .border(
                            width = 1.8.dp,
                            color = if (task.completed) PlannerTaskGreen else BrandTextPrimary,
                            shape = RoundedCornerShape(6.dp)
                        )
                ) {
                    if (task.completed) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = BrandPureWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = if (task.completed) PlannerFieldMuted else BrandTextPrimary,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                )
                if (task.subject.isNotBlank()) {
                    Text(
                        text = task.subject,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (task.completed) PlannerFieldMuted else BrandEmeraldTeal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Task options",
                        tint = BrandTextPrimary
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        text = { Text("Edit Task") },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = BrandRed
                            )
                        },
                        text = { Text("Delete Task", color = BrandRed) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlannerFeedbackBanner(
    message: String,
    isError: Boolean
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isError) BrandRedSoft else BrandGreenSoft,
        border = BorderStroke(1.dp, if (isError) BrandRed.copy(alpha = 0.4f) else BrandGreen.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = if (isError) BrandRed else BrandGreen,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun CustomExamDateDialog(
    initialTitle: String,
    initialDateIso: String,
    onConfirm: (title: String, dateIso: String) -> Unit,
    onDismiss: () -> Unit
) {
    var titleInput by remember { mutableStateOf(initialTitle) }
    var dateInput by remember { mutableStateOf(initialDateIso) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BrandWarmOffWhite,
        titleContentColor = BrandTextPrimary,
        textContentColor = BrandTextPrimary,
        title = {
            Text(
                text = "Custom Exam Session & Date",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = {
                        titleInput = it
                        errorMsg = null
                    },
                    label = { Text("Exam Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateInput,
                    onValueChange = {
                        dateInput = it
                        errorMsg = null
                    },
                    label = { Text("Exam Date (YYYY-MM-DD)") },
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { err -> { Text(err) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = runCatching { LocalDate.parse(dateInput.trim()) }.getOrNull()
                    if (titleInput.isBlank()) {
                        errorMsg = "Enter an exam name."
                    } else if (parsed == null) {
                        errorMsg = "Use YYYY-MM-DD format (e.g. 2026-12-25)."
                    } else {
                        onConfirm(titleInput.trim(), parsed.toString())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandMetallicGold,
                    contentColor = BrandDarkTeal
                )
            ) {
                Text("Apply", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BrandEmeraldTeal)
            }
        }
    )
}

@Composable
private fun AddOrEditRevisionTaskDialog(
    existingTask: RevisionTaskRecord?,
    selectedGroupKey: String,
    onConfirm: (title: String, subject: String) -> Unit,
    onDismiss: () -> Unit
) {
    val subjects = remember(selectedGroupKey) {
        listOf("General" to "General / All Papers") +
            ChapterMaster.subjectsForGroupKey(selectedGroupKey).map { it to it }
    }
    var titleInput by remember { mutableStateOf(existingTask?.title.orEmpty()) }
    var subjectInput by remember {
        mutableStateOf(
            existingTask?.subject?.takeIf { it.isNotBlank() } ?: "General"
        )
    }
    var titleError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BrandWarmOffWhite,
        titleContentColor = BrandTextPrimary,
        textContentColor = BrandTextPrimary,
        title = {
            Text(
                text = if (existingTask == null) "Add Revision Task" else "Edit Revision Task",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = {
                        if (it.length <= 250) {
                            titleInput = it
                            titleError = null
                        }
                    },
                    label = { Text("Task Title") },
                    placeholder = { Text("e.g. SFM – Capital Budgeting Revision") },
                    singleLine = true,
                    isError = titleError != null,
                    supportingText = titleError?.let { err -> { Text(err) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("revision_task_title_input")
                )
                CmaDropdownField(
                    label = "Paper / Subject (Optional)",
                    selectedValue = subjectInput,
                    options = subjects,
                    onSelected = { subjectInput = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = titleInput.trim()
                    if (cleanTitle.isEmpty()) {
                        titleError = "Enter a task description."
                    } else {
                        val cleanSubject = if (subjectInput == "General") "" else subjectInput
                        onConfirm(cleanTitle, cleanSubject)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandMetallicGold,
                    contentColor = BrandDarkTeal
                ),
                modifier = Modifier.testTag("confirm_revision_task_button")
            ) {
                Text(if (existingTask == null) "Add Task" else "Save Changes", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BrandEmeraldTeal)
            }
        }
    )
}
