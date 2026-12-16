package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.master.ChapterMaster
import com.example.data.model.NotificationPreferences
import com.example.data.model.UiState
import com.example.notifications.StudyReminderNotifier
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
import com.example.ui.theme.BrandPureWhite
import com.example.ui.theme.BrandRedSoft
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.BrandTextPrimary
import com.example.ui.theme.BrandTextSecondary
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.ActiveExamSelectionSummary
import com.example.ui.viewmodel.CmaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProfileSheet(
    displayName: String?,
    email: String?,
    activeExam: ActiveExamSelectionSummary,
    onChangeExamAttempt: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BrandDarkTeal,
        contentColor = BrandPureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = RoundedCornerShape(14.dp), color = BrandEmeraldTeal) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = BrandMetallicGold,
                        modifier = Modifier.padding(12.dp).size(28.dp)
                    )
                }
                Column {
                    Text(
                        text = displayName?.takeIf { it.isNotBlank() } ?: "CMA Aspirant",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BrandPureWhite
                    )
                    if (!email.isNullOrBlank()) {
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandWarmOffWhite.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandEmeraldTeal,
                border = BorderStroke(1.dp, BrandMetallicGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("ACTIVE ICMAI PROFILE", style = MaterialTheme.typography.labelSmall, color = BrandBrightGold)
                    Text("Course: ${activeExam.examLevel}", style = MaterialTheme.typography.bodyMedium, color = BrandPureWhite)
                    Text("Applicable Group: ${activeExam.selectedGroup}", style = MaterialTheme.typography.bodyMedium, color = BrandPureWhite)
                    Text("Upcoming Attempt: ${activeExam.examTitle}", style = MaterialTheme.typography.bodyMedium, color = BrandBrightGold)
                    Text("Account Privacy: Private owner-scoped cloud profile", style = MaterialTheme.typography.labelSmall, color = BrandWarmOffWhite.copy(alpha = 0.78f))
                }
            }

            CmaGoldButton(
                text = "UPDATE EXAM ATTEMPT SELECTION",
                onClick = {
                    onDismiss()
                    onChangeExamAttempt()
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
fun NotificationPreferencesScreen(
    viewModel: CmaViewModel,
    onBack: () -> Unit
) {
    val savedPrefs by viewModel.notificationPrefsState.collectAsStateWithLifecycle()
    var localPrefs by remember(savedPrefs) { mutableStateOf(savedPrefs) }
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(StudyReminderNotifier.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
    }

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "Notification Preferences",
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
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CmaScreenBanner(
                    eyebrow = "ALERT CONTROLS",
                    title = "Notification Preferences",
                    subtitle = "Choose which study alerts appear in your app bell and local reminders. Reminders trigger at most once per category per day."
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
                    SectionCard(borderColor = BrandMetallicGold) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = BrandEmeraldTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Android Notification Permission Needed",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Grant notification permission to receive device-level reminders for the categories you keep enabled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandTextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        CmaGoldButton(
                            text = "ALLOW DEVICE NOTIFICATIONS",
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                SectionCard {
                    EyebrowLabel("OPT-IN REMINDER CATEGORIES")
                    Spacer(modifier = Modifier.height(10.dp))
                    PreferenceToggleRow(
                        title = "Exam countdown and reminders",
                        subtitle = "Upcoming session milestones based on your selected exam date",
                        checked = localPrefs.examCountdownReminders,
                        onCheckedChange = {
                            localPrefs = localPrefs.copy(examCountdownReminders = it)
                            viewModel.saveNotificationPreferences(localPrefs)
                        },
                        testTag = "notif_switch_countdown"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    PreferenceToggleRow(
                        title = "Bookmarked question revision",
                        subtitle = "Periodic reminder to revisit your saved bookmarks",
                        checked = localPrefs.bookmarkedQuestionRevision,
                        onCheckedChange = {
                            localPrefs = localPrefs.copy(bookmarkedQuestionRevision = it)
                            viewModel.saveNotificationPreferences(localPrefs)
                        },
                        testTag = "notif_switch_bookmarks"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    PreferenceToggleRow(
                        title = "Wrong answer revision",
                        subtitle = "Alerts when missed MCQs await reattempt",
                        checked = localPrefs.wrongAnswerRevision,
                        onCheckedChange = {
                            localPrefs = localPrefs.copy(wrongAnswerRevision = it)
                            viewModel.saveNotificationPreferences(localPrefs)
                        },
                        testTag = "notif_switch_wrong"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    PreferenceToggleRow(
                        title = "Weak subject/chapter alerts",
                        subtitle = "Flags subjects or chapters averaging below 60% or repeated mistakes",
                        checked = localPrefs.weakSubjectChapterAlerts,
                        onCheckedChange = {
                            localPrefs = localPrefs.copy(weakSubjectChapterAlerts = it)
                            viewModel.saveNotificationPreferences(localPrefs)
                        },
                        testTag = "notif_switch_weak"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    PreferenceToggleRow(
                        title = "Daily study reminders",
                        subtitle = "Gentle daily nudge when you haven't practiced yet today",
                        checked = localPrefs.dailyStudyReminders,
                        onCheckedChange = {
                            localPrefs = localPrefs.copy(dailyStudyReminders = it)
                            viewModel.saveNotificationPreferences(localPrefs)
                        },
                        testTag = "notif_switch_daily"
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = BrandTextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = BrandDarkTeal,
                checkedTrackColor = BrandMetallicGold
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun WrongAnswersScreen(
    viewModel: CmaViewModel,
    onOpenMcqSubject: (groupKey: String, subject: String) -> Unit,
    onBack: () -> Unit
) {
    val wrongUi by viewModel.wrongQuestionsState.collectAsStateWithLifecycle()
    val wrongList = (wrongUi as? UiState.Success)?.data.orEmpty()
    val subjects = remember(wrongList) {
        listOf("All") + wrongList.map { it.subject }.filter { it.isNotBlank() }.distinct().sorted()
    }
    var selectedSubject by remember { mutableStateOf("All") }
    val filtered = remember(wrongList, selectedSubject) {
        if (selectedSubject == "All") wrongList else wrongList.filter { it.subject == selectedSubject }
    }

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "Wrong Answers Review",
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CmaScreenBanner(
                        eyebrow = "MISTAKE REVISION QUEUE",
                        title = "Wrong Answers (${wrongList.size})",
                        subtitle = "Reattempt missed MCQs by subject or clear questions once mastered.",
                        badgeText = "${wrongList.size} ITEMS"
                    )
                }

                if (wrongList.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            subjects.forEach { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = subj },
                                    label = { Text(if (subj == "All") "All Subjects" else ChapterMaster.formatPaperLabel(subj)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandMetallicGold,
                                        selectedLabelColor = BrandDarkTeal
                                    )
                                )
                            }
                        }
                    }

                    items(filtered, key = { it.id.ifBlank { it.questionKey } }) { item ->
                        val gKey = ChapterMaster.groups.firstOrNull { g ->
                            ChapterMaster.subjectsForGroupKey(g.key).contains(item.subject)
                        }?.key ?: "final3"
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${ChapterMaster.formatPaperLabel(item.subject)} · Q${item.questionNo.ifBlank { "?" }}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandEmeraldTeal
                                    )
                                    Text(
                                        text = item.chapter.ifBlank { "General Chapter" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandTextSecondary
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteWrongQuestion(item.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Mark mastered and remove",
                                        tint = BrandTextSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { onOpenMcqSubject(gKey, item.subject) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reattempt Missed Questions")
                            }
                        }
                    }
                } else {
                    item {
                        SectionCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "No wrong answers in your review queue.",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Any MCQs answered incorrectly during Practice or Mock Tests are recorded here automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HelpSupportScreen(
    onOpenExamHistory: () -> Unit,
    onOpenAnswerKeys: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "Help & Support",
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
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CmaScreenBanner(
                    eyebrow = "STUDENT GUIDE & FAQ",
                    title = "Help & Support",
                    subtitle = "Answers on Exam History, verified ICMAI papers, private records, and notifications."
                )

                HelpTopicCard(
                    title = "Verified PYQs & Answer Keys",
                    body = "Paper 16 – Strategic Cost Management currently includes 15 verified PYQ MCQs for June 2024 and verified Section A Answer Keys from December 2023 to June 2026. Note: June 2026 currently has its verified answer key only (question paper pending upload)."
                )
                HelpTopicCard(
                    title = "Permanent Exam History & ICMAI Logs",
                    body = "Every practice test, mock exam, and subjective session is appended permanently to Exam History with question-by-question review. Official ICMAI exam results can be manually logged and carry an Official ICMAI Result badge."
                )
                HelpTopicCard(
                    title = "Private Account & Sync",
                    body = "Your profile, exam attempt selection, bookmarks, wrong answers, exam history, and ICMAI exam records are stored strictly under your private Google Sign-In account."
                )
                HelpTopicCard(
                    title = "Support Contact",
                    body = "Need assistance with syllabus papers or reporting a question issue? Contact the CMA Zone team at rohvex1@gmail.com."
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenExamHistory,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Exam History")
                    }
                    OutlinedButton(
                        onClick = onOpenAnswerKeys,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Answer Keys")
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpTopicCard(title: String, body: String) {
    SectionCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BrandEmeraldTeal
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = BrandTextSecondary
        )
    }
}

@Composable
fun SettingsScreen(
    viewModel: CmaViewModel,
    onOpenExamPlanner: () -> Unit,
    onOpenNotificationPreferences: () -> Unit,
    onBack: () -> Unit,
    onOpenExamAttemptSelection: () -> Unit = {}
) {
    val prefs by viewModel.preferencesState.collectAsStateWithLifecycle()
    val activeExam by viewModel.activeExamSelectionState.collectAsStateWithLifecycle()
    var order by remember(prefs.defaultQuestionOrder) { mutableStateOf(prefs.defaultQuestionOrder) }
    var count by remember(prefs.defaultMcqCount) { mutableIntStateOf(prefs.defaultMcqCount) }

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "App Settings",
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
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CmaScreenBanner(
                    eyebrow = "PREFERENCES & TOOLS",
                    title = "Settings",
                    subtitle = "Configure your CMA course & groups, default MCQ round options, study planner shortcuts, and notifications."
                )

                SectionCard {
                    EyebrowLabel("ACTIVE COURSE & EXAM SELECTION")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${activeExam.examLevel} · ${activeExam.selectedGroup}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BrandEmeraldTeal
                    )
                    Text(
                        text = "Exam Session: ${activeExam.examTitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CmaGoldButton(
                        text = "CHANGE COURSE, GROUP(S) & SESSION",
                        onClick = onOpenExamAttemptSelection,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                SectionCard {
                    EyebrowLabel("DEFAULT MCQ PRACTICE SETTINGS")
                    Spacer(modifier = Modifier.height(10.dp))
                    CmaDropdownField(
                        label = "Default Question Order",
                        selectedValue = order,
                        options = listOf("random" to "Random", "same" to "Same Order"),
                        onSelected = {
                            order = it
                            viewModel.savePracticeDefaults(it, count)
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Default Questions / Round",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilledTonalIconButton(
                                onClick = {
                                    count = (count - 5).coerceAtLeast(5)
                                    viewModel.savePracticeDefaults(order, count)
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = BrandEmeraldTeal,
                                    contentColor = BrandBrightGold
                                )
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease default count")
                            }
                            Text(
                                text = "$count",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandEmeraldTeal,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            FilledTonalIconButton(
                                onClick = {
                                    count = (count + 5).coerceAtMost(100)
                                    viewModel.savePracticeDefaults(order, count)
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = BrandEmeraldTeal,
                                    contentColor = BrandBrightGold
                                )
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase default count")
                            }
                        }
                    }
                }

                SectionCard {
                    EyebrowLabel("CONNECTED WORKSPACES")
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenExamPlanner,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Detailed Exam Planner & Checklist")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenNotificationPreferences,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Manage Notification Categories")
                    }
                }
            }
        }
    }
}
