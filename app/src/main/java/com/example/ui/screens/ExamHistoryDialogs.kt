package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.master.ChapterMaster
import com.example.data.model.IcmaiExamRecord
import com.example.data.model.PracticeAttempt
import com.example.ui.components.CmaDropdownField
import com.example.ui.theme.BrandDarkTeal
import com.example.ui.theme.BrandEmeraldTeal
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.BrandMetallicGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandRedSoft
import com.example.ui.theme.BrandTealSoft
import com.example.ui.theme.BrandTextPrimary
import com.example.ui.theme.BrandTextSecondary
import com.example.ui.theme.BrandWarmOffWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun AttemptDetailDialog(
    attempt: PracticeAttempt,
    onOpenAnswerKey: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val paperLabel = remember(attempt.subject, attempt.paperCode) {
        val formatted = ChapterMaster.formatPaperLabel(attempt.subject)
        if (!attempt.paperCode.isNullOrBlank() && !formatted.startsWith(attempt.paperCode)) {
            "${attempt.paperCode} – ${attempt.subject}"
        } else {
            formatted
        }
    }
    val dateLabel = remember(attempt.examDateIso, attempt.createdAt) {
        attempt.examDateIso?.takeIf { it.isNotBlank() }
            ?: attempt.createdAt?.toDate()?.toInstant()?.atZone(ZoneId.systemDefault())
                ?.toLocalDate()?.format(DateTimeFormatter.ISO_LOCAL_DATE)
            ?: "Recorded"
    }
    val typeBadge = attempt.testType?.takeIf { it.isNotBlank() } ?: attempt.mode.uppercase()
    val marksText = when {
        attempt.marksObtained != null && attempt.maxMarks != null ->
            "${attempt.marksObtained} / ${attempt.maxMarks} marks (${attempt.percentage}%)"
        attempt.mode == "mcq" || attempt.mode == "full_exam" ->
            "${attempt.correctCount} / ${attempt.totalQuestions} correct (${attempt.percentage}%)"
        else -> "${attempt.totalQuestions} Question(s)"
    }
    val timeText = formatSecondsDuration(attempt.timeTakenSeconds?.toInt())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BrandWarmOffWhite,
        titleContentColor = BrandTextPrimary,
        textContentColor = BrandTextPrimary,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrandTealSoft
                ) {
                    Text(
                        text = "CMA ZONE PRACTICE · $typeBadge",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrandEmeraldTeal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = paperLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandDarkTeal,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DetailMetaRow("Exam Date", dateLabel)
                        DetailMetaRow("Session", attempt.examSession ?: attempt.attemptName ?: "Practice Round")
                        DetailMetaRow("Chapter", attempt.chapter.ifBlank { "All Chapters" })
                        DetailMetaRow("Score / Marks", marksText)
                        DetailMetaRow("Time Taken", timeText)
                        DetailMetaRow("Result", attempt.resultStatus ?: if (attempt.mode == "mcq") "${attempt.percentage}%" else "Completed")
                    }
                }

                if (attempt.subject.equals("Strategic Cost Management", ignoreCase = true)) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenAnswerKey(attempt.attemptName ?: attempt.examSession)
                        },
                        border = BorderStroke(1.dp, BrandEmeraldTeal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Verified Paper 16 Answer Key")
                    }
                }

                if (attempt.reviewItems.isNotEmpty()) {
                    Text(
                        text = "Answer Review (${attempt.reviewItems.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrandEmeraldTeal
                    )
                    attempt.reviewItems.forEachIndexed { idx, item ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (item.correct) BrandGreen.copy(alpha = 0.45f) else BrandRed.copy(alpha = 0.38f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Q${item.questionNo.ifBlank { idx + 1 }}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandEmeraldTeal
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (item.correct) BrandGreenSoft else BrandRedSoft
                                    ) {
                                        Text(
                                            text = if (attempt.mode == "subjective") "Model Ref" else if (item.correct) "Correct" else "Missed",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.correct) BrandGreen else BrandRed,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (item.questionText.isNotBlank()) {
                                    Text(
                                        text = item.questionText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandTextPrimary
                                    )
                                }
                                if (item.selectedOptionText.isNotBlank()) {
                                    Text(
                                        text = "Your response: ${item.selectedOptionText}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandTextSecondary
                                    )
                                }
                                if (item.correctOptionText.isNotBlank()) {
                                    Text(
                                        text = "Correct / Suggested: ${item.correctOptionText}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BrandGreen
                                    )
                                }
                                if (item.explanation.isNotBlank()) {
                                    Text(
                                        text = item.explanation,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandTextSecondary
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Detailed per-question review is saved automatically for new MCQ, Mock, and Subjective attempts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandTextSecondary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandMetallicGold,
                    contentColor = BrandDarkTeal
                )
            ) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun DetailMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = BrandWarmOffWhite.copy(alpha = 0.78f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = JetBrainsMonoFontFamily,
            color = BrandWarmOffWhite
        )
    }
}

@Composable
fun IcmaiExamRecordDialog(
    existingRecord: IcmaiExamRecord?,
    onSave: (
        examLevel: String,
        examSession: String,
        examYear: Int,
        groupName: String,
        paperCode: String,
        subject: String,
        marksObtained: Int,
        maxMarks: Int,
        resultStatus: String,
        examDateIso: String,
        remarks: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var level by remember { mutableStateOf(existingRecord?.examLevel ?: "CMA Final") }
    var session by remember { mutableStateOf(existingRecord?.examSession ?: "June") }
    var year by remember { mutableIntStateOf((existingRecord?.examYear?.toInt() ?: 2025).coerceIn(2018, 2035)) }
    var groupName by remember { mutableStateOf(existingRecord?.groupName ?: "Final Group 3") }

    val availablePapers = remember(level) {
        when (level) {
            "CMA Foundation" -> ChapterMaster.cataloguePapers.filter { it.groupKey == "foundation" }
            "CMA Intermediate" -> ChapterMaster.cataloguePapers.filter { it.groupKey == "inter1" || it.groupKey == "inter2" }
            else -> ChapterMaster.cataloguePapers.filter { it.groupKey == "final3" || it.groupKey == "final4" }
        }
    }
    var selectedSubject by remember(availablePapers) {
        mutableStateOf(
            existingRecord?.subject?.takeIf { it.isNotBlank() }
                ?: availablePapers.firstOrNull()?.subjectName
                ?: "Strategic Cost Management"
        )
    }
    val matchedPaper = remember(selectedSubject, availablePapers) {
        availablePapers.firstOrNull { it.subjectName.equals(selectedSubject, ignoreCase = true) }
            ?: ChapterMaster.paperForSubject(selectedSubject)
    }
    var marksInput by remember { mutableStateOf(existingRecord?.marksObtained?.toString() ?: "") }
    var maxMarksInput by remember { mutableStateOf(existingRecord?.maxMarks?.toString() ?: "100") }
    var resultStatus by remember { mutableStateOf(existingRecord?.resultStatus ?: "Passed") }
    var examDateInput by remember {
        mutableStateOf(existingRecord?.examDateIso?.takeIf { it.isNotBlank() } ?: LocalDate.now().toString())
    }
    var remarksInput by remember { mutableStateOf(existingRecord?.remarks.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BrandWarmOffWhite,
        titleContentColor = BrandTextPrimary,
        textContentColor = BrandTextPrimary,
        title = {
            Text(
                text = if (existingRecord == null) "Add Official ICMAI Exam Result" else "Edit Official ICMAI Result",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CmaDropdownField(
                    label = "Level",
                    selectedValue = level,
                    options = listOf("CMA Foundation", "CMA Intermediate", "CMA Final").map { it to it },
                    onSelected = {
                        level = it
                        val firstPaper = when (it) {
                            "CMA Foundation" -> ChapterMaster.cataloguePapers.first { p -> p.groupKey == "foundation" }
                            "CMA Intermediate" -> ChapterMaster.cataloguePapers.first { p -> p.groupKey == "inter1" }
                            else -> ChapterMaster.cataloguePapers.first { p -> p.groupKey == "final3" }
                        }
                        selectedSubject = firstPaper.subjectName
                        groupName = firstPaper.levelLabel
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        CmaDropdownField(
                            label = "Session",
                            selectedValue = session,
                            options = listOf("June" to "June", "December" to "December"),
                            onSelected = { session = it }
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        CmaDropdownField(
                            label = "Year",
                            selectedValue = year.toString(),
                            options = (2021..2030).map { it.toString() to it.toString() },
                            onSelected = { year = it.toIntOrNull() ?: 2025 }
                        )
                    }
                }
                CmaDropdownField(
                    label = "Paper & Subject",
                    selectedValue = selectedSubject,
                    options = availablePapers.map { it.subjectName to "${it.paperNumber} – ${it.subjectName}" },
                    onSelected = { subj ->
                        selectedSubject = subj
                        availablePapers.firstOrNull { it.subjectName == subj }?.let {
                            groupName = it.levelLabel
                        }
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = marksInput,
                        onValueChange = { raw ->
                            if (raw.length <= 3 && raw.all { it.isDigit() }) {
                                marksInput = raw
                                errorMsg = null
                            }
                        },
                        label = { Text("Marks Scored") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("icmai_marks_input")
                    )
                    OutlinedTextField(
                        value = maxMarksInput,
                        onValueChange = { raw ->
                            if (raw.length <= 3 && raw.all { it.isDigit() }) {
                                maxMarksInput = raw
                                errorMsg = null
                            }
                        },
                        label = { Text("Max Marks") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                CmaDropdownField(
                    label = "Result Status",
                    selectedValue = resultStatus,
                    options = listOf("Passed", "Exemption", "Appeared", "Failed").map { it to it },
                    onSelected = { resultStatus = it }
                )
                OutlinedTextField(
                    value = examDateInput,
                    onValueChange = {
                        examDateInput = it
                        errorMsg = null
                    },
                    label = { Text("Exam Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = remarksInput,
                    onValueChange = { if (it.length <= 500) remarksInput = it },
                    label = { Text("Remarks / Attempt Notes (Optional)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!errorMsg.isNullOrBlank()) {
                    HorizontalDivider()
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val scored = marksInput.toIntOrNull()
                    val max = maxMarksInput.toIntOrNull()
                    val parsedDate = runCatching { LocalDate.parse(examDateInput.trim()) }.getOrNull()
                    when {
                        scored == null || scored < 0 -> errorMsg = "Enter valid marks obtained."
                        max == null || max !in 1..800 -> errorMsg = "Max marks must be between 1 and 800."
                        scored > max -> errorMsg = "Marks obtained cannot exceed max marks."
                        parsedDate == null -> errorMsg = "Use YYYY-MM-DD date format."
                        else -> onSave(
                            level,
                            session,
                            year,
                            groupName,
                            matchedPaper?.paperNumber.orEmpty(),
                            selectedSubject,
                            scored,
                            max,
                            resultStatus,
                            parsedDate.toString(),
                            remarksInput.trim()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandMetallicGold,
                    contentColor = BrandDarkTeal
                ),
                modifier = Modifier.testTag("save_icmai_record_button")
            ) {
                Text(if (existingRecord == null) "Save Result" else "Update", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BrandEmeraldTeal)
            }
        }
    )
}

fun formatSecondsDuration(seconds: Int?): String {
    if (seconds == null || seconds <= 0) return "Not timed"
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return when {
        h > 0 -> "${h}h ${m}m ${s}s"
        m > 0 -> "${m}m ${s}s"
        else -> "${s}s"
    }
}

fun formatEpochMillisDate(millis: Long?): String {
    if (millis == null || millis <= 0L) return ""
    return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().toString()
}
