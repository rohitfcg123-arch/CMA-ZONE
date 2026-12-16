package com.example.data.remote

import com.example.data.master.ChapterMaster
import com.example.data.model.JsonValidationReport
import com.example.data.model.PracticeQuestion
import com.example.data.model.QuestionDraftItem
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

object QuestionJsonValidator {

    fun validateJson(
        rawJson: String,
        fileName: String,
        existingQuestions: List<PracticeQuestion>
    ): JsonValidationReport {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return JsonValidationReport(fileName, listOf("JSON content is empty."), emptyList())
        }

        val root = try {
            JSONTokener(trimmed).nextValue()
        } catch (e: Exception) {
            return JsonValidationReport(fileName, listOf("Invalid JSON syntax: ${e.message}"), emptyList())
        }

        val rootObj = root as? JSONObject
        val questionsArray: JSONArray? = when (root) {
            is JSONArray -> root
            is JSONObject -> root.optJSONArray("questions")
                ?: root.optJSONArray("questionBank")
                ?: root.optJSONArray("items")
                ?: root.optJSONArray("data")
            else -> null
        }

        if (questionsArray == null || questionsArray.length() == 0) {
            return JsonValidationReport(
                fileName,
                listOf("No questions array found. Expected top-level array or questions/questionBank/items/data."),
                emptyList()
            )
        }

        val topSubject = rootObj?.let { optString(it, listOf("subject", "subjectName")) }.orEmpty()
        val topAttempt = rootObj?.let { optString(it, listOf("attempt", "paperAttempt", "attemptName")) }.orEmpty()
        val topSourceCategory = rootObj?.let { optString(it, listOf("sourceCategory", "source", "category")) }.orEmpty()
        val topSession = rootObj?.let { optString(it, listOf("examSession", "session")) }.orEmpty()
        val topYear = rootObj?.let { optString(it, listOf("examYear", "year")) }.orEmpty()
        val topPaperCode = rootObj?.let { optString(it, listOf("paperCode", "paper")) }.orEmpty()

        val errors = mutableListOf<String>()
        val items = mutableListOf<QuestionDraftItem>()
        val seenInBatch = mutableMapOf<String, Int>()

        val existingKeys = existingQuestions.mapNotNull { q ->
            val att = q.attempt.orEmpty().trim()
            val no = q.questionNo.trim()
            if (no.isNotEmpty() && q.subject.isNotBlank() && q.chapter.isNotBlank()) {
                listOf(q.course, q.groupName, q.subject, ChapterMaster.normalizeChapterName(q.chapter), q.sourceCategory, q.paperCode.orEmpty(), att, q.questionType, no)
                    .joinToString("|||") { it.trim().lowercase() }
            } else null
        }.toSet()

