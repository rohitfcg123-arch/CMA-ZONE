package com.example.data.local

import android.content.Context
import com.example.data.model.AnswerKeyDocument
import com.example.data.model.AnswerKeyRow
import com.example.data.model.BundledPaperFile
import com.example.data.model.PracticeQuestion
import kotlinx.serialization.json.Json

class BundledDataLoader(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun loadBundledQuestions(): List<PracticeQuestion> {
        val files = listOf("data/pyq-scm-june-2024.json", "data/pyq-scm-june-2026.json")
        val results = mutableListOf<PracticeQuestion>()
        for (path in files) {
            runCatching {
                val raw = context.assets.open(path).bufferedReader().use { it.readText() }
                val paper = json.decodeFromString<BundledPaperFile>(raw)
                paper.questions.forEach { q ->
                    results += PracticeQuestion(
                        id = q.id,
                        questionNo = q.questionNo,
                        course = "CMA Final",
                        groupName = paper.group.ifBlank { "Final Group 3" },
                        subject = q.subject.ifBlank { paper.subject },
                        chapter = q.chapter,
                        attempt = q.attempt ?: paper.attempt.takeIf { it.isNotBlank() },
                        marks = q.marks,
                        questionText = q.question,
                        questionHtml = q.questionHtml,
                        options = q.options,
                        correctAnswerIndex = q.correctAnswer,
                        source = q.source.ifBlank { "PYQ" },
                        questionType = q.questionType.ifBlank { if (q.options.isNotEmpty()) "mcq" else "subjective" },
                        surfaces = q.surfaces.ifEmpty { listOf("mcq-pyq", "full-exam") },
                        status = "published",
                        suggestedAnswerSource = q.suggestedAnswerSource,
                        isBundled = true
                    )
                }
            }
        }
        return results
    }

    fun loadAnswerKeys(): List<AnswerKeyDocument> {
        val specs = listOf(
            "december-2023" to "December 2023",
            "june-2024" to "June 2024",
            "december-2024" to "December 2024",
            "june-2025" to "June 2025",
            "december-2025" to "December 2025",
            "june-2026" to "June 2026"
        )
        return specs.mapNotNull { (slug, attemptLabel) ->
            val assetPath = "data/answers/scm-p16-$slug.md"
            runCatching {
                val md = context.assets.open(assetPath).bufferedReader().use { it.readText() }
                parseAnswerMarkdown(slug, attemptLabel, md)
            }.getOrNull()
        }
    }

    private fun parseAnswerMarkdown(slug: String, attemptLabel: String, md: String): AnswerKeyDocument {
        val lines = md.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val title = lines.firstOrNull { it.startsWith("# ") }?.removePrefix("# ")?.trim()
            ?: "CMA Final — Paper 16: Strategic Cost Management"
        val subtitle = lines.firstOrNull { it.startsWith("## ") }?.removePrefix("## ")?.trim()
            ?: "$attemptLabel Suggested Answers — Section A"
        val notes = lines.filter {
            !it.startsWith("#") && !it.startsWith("|")
        }.joinToString(" • ").replace("**", "")

        val tableRows = lines.filter { it.startsWith("|") }
            .drop(2) // header + separator
            .mapNotNull { line ->
                val cols = line.trim('|').split("|").map { it.trim() }
                when {
                    cols.size >= 3 -> AnswerKeyRow(cols[0], cols[1], cols[2])
                    cols.size == 2 -> AnswerKeyRow(cols[0], cols[1], "")
                    else -> null
                }
            }

        return AnswerKeyDocument(
            id = slug,
            attempt = attemptLabel,
            title = title,
            subtitle = subtitle,
            sourceNote = notes,
            rows = tableRows
        )
    }
}
