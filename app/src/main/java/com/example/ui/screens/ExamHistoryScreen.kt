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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.master.ChapterMaster
import com.example.data.model.IcmaiExamRecord
import com.example.data.model.PracticeAttempt
import com.example.data.model.UiState
import com.example.ui.components.CmaGoldButton
import com.example.ui.components.CmaScreenBanner
import com.example.ui.components.CmaTopBar
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.SectionCard
import com.example.ui.theme.BrandBrightGold
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandGoldSoft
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
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private enum class HistoryFilterTab(val label: String) {
    ALL("All Records"),
    PRACTICE("CMA Zone Practice"),
    ICMAI("Official ICMAI Results")
}

@Composable
fun ExamHistoryScreen(
    viewModel: CmaViewModel,
    onOpenAnswerKey: (String?) -> Unit,
    onBack: () -> Unit
) {
    val attemptsUi by viewModel.attemptsState.collectAsStateWithLifecycle()
    val icmaiUi by viewModel.icmaiRecordsState.collectAsStateWithLifecycle()

    val attempts = (attemptsUi as? UiState.Success)?.data.orEmpty()
    val icmaiRecords = (icmaiUi as? UiState.Success)?.data.orEmpty()

    var selectedTab by remember { mutableStateOf(HistoryFilterTab.ALL) }
    var selectedAttempt by remember { mutableStateOf<PracticeAttempt?>(null) }
    var editingIcmaiRecord by remember { mutableStateOf<IcmaiExamRecord?>(null) }
    var showIcmaiDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CmaTopBar(
                subtitle = "Permanent Exam History",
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
                    .widthIn(max = 780.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CmaScreenBanner(
                        eyebrow = "EXAM HISTORY & OFFICIAL LOGS",
                        title = "Practice Attempts & ICMAI Results",
                        subtitle = "Every test submitted is preserved permanently without overwriting. Add your official ICMAI marks separately below.",
                        badgeText = "${attempts.size + icmaiRecords.size} TOTAL"
                    )
                }

                item {
                    CmaGoldButton(
                        text = "+ ADD OFFICIAL ICMAI EXAM RESULT",
                        onClick = {
                            editingIcmaiRecord = null
                            showIcmaiDialog = true
                        },
                        trailingIcon = {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_icmai_result_button")
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HistoryFilterTab.entries.forEach { tab ->
                            val count = when (tab) {
                                HistoryFilterTab.ALL -> attempts.size + icmaiRecords.size
                                HistoryFilterTab.PRACTICE -> attempts.size
                                HistoryFilterTab.ICMAI -> icmaiRecords.size
                            }
                            FilterChip(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                label = { Text("${tab.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandMetallicGold,
                                    selectedLabelColor = BrandDarkTeal
                                )
                            )
                        }
                    }
                }

                if (selectedTab == HistoryFilterTab.ALL || selectedTab == HistoryFilterTab.ICMAI) {
                    if (icmaiRecords.isNotEmpty()) {
                        item {
                            EyebrowLabel("OFFICIAL ICMAI EXAMINATION RECORDS")
                        }
                        items(icmaiRecords, key = { "icmai_${it.id}" }) { record ->
                            IcmaiExamRecordCard(
                                record = record,
                                onEdit = {
                                    editingIcmaiRecord = record
                                    showIcmaiDialog = true
                                },
                                onDelete = { viewModel.deleteIcmaiExamRecord(record.id) }
                            )
                        }
                    } else if (selectedTab == HistoryFilterTab.ICMAI) {
                        item {
                            SectionCard {
                                Text(
                                    text = "No official ICMAI exam records added yet.",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Use the gold button above to log your real ICMAI exam attempts, marks, exemptions, and remarks.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandTextSecondary
                                )
                            }
                        }
                    }
                }

                if (selectedTab == HistoryFilterTab.ALL || selectedTab == HistoryFilterTab.PRACTICE) {
                    item {
                        EyebrowLabel("CMA ZONE PRACTICE & MOCK ATTEMPTS")
                    }
                    if (attempts.isEmpty()) {
                        item {
                            SectionCard {
                                Text(
                                    text = "No CMA Zone practice attempts recorded yet.",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Complete an MCQ, PYQ, Subjective, or Mock Test to record your score, timing, and full answer review here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandTextSecondary
                                )
                            }
                        }
                    } else {
                        items(attempts, key = { "attempt_${it.id}" }) { attempt ->
                            PracticeHistoryCard(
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

    if (showIcmaiDialog) {
        IcmaiExamRecordDialog(
            existingRecord = editingIcmaiRecord,
            onSave = { level, session, year, group, paperCode, subject, obtained, max, status, dateIso, remarks ->
                viewModel.saveIcmaiExamRecord(
                    recordId = editingIcmaiRecord?.id,
                    examLevel = level,
                    examSession = session,
                    examYear = year,
                    groupName = group,
                    paperCode = paperCode,
                    subject = subject,
                    marksObtained = obtained,
                    maxMarks = max,
                    resultStatus = status,
                    examDateIso = dateIso,
                    remarks = remarks
                ) { res ->
                    if (res.isSuccess) showIcmaiDialog = false
                }
            },
            onDismiss = { showIcmaiDialog = false }
        )
    }
}

@Composable
private fun IcmaiExamRecordCard(
    record: IcmaiExamRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val pct = if (record.maxMarks > 0) ((record.marksObtained * 100) / record.maxMarks).toInt() else 0
    val statusColors = when (record.resultStatus) {
        "Passed", "Exemption" -> BrandGreenSoft to BrandGreen
        "Failed" -> BrandRedSoft to BrandRed
        else -> BrandGoldSoft to BrandDarkTeal
    }
    val paperTitle = if (record.paperCode.isNotBlank()) {
        "${record.paperCode} – ${record.subject}"
    } else {
        ChapterMaster.formatPaperLabel(record.subject)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BrandEmeraldTeal,
        border = BorderStroke(1.5.dp, BrandMetallicGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrandMetallicGold
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = BrandDarkTeal,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "OFFICIAL ICMAI RESULT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandDarkTeal
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = statusColors.first
                ) {
                    Text(
                        text = record.resultStatus.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColors.second,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = paperTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = BrandPureWhite
            )
            Text(
                text = "${record.examLevel} · ${record.examSession} ${record.examYear} · ${record.groupName}",
                style = MaterialTheme.typography.bodySmall,
                color = BrandWarmOffWhite.copy(alpha = 0.85f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${record.marksObtained} / ${record.maxMarks} Marks ($pct%)",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = BrandBrightGold
                    )
                    if (record.examDateIso.isNotBlank()) {
                        Text(
                            text = "Exam Date: ${record.examDateIso}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandWarmOffWhite.copy(alpha = 0.72f)
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit ICMAI result",
                            tint = BrandBrightGold
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete ICMAI result",
                            tint = BrandWarmOffWhite
                        )
                    }
                }
            }
            if (record.remarks.isNotBlank()) {
                Text(
                    text = record.remarks,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandWarmOffWhite.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun PracticeHistoryCard(
    attempt: PracticeAttempt,
    onClick: () -> Unit
) {
    val paperTitle = remember(attempt.subject, attempt.paperCode) {
        val base = ChapterMaster.formatPaperLabel(attempt.subject)
        if (!attempt.paperCode.isNullOrBlank() && !base.startsWith(attempt.paperCode)) {
            "${attempt.paperCode} – ${attempt.subject}"
        } else {
            base
        }
    }
    val dateLabel = remember(attempt.examDateIso, attempt.createdAt) {
        attempt.examDateIso?.takeIf { it.isNotBlank() }
            ?: attempt.createdAt?.toDate()?.toInstant()?.atZone(ZoneId.systemDefault())
                ?.toLocalDate()?.format(DateTimeFormatter.ISO_LOCAL_DATE)
            ?: "Saved"
    }
    val testTypeLabel = attempt.testType?.takeIf { it.isNotBlank() } ?: attempt.mode.uppercase()
    val scoreBadge = when {
        attempt.marksObtained != null && attempt.maxMarks != null ->
            "${attempt.marksObtained}/${attempt.maxMarks} (${attempt.percentage}%)"
        attempt.mode == "mcq" || attempt.mode == "full_exam" ->
            "${attempt.percentage}% (${attempt.correctCount}/${attempt.totalQuestions})"
        else -> "${attempt.totalQuestions} Qs"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BrandPureWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = BrandTealSoft) {
                    Text(
                        text = "CMA ZONE PRACTICE · $testTypeLabel",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrandEmeraldTeal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = BrandTextSecondary
                )
            }
            Text(
                text = paperTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = BrandTextPrimary
            )
            Text(
                text = listOfNotNull(
                    attempt.examSession?.takeIf { it.isNotBlank() } ?: attempt.attemptName,
                    attempt.chapter.takeIf { it.isNotBlank() }
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = BrandTextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (attempt.mode == "mcq" || attempt.mode == "full_exam") BrandGreenSoft else BrandGoldSoft
                ) {
                    Text(
                        text = scoreBadge,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (attempt.mode == "mcq" || attempt.mode == "full_exam") BrandGreen else BrandDarkTeal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "${formatSecondsDuration(attempt.timeTakenSeconds?.toInt())} · Tap for review →",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandEmeraldTeal
                )
            }
        }
    }
}