        for (i in 0 until questionsArray.length()) {
            val rowNo = i + 1
            val q = questionsArray.optJSONObject(i)
            if (q == null) {
                errors += "Question $rowNo: expected a JSON object."
                continue
            }

            val subject = optString(q, listOf("subject", "subjectName")).ifEmpty { topSubject }
            val rawChapter = optString(q, listOf("chapter", "chapterName")).ifEmpty {
                optNestedString(q, "category", listOf("chapter", "chapterName"))
            }.ifEmpty {
                optNestedString(q, "metadata", listOf("chapter", "chapterName"))
            }

            if (subject.isEmpty()) {
                errors += "Question $rowNo: subject is missing."
            } else if (!ChapterMaster.allSubjectToChapters.containsKey(subject)) {
                errors += "Question $rowNo: wrong subject \"$subject\". It is not in the CMA Zone master."
            }

            var canonicalChapter = rawChapter
            if (rawChapter.isEmpty()) {
                errors += "Question $rowNo: chapter is missing."
            } else if (subject.isNotEmpty() && ChapterMaster.allSubjectToChapters.containsKey(subject)) {
                val matched = ChapterMaster.findCanonicalChapter(subject, rawChapter)
                if (matched == null) {
                    errors += "Question $rowNo: chapter \"$rawChapter\" does not match the master chapter for \"$subject\"."
                } else {
                    canonicalChapter = matched
                }
            }

            val attempt = optString(q, listOf("attempt", "paperAttempt", "attemptName")).ifEmpty { topAttempt }.ifEmpty {
                val session = optString(q, listOf("examSession", "session")).ifEmpty { topSession }
                val year = optString(q, listOf("examYear", "year")).ifEmpty { topYear }
                if (session.isNotBlank() && year.isNotBlank()) "$session $year" else ""
            }
            val sourceCategory = optString(q, listOf("sourceCategory", "source", "category")).ifEmpty { topSourceCategory }
            val examSession = optString(q, listOf("examSession", "session")).ifEmpty { topSession }
            val examYear = optString(q, listOf("examYear", "year")).ifEmpty { topYear }
            val paperCode = optString(q, listOf("paperCode", "paper")).ifEmpty { topPaperCode }
            val questionNo = optString(q, listOf("questionNo", "questionNumber", "number", "no"))
                .ifEmpty { "Q$rowNo" }

            val options = extractOptions(q)
            val rawSource = sourceCategory.lowercase()
            val isMtp = rawSource.contains("mtp") || rawSource.contains("mock test")
            val isModel = rawSource.contains("model")
            val isPyq = rawSource.contains("pyq") || (!isMtp && !isModel && attempt.isNotEmpty())
            val explicitType = optString(q, listOf("questionType", "type")).lowercase()
            val questionType = when (explicitType) {
                "mcq", "objective" -> "mcq"
                "subjective", "descriptive" -> "subjective"
                else -> if (options.size >= 2) "mcq" else "subjective"
            }
            if (questionType == "mcq" && options.size < 2) errors += "Question $rowNo: MCQ must contain at least two valid options."
            if (questionType == "mcq" && correctIdxInvalid(q, options)) errors += "Question $rowNo: MCQ correctAnswer is missing or invalid."
            val surfaces = when {
                isMtp && questionType == "mcq" -> listOf("mcq-mtp", "full-exam")
                isMtp -> listOf("subjective-mtp", "full-exam")
                isModel && questionType == "mcq" -> listOf("mcq-model", "mcq-bank", "full-exam")
                isModel -> listOf("subjective-model", "full-exam")
                isPyq && questionType == "mcq" -> listOf("mcq-pyq", "full-exam")
                isPyq -> listOf("subjective-pyq", "full-exam")
                questionType == "mcq" -> listOf("mcq-bank", "full-exam")
                else -> listOf("subjective-model", "full-exam")
            }
            val normalizedCategory = when {
                isMtp -> "MTP"
                isModel -> "MODEL"
                isPyq -> "PYQ"
                else -> "MODEL"
            }
            val (course, groupName) = ChapterMaster.groupAndCourseForSubject(subject)
            if (attempt.isNotEmpty() && subject.isNotEmpty() && canonicalChapter.isNotEmpty() && questionNo.isNotEmpty()) {
                val dupKey = listOf(
                    course, groupName, subject,
                    ChapterMaster.normalizeChapterName(canonicalChapter),
                    normalizedCategory, paperCode, attempt, questionType, questionNo
                ).joinToString("|||") { it.trim().lowercase() }
                val prev = seenInBatch[dupKey]
                if (prev != null) {
                    errors += "Question $rowNo: DUPLICATE — $subject / $canonicalChapter / $attempt / $questionNo already exists in question $prev."
                } else {
                    seenInBatch[dupKey] = rowNo
                    if (dupKey in existingKeys) {
                        errors += "Question $rowNo: DUPLICATE IN LIBRARY — $subject / $canonicalChapter / $attempt / $questionNo is already published."
                    }
                }
            }
            val sourceLabel = when {
                isMtp -> "MTP"
                isModel -> "MODEL"
                isPyq -> "PYQ"
                questionType == "mcq" -> "MCQ Bank"
                else -> "Subjective Model"
            }

            val questionText = optString(q, listOf("question", "text", "questionText"))
                .ifEmpty { stripHtml(optString(q, listOf("questionHtml"))) }
            if (questionText.isEmpty()) {
                errors += "Question $rowNo: question text is missing."
            }

            val marks = q.optInt("marks", if (questionType == "mcq") 2 else 8).coerceIn(0, 100)
            val correctIdx = parseCorrectIndex(q, options)

            items += QuestionDraftItem(
                tempId = "DRAFT-${System.currentTimeMillis()}-$i",
                questionNo = questionNo.take(40),
                course = optString(q, listOf("course")).ifEmpty { course }.take(60),
                groupName = optString(q, listOf("group", "groupName")).ifEmpty { groupName }.take(60),
                subject = subject.take(150),
                chapter = canonicalChapter.take(200),
                source = sourceLabel,
                attempt = attempt.takeIf { it.isNotEmpty() }?.take(80),
                marks = marks,
                question = questionText.take(20000),
                questionHtml = optString(q, listOf("questionHtml")).takeIf { it.isNotEmpty() }?.take(25000),
                options = options.take(6),
                correctAnswer = correctIdx,
                explanation = optString(q, listOf("explanation")).takeIf { it.isNotEmpty() }?.take(10000),
                modelAnswer = optString(q, listOf("modelAnswer")).takeIf { it.isNotEmpty() }?.take(20000),
                questionType = questionType,
                surfaces = surfaces,
                sourceCategory = normalizedCategory,
                examSession = examSession.takeIf { it.isNotBlank() },
                examYear = examYear.toIntOrNull(),
                paperCode = paperCode.takeIf { it.isNotBlank() }
            )
        }

