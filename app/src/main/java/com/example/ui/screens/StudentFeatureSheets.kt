package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentNote
import com.example.data.local.StudentPreferencesSnapshot
import com.example.data.local.StudyPlanTask
import com.example.data.master.ChapterMaster
import com.example.data.model.CataloguePaper
import com.example.data.model.NotificationPreferences
import com.example.data.model.PracticeQuestion
import com.example.data.model.QuestionBookmark
import com.example.ui.components.CmaDropdownField
import com.example.ui.components.CmaGoldButton
import com.example.ui.theme.BrandBrightGold
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandPureWhite
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.BrandTextPrimary
import com.example.ui.theme.BrandTextSecondary
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GroupSelectorSheet(
    currentCourse: String,
    currentGroupKeys: List<String>,
    onSaveSelection: (course: String, groupKeys: List<String>) -> Unit,
    onOpenFullExamSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCourse by remember(currentCourse) { mutableStateOf(currentCourse) }
    var selectedKeys by remember(currentCourse, currentGroupKeys) {
        mutableStateOf(ChapterMaster.sanitizeGroupKeysForCourse(currentCourse, currentGroupKeys))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BrandDarkTeal,
        contentColor = BrandPureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Course & Group Selection",
                style = MaterialTheme.typography.titleLarge,
                color = BrandBrightGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Your dashboard statistics, papers, question counts, and syllabus progress adapt automatically to your selection.",
                style = MaterialTheme.typography.bodySmall,
                color = BrandWarmOffWhite.copy(alpha = 0.82f)
            )

            Text(
                text = "1. Select Course",
                style = MaterialTheme.typography.labelLarge,
                color = BrandBrightGold,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChapterMaster.allCourses.forEach { course ->
                    val isSelected = selectedCourse == course
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedCourse = course
                            selectedKeys = ChapterMaster.sanitizeGroupKeysForCourse(
                                course,
                                if (course == currentCourse) currentGroupKeys else emptyList()
                            )
                        },
                        label = {
                            Text(
                                text = course,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandMetallicGold,
                            selectedLabelColor = BrandDarkTeal,
                            labelColor = BrandPureWhite
                        ),
                        modifier = Modifier.testTag("sheet_course_${course.lowercase().replace(" ", "_")}")
                    )
                }
            }

            if (selectedCourse == ChapterMaster.COURSE_FOUNDATION) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandEmeraldTeal,
                    border = BorderStroke(1.2.dp, BrandMetallicGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "CMA Foundation — No Group Selection",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrandBrightGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Foundation has 4 unified papers (Papers 1–4) with no separate groups.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandWarmOffWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            } else {
                Text(
                    text = "2. Select Applicable Group(s) (tap one or both)",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandBrightGold,
                    fontWeight = FontWeight.Bold
                )
                ChapterMaster.availableGroupKeysForCourse(selectedCourse).forEach { key ->
                    val groupMeta = ChapterMaster.groups.first { it.key == key }
                    val isChecked = key in selectedKeys
                    val paperCount = ChapterMaster.uniquePaperCountForGroupKeys(listOf(key))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isChecked) BrandEmeraldTeal else BrandDarkTeal,
                        border = BorderStroke(
                            width = if (isChecked) 1.5.dp else 1.dp,
                            color = if (isChecked) BrandMetallicGold else BrandWarmOffWhite.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (isChecked) {
                                    if (selectedKeys.size > 1) {
                                        selectedKeys = selectedKeys.filterNot { it == key }
                                    }
                                } else {
                                    selectedKeys = ChapterMaster.sanitizeGroupKeysForCourse(
                                        selectedCourse,
                                        selectedKeys + key
                                    )
                                }
                            }
                            .testTag("group_option_$key")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = groupMeta.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isChecked) BrandBrightGold else BrandPureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$paperCount Official ICMAI Papers",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandWarmOffWhite.copy(alpha = 0.78f)
                                )
                            }
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { wantChecked ->
                                    if (wantChecked) {
                                        selectedKeys = ChapterMaster.sanitizeGroupKeysForCourse(
                                            selectedCourse,
                                            selectedKeys + key
                                        )
                                    } else if (selectedKeys.size > 1) {
                                        selectedKeys = selectedKeys.filterNot { it == key }
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = BrandMetallicGold,
                                    checkmarkColor = BrandDarkTeal,
                                    uncheckedColor = BrandWarmOffWhite
                                )
                            )
                        }
                    }
                }
            }

            val previewLabel = ChapterMaster.formatSelectedGroupsLabel(selectedCourse, selectedKeys)
            val previewPapers = ChapterMaster.uniquePaperCountForGroupKeys(selectedKeys)
            Text(
                text = "Active Scope: $selectedCourse · $previewLabel ($previewPapers Papers)",
                style = MaterialTheme.typography.bodySmall,
                color = BrandMetallicGold,
                fontWeight = FontWeight.SemiBold
            )

            CmaGoldButton(
                text = "SAVE COURSE & GROUP SELECTION",
                onClick = {
                    onSaveSelection(selectedCourse, selectedKeys)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_group_selector_sheet_button")
            )

            TextButton(
                onClick = onOpenFullExamSettings,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "Also change Exam Session & Year →",
                    color = BrandBrightGold,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchCatalogueSheet(
    allQuestions: List<PracticeQuestion>,
    onSelectPaper: (CataloguePaper) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val matchingPapers = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) ChapterMaster.cataloguePapers
        else ChapterMaster.cataloguePapers.filter {
            it.subjectName.lowercase().contains(q) ||
                it.paperNumber.lowercase().contains(q) ||
                it.levelLabel.lowercase().contains(q)
        }
    }

    val matchingQuestionsCount = remember(query, allQuestions) {
        val q = query.trim().lowercase()
        if (q.length < 2) 0
        else allQuestions.count {
            it.questionText.lowercase().contains(q) ||
                it.chapter.lowercase().contains(q) ||
                it.subject.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BrandPureWhite,
        contentColor = BrandTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .padding(horizontal = 18.dp)
        ) {
            Text(
                text = "Search Papers, Chapters & Questions",
                style = MaterialTheme.typography.titleLarge,
                color = BrandEmeraldTeal,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search paper name, SCM, Law, GST...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandEmeraldTeal,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
            if (query.trim().length >= 2) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$matchingPapers matching paper(s) · $matchingQuestionsCount question(s) in bank".replace(
                        "$matchingPapers",
                        "${matchingPapers.size}"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandTextSecondary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(matchingPapers) { paper ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandWarmOffWhite,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectPaper(paper)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(8.dp), color = BrandEmeraldTeal) {
                                Text(
                                    text = paper.paperNumber.replace("Paper ", "P"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = BrandBrightGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = paper.levelLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandEmeraldTeal
                                )
                                Text(
                                    text = paper.subjectName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open paper",
                                tint = BrandEmeraldTeal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    wrongCount: Int,
    bookmarkCount: Int,
    daysToExam: Long,
    onOpenWrongPractice: () -> Unit,
    onOpenAnswerKeys: () -> Unit,
    onDismiss: () -> Unit,
    notificationPrefs: NotificationPreferences = NotificationPreferences(),
    weakTopics: List<String> = emptyList(),
    practicedToday: Boolean = false,
    onOpenNotificationPreferences: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hasAnyAlert = notificationPrefs.examCountdownReminders ||
        (notificationPrefs.wrongAnswerRevision && wrongCount > 0) ||
        (notificationPrefs.weakSubjectChapterAlerts && weakTopics.isNotEmpty()) ||
        (notificationPrefs.bookmarkedQuestionRevision && bookmarkCount > 0) ||
        (notificationPrefs.dailyStudyReminders && !practicedToday)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BrandPureWhite,
        contentColor = BrandTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = BrandEmeraldTeal
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Study Alerts & Updates",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrandEmeraldTeal,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (onOpenNotificationPreferences != null) {
                    TextButton(
                        onClick = {
                            onDismiss()
                            onOpenNotificationPreferences()
                        }
                    ) {
                        Text("Preferences")
                    }
                }
            }

            if (notificationPrefs.examCountdownReminders) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandWarmOffWhite,
                    border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (daysToExam >= 0) "Exam Countdown: $daysToExam Days Left" else "Exam Target Reached",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandEmeraldTeal
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Based on your selected upcoming ICMAI exam attempt.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandTextSecondary
                        )
                    }
                }
            }

            if (notificationPrefs.wrongAnswerRevision && wrongCount > 0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandTealSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onDismiss()
                            onOpenWrongPractice()
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "$wrongCount Wrong Question(s) Need Revision",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandDarkTeal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tap to review missed MCQs and clear them from your queue.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandTextSecondary
                        )
                    }
                }
            }

            if (notificationPrefs.weakSubjectChapterAlerts && weakTopics.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandWarmOffWhite,
                    border = BorderStroke(1.dp, BrandEmeraldTeal.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Weak Subject / Chapter Alert",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandEmeraldTeal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Focus recommended: ${weakTopics.take(3).joinToString(" · ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandTextSecondary
                        )
                    }
                }
            }

            if (notificationPrefs.bookmarkedQuestionRevision && bookmarkCount > 0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandWarmOffWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onDismiss()
                            onOpenAnswerKeys()
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "$bookmarkCount Bookmarked Question(s) Ready",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandEmeraldTeal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Revisit your saved bookmarks or verify Paper 16 Answer Keys.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandTextSecondary
                        )
                    }
                }
            }

            if (notificationPrefs.dailyStudyReminders && !practicedToday) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandWarmOffWhite,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Daily Study Reminder",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandEmeraldTeal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Complete one MCQ round or subjective check today to build consistency.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandTextSecondary
                        )
                    }
                }
            }

            if (!hasAnyAlert) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandWarmOffWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No active alerts right now. Manage which reminders you receive inside More → Notification Preferences.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandTextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExamPlannerSheet(
    prefs: StudentPreferencesSnapshot,
    onSaveExamTarget: (title: String, dateIso: String) -> Unit,
    onAddTask: (title: String, subject: String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var titleInput by remember(prefs.targetExamTitle) { mutableStateOf(prefs.targetExamTitle) }
    var dateInput by remember(prefs.targetExamDateIso) { mutableStateOf(prefs.targetExamDateIso) }
    var dateError by remember { mutableStateOf<String?>(null) }

    var newTaskTitle by remember { mutableStateOf("") }
    val subjects = remember(prefs.selectedGroupKey) {
        ChapterMaster.subjectsForGroupKey(prefs.selectedGroupKey).ifEmpty {
            listOf("Strategic Cost Management")
        }
    }
    var selectedTaskSubject by remember(subjects) { mutableStateOf(subjects.first()) }

    val presets = remember {
        listOf(
            "CMA Final – Dec 2026" to "2026-12-25",
            "CMA Final – June 2027" to "2027-06-11",
            "CMA Inter – Dec 2026" to "2026-12-25",
            "CMA Foundation – Dec 2026" to "2026-12-20"
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BrandPureWhite,
        contentColor = BrandTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Exam Planner & Target Attempt",
                style = MaterialTheme.typography.titleLarge,
                color = BrandEmeraldTeal,
                fontWeight = FontWeight.Bold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { (label, iso) ->
                    FilterChip(
                        selected = titleInput == label && dateInput == iso,
                        onClick = {
                            titleInput = label
                            dateInput = iso
                            dateError = null
                        },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandMetallicGold,
                            selectedLabelColor = BrandDarkTeal
                        )
                    )
                }
            }

            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = { Text("Target Exam Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = dateInput,
                onValueChange = {
                    dateInput = it
                    dateError = null
                },
                label = { Text("Exam Date (YYYY-MM-DD)") },
                singleLine = true,
                isError = dateError != null,
                supportingText = dateError?.let { err -> { Text(err) } },
                modifier = Modifier.fillMaxWidth()
            )
            CmaGoldButton(
                text = "Save Exam Target",
                onClick = {
                    val parsed = runCatching { LocalDate.parse(dateInput.trim()) }.getOrNull()
                    if (parsed == null) {
                        dateError = "Use YYYY-MM-DD format, e.g. 2026-12-25"
                    } else {
                        onSaveExamTarget(titleInput, parsed.toString())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            Text(
                text = "Daily Revision Checklist",
                style = MaterialTheme.typography.titleMedium,
                color = BrandEmeraldTeal,
                fontWeight = FontWeight.Bold
            )
            CmaDropdownField(
                label = "Subject",
                selectedValue = selectedTaskSubject,
                options = subjects.map { it to it },
                onSelected = { selectedTaskSubject = it }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    placeholder = { Text("e.g. Revise Standard Costing MCQs") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            onAddTask(newTaskTitle, selectedTaskSubject)
                            newTaskTitle = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandEmeraldTeal,
                        contentColor = BrandBrightGold
                    ),
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add study task")
                }
            }

            if (prefs.plannerTasks.isEmpty()) {
                Text(
                    text = "No planner tasks yet. Add your chapter goals above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandTextSecondary
                )
            } else {
                prefs.plannerTasks.forEach { task ->
                    PlannerTaskRow(
                        task = task,
                        onToggle = { onToggleTask(task.id) },
                        onDelete = { onDeleteTask(task.id) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PlannerTaskRow(
    task: StudyPlanTask,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = BrandWarmOffWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = BrandEmeraldTeal)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isCompleted) BrandTextSecondary else BrandTextPrimary
                )
                Text(
                    text = task.subject,
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandEmeraldTeal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete task",
                    tint = BrandTextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksSheet(
    bookmarks: List<QuestionBookmark>,
    onPracticeSubject: (groupKey: String, subject: String) -> Unit,
    onRemoveBookmark: (QuestionBookmark) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BrandPureWhite,
        contentColor = BrandTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bookmark, contentDescription = null, tint = BrandEmeraldTeal)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Saved Bookmarks (${bookmarks.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = BrandEmeraldTeal,
                    fontWeight = FontWeight.Bold
                )
            }

            if (bookmarks.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandWarmOffWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No bookmarked questions yet. Tap the bookmark icon during any MCQ round to save important questions for quick revision.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandTextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(bookmarks, key = { it.id.ifBlank { it.questionKey } }) { bm ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandWarmOffWhite,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val groupKey = ChapterMaster.groups.firstOrNull { g ->
                                            ChapterMaster.subjectsForGroupKey(g.key).contains(bm.subject)
                                        }?.key ?: "final3"
                                        onDismiss()
                                        onPracticeSubject(groupKey, bm.subject)
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${bm.subject} · ${bm.questionNo.ifBlank { "Saved" }}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = BrandEmeraldTeal,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = bm.chapter,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandTextSecondary
                                    )
                                }
                                IconButton(onClick = { onRemoveBookmark(bm) }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Remove bookmark",
                                        tint = BrandTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyNotesSheet(
    notes: List<StudentNote>,
    selectedGroupKey: String,
    onSaveNote: (id: String?, title: String, subject: String, body: String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val subjects = remember(selectedGroupKey) {
        ChapterMaster.subjectsForGroupKey(selectedGroupKey).ifEmpty {
            listOf("Strategic Cost Management")
        }
    }
    var editingNoteId by remember { mutableStateOf<String?>(null) }
    var noteTitle by remember { mutableStateOf("") }
    var noteSubject by remember(subjects) { mutableStateOf(subjects.first()) }
    var noteBody by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(notes.isEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BrandPureWhite,
        contentColor = BrandTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Study Notes (${notes.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = BrandEmeraldTeal,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = {
                        editingNoteId = null
                        noteTitle = ""
                        noteBody = ""
                        showEditor = !showEditor
                    }
                ) {
                    Text(if (showEditor) "Hide Editor" else "+ New Note")
                }
            }

            if (showEditor) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandWarmOffWhite,
                    border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CmaDropdownField(
                            label = "Subject",
                            selectedValue = noteSubject,
                            options = subjects.map { it to it },
                            onSelected = { noteSubject = it }
                        )
                        OutlinedTextField(
                            value = noteTitle,
                            onValueChange = { noteTitle = it },
                            label = { Text("Note Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = noteBody,
                            onValueChange = { noteBody = it },
                            label = { Text("Key Formulae, Sections or Summary") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth()
                        )
                        CmaGoldButton(
                            text = if (editingNoteId != null) "Update Note" else "Save Note",
                            onClick = {
                                onSaveNote(editingNoteId, noteTitle, noteSubject, noteBody)
                                editingNoteId = null
                                noteTitle = ""
                                noteBody = ""
                                showEditor = false
                            },
                            enabled = noteTitle.isNotBlank() || noteBody.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (notes.isEmpty() && !showEditor) {
                Text(
                    text = "No saved notes yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrandTextSecondary
                )
            } else {
                notes.forEach { note ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BrandWarmOffWhite,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = note.subject,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandEmeraldTeal
                                    )
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingNoteId = note.id
                                            noteTitle = note.title
                                            noteSubject = note.subject
                                            noteBody = note.body
                                            showEditor = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit note")
                                    }
                                    IconButton(onClick = { onDeleteNote(note.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete note")
                                    }
                                }
                            }
                            if (note.body.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = note.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandTextSecondary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
fun StudyTimerDialog(
    onDismiss: () -> Unit
) {
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (remainingSeconds == 0 && isRunning) {
            isRunning = false
        }
    }

    val totalSeconds = (selectedMinutes * 60).coerceAtLeast(1)
    val progress = remainingSeconds.toFloat() / totalSeconds.toFloat()
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BrandDarkTeal,
        titleContentColor = BrandBrightGold,
        textContentColor = BrandPureWhite,
        title = {
            Text(
                text = "CMA Focus Study Timer",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15 to "15m", 25 to "25m", 50 to "50m").forEach { (m, label) ->
                        FilterChip(
                            selected = selectedMinutes == m,
                            onClick = {
                                isRunning = false
                                selectedMinutes = m
                                remainingSeconds = m * 60
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandMetallicGold,
                                selectedLabelColor = BrandDarkTeal,
                                labelColor = BrandWarmOffWhite
                            )
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(164.dp)
                ) {
                    Canvas(modifier = Modifier.size(154.dp)) {
                        val strokeWidth = 10.dp.toPx()
                        drawArc(
                            color = BrandEmeraldTeal,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = BrandMetallicGold,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "%02d:%02d".format(mins, secs),
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandPureWhite
                        )
                        Text(
                            text = if (isRunning) "FOCUSING" else if (remainingSeconds == 0) "COMPLETE" else "PAUSED",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandBrightGold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandMetallicGold,
                            contentColor = BrandDarkTeal
                        )
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isRunning) "Pause" else "Start", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            remainingSeconds = selectedMinutes * 60
                        },
                        border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandBrightGold)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = BrandBrightGold, fontWeight = FontWeight.Bold)
            }
        }
    )
}

fun computeExamCountdown(dateIso: String): Pair<Long, String> {
    val parsed = runCatching { LocalDate.parse(dateIso) }.getOrNull()
        ?: LocalDate.of(2026, 12, 25)
    val days = ChronoUnit.DAYS.between(LocalDate.now(), parsed).coerceAtLeast(0L)
    val formatted = parsed.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
    return days to formatted
}
