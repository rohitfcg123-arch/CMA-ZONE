package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.master.ChapterMaster
import com.example.ui.components.CmaDropdownField
import com.example.ui.components.CmaGoldButton
import com.example.ui.components.CmaScreenBanner
import com.example.ui.components.CmaTopBar
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.SectionCard
import com.example.ui.theme.BrandBrightGold
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandRedSoft
import com.example.ui.theme.BrandTextPrimary
import com.example.ui.theme.BrandTextSecondary
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.viewmodel.CmaViewModel
import com.example.ui.viewmodel.PlannerSaveState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamAttemptSelectionScreen(
    viewModel: CmaViewModel,
    onBack: () -> Unit,
    isOnboarding: Boolean = false
) {
    val activeExam by viewModel.activeExamSelectionState.collectAsStateWithLifecycle()
    val saveState by viewModel.examSelectionSaveState.collectAsStateWithLifecycle()

    var selectedLevel by remember { mutableStateOf(activeExam.examLevel) }
    var selectedSession by remember { mutableStateOf(activeExam.examSession) }
    var selectedYear by remember { mutableIntStateOf(activeExam.examYear) }
    var selectedGroupKeys by remember { mutableStateOf(activeExam.selectedGroupKeys) }
    var initializedFromProfile by remember { mutableStateOf(false) }

    LaunchedEffect(activeExam) {
        if (!initializedFromProfile) {
            selectedLevel = activeExam.examLevel
            selectedSession = activeExam.examSession
            selectedYear = activeExam.examYear
            selectedGroupKeys = activeExam.selectedGroupKeys
            initializedFromProfile = true
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.clearExamSelectionSaveState() }
    }

    val sanitizedGroupKeys = remember(selectedLevel, selectedGroupKeys) {
        ChapterMaster.sanitizeGroupKeysForCourse(selectedLevel, selectedGroupKeys)
    }
    val selectedGroupLabel = remember(selectedLevel, sanitizedGroupKeys) {
        ChapterMaster.formatSelectedGroupsLabel(selectedLevel, sanitizedGroupKeys)
    }
    val selectedPaperCount = remember(sanitizedGroupKeys) {
        ChapterMaster.uniquePaperCountForGroupKeys(sanitizedGroupKeys)
    }

    val yearOptions = remember(selectedYear) {
        (listOf(2025, 2026, 2027, 2028, 2029, selectedYear).distinct().sorted())
            .map { it.toString() to it.toString() }
    }

    val previewTitle = remember(selectedLevel, selectedSession, selectedYear) {
        ChapterMaster.formatSessionTitle(selectedLevel, selectedSession, selectedYear)
    }
    val previewDateIso = remember(selectedLevel, selectedSession, selectedYear) {
        ChapterMaster.computeExamDateIso(selectedSession, selectedYear, selectedLevel)
    }
    val (previewDays, previewDateFormatted) = remember(previewDateIso) {
        computeExamCountdown(previewDateIso)
    }

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = if (isOnboarding) "Course & Exam Setup" else "Exam Attempt Selection",
                onBack = if (isOnboarding) null else onBack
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
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CmaScreenBanner(
                    eyebrow = if (isOnboarding) "WELCOME TO CMA ZONE" else "UPCOMING ICMAI EXAMINATION",
                    title = if (isOnboarding) "Set Up Your CMA Course & Attempt" else "Select Target Exam Attempt",
                    subtitle = if (isOnboarding) {
                        "Choose your CMA course, applicable group(s), and upcoming exam session so your dashboard shows accurate papers and questions."
                    } else {
                        "Saved to your private student profile and synced automatically with your Home Screen countdown and dashboard statistics."
                    },
                    badgeText = previewTitle.uppercase()
                )

                SectionCard {
                    EyebrowLabel("1. COURSE LEVEL")
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChapterMaster.allCourses.forEach { level ->
                            FilterChip(
                                selected = selectedLevel == level,
                                onClick = {
                                    selectedLevel = level
                                    selectedGroupKeys = ChapterMaster.sanitizeGroupKeysForCourse(level, emptyList())
                                    viewModel.clearExamSelectionSaveState()
                                },
                                label = { Text(level) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandMetallicGold,
                                    selectedLabelColor = BrandDarkTeal
                                ),
                                modifier = Modifier.testTag("attempt_level_${level.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    EyebrowLabel("2. APPLICABLE GROUP(S)")
                    Spacer(modifier = Modifier.height(8.dp))
                    if (selectedLevel == ChapterMaster.COURSE_FOUNDATION) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandWarmOffWhite,
                            border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Foundation Course — No Group Selection Required",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandEmeraldTeal
                                )
                                Text(
                                    text = "Includes all 4 Foundation papers (Papers 1–4).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandTextSecondary
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Select one or both groups you are preparing for:",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandTextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ChapterMaster.availableGroupKeysForCourse(selectedLevel).forEach { key ->
                                val groupMeta = ChapterMaster.groups.first { it.key == key }
                                val isChecked = key in sanitizedGroupKeys
                                val paperCount = ChapterMaster.uniquePaperCountForGroupKeys(listOf(key))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isChecked) BrandWarmOffWhite else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = if (isChecked) 1.5.dp else 1.dp,
                                        color = if (isChecked) BrandEmeraldTeal else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (isChecked) {
                                                if (sanitizedGroupKeys.size > 1) {
                                                    selectedGroupKeys = sanitizedGroupKeys.filterNot { it == key }
                                                }
                                            } else {
                                                selectedGroupKeys = ChapterMaster.sanitizeGroupKeysForCourse(
                                                    selectedLevel,
                                                    sanitizedGroupKeys + key
                                                )
                                            }
                                            viewModel.clearExamSelectionSaveState()
                                        }
                                        .testTag("attempt_group_$key")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = groupMeta.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandTextPrimary
                                            )
                                            Text(
                                                text = "$paperCount Official ICMAI Papers",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = BrandTextSecondary
                                            )
                                        }
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { wantChecked ->
                                                if (wantChecked) {
                                                    selectedGroupKeys = ChapterMaster.sanitizeGroupKeysForCourse(
                                                        selectedLevel,
                                                        sanitizedGroupKeys + key
                                                    )
                                                } else if (sanitizedGroupKeys.size > 1) {
                                                    selectedGroupKeys = sanitizedGroupKeys.filterNot { it == key }
                                                }
                                                viewModel.clearExamSelectionSaveState()
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = BrandEmeraldTeal,
                                                checkmarkColor = BrandBrightGold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    EyebrowLabel("3. EXAMINATION SESSION")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("June", "December").forEach { session ->
                            FilterChip(
                                selected = selectedSession.equals(session, ignoreCase = true),
                                onClick = {
                                    selectedSession = session
                                    viewModel.clearExamSelectionSaveState()
                                },
                                label = {
                                    Text(
                                        text = "$session Term",
                                        fontWeight = if (selectedSession == session) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandMetallicGold,
                                    selectedLabelColor = BrandDarkTeal
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("attempt_session_${session.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    CmaDropdownField(
                        label = "4. Examination Year",
                        selectedValue = selectedYear.toString(),
                        options = yearOptions,
                        onSelected = {
                            selectedYear = it.toIntOrNull() ?: 2026
                            viewModel.clearExamSelectionSaveState()
                        },
                        testTag = "attempt_year_dropdown"
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandDarkTeal,
                    border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "DASHBOARD & COUNTDOWN PREVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandBrightGold
                        )
                        Text(
                            text = "$previewTitle · $selectedGroupLabel ($selectedPaperCount Papers)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BrandWarmOffWhite
                        )
                        Text(
                            text = "Target Date: $previewDateFormatted · D – $previewDays Days",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandMetallicGold
                        )
                    }
                }

                when (val s = saveState) {
                    is PlannerSaveState.Success -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandGreenSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = s.message,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = BrandGreen,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    is PlannerSaveState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandRedSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = s.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandRed,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    else -> Unit
                }

                CmaGoldButton(
                    text = when {
                        saveState is PlannerSaveState.Saving -> "SAVING..."
                        isOnboarding -> "CONTINUE TO DASHBOARD"
                        else -> "SAVE EXAM ATTEMPT"
                    },
                    onClick = {
                        viewModel.saveExamAttemptSelection(
                            examLevel = selectedLevel,
                            examSession = selectedSession,
                            examYear = selectedYear,
                            selectedGroup = selectedGroupLabel,
                            selectedGroupKeys = sanitizedGroupKeys
                        )
                    },
                    enabled = saveState !is PlannerSaveState.Saving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_exam_attempt_selection_button")
                )
            }
        }
    }
}