        return JsonValidationReport(fileName, errors, items)
    }

    private fun correctIdxInvalid(q: JSONObject, options: List<String>): Boolean = parseCorrectIndex(q, options) !in options.indices

    private fun optString(obj: JSONObject, keys: List<String>): String {
        for (k in keys) {
            if (obj.has(k) && !obj.isNull(k)) {
                val v = obj.opt(k)?.toString()?.trim().orEmpty()
                if (v.isNotEmpty()) return v
            }
        }
        return ""
    }

    private fun optNestedString(obj: JSONObject, parent: String, keys: List<String>): String {
        val child = obj.optJSONObject(parent) ?: return ""
        return optString(child, keys)
    }

    private fun extractOptions(q: JSONObject): List<String> {
        val arr = q.optJSONArray("options") ?: q.optJSONArray("choices") ?: q.optJSONArray("answers")
        if (arr != null && arr.length() > 0) {
            return (0 until arr.length()).mapNotNull { idx ->
                when (val item = arr.opt(idx)) {
                    is JSONObject -> optString(item, listOf("text", "label", "value"))
                    else -> item?.toString()?.trim()
                }?.takeIf { it.isNotEmpty() }
            }
        }
        val flat = listOf("optionA", "optionB", "optionC", "optionD").mapNotNull { key ->
            optString(q, listOf(key)).takeIf { it.isNotEmpty() }
        }
        return flat
    }

    private fun parseCorrectIndex(q: JSONObject, options: List<String>): Int {
        if (options.isEmpty()) return -1
        val raw = q.opt("correctAnswer") ?: q.opt("correctOption") ?: q.opt("answer") ?: q.opt("answerIndex")
        if (raw is Number) {
            return raw.toInt().coerceIn(-1, 5)
        }
        val str = raw?.toString()?.trim().orEmpty()
        if (str.isEmpty()) return -1
        str.toIntOrNull()?.let { return it.coerceIn(-1, 5) }
        val upper = str.uppercase()
        if (upper.length == 1 && upper[0] in 'A'..'F') {
            return (upper[0] - 'A').coerceIn(0, 5)
        }
        val idx = options.indexOfFirst { it.trim().equals(str, ignoreCase = true) }
        return idx.coerceAtLeast(-1)
    }

    fun stripHtml(html: String): String =
        html.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&nbsp;", " ")
            .replace(Regex("[ \\t]+"), " ")
            .trim()
}
