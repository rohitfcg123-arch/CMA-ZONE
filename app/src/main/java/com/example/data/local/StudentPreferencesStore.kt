package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.master.ChapterMaster
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

private val Context.studentPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "cma_student_prefs")

@Serializable
data class StudentNote(
    val id: String,
    val title: String,
    val subject: String,
    val body: String,
    val updatedAtMillis: Long
)

@Serializable
data class StudyPlanTask(
    val id: String,
    val title: String,
    val subject: String,
    val isCompleted: Boolean = false
)

data class StudentPreferencesSnapshot(
    val selectedGroupKey: String = "final3",
    val selectedGroupKeys: List<String> = listOf("final3"),
    val onboardingCompletedLocally: Boolean = false,
    val trackedChapters: Set<String> = emptySet(),
    val targetExamTitle: String = "CMA Final – Dec 2026",
    val targetExamDateIso: String = defaultExamDateIso(),
    val notes: List<StudentNote> = emptyList(),
    val plannerTasks: List<StudyPlanTask> = emptyList(),
    val hasUnreadNotifications: Boolean = true,
    val defaultQuestionOrder: String = "random",
    val defaultMcqCount: Int = 20,
    val lastNotifiedDates: Map<String, String> = emptyMap()
)

private fun defaultExamDateIso(): String {
    val dec2026 = LocalDate.of(2026, 12, 25)
    return if (LocalDate.now().isAfter(dec2026)) {
        LocalDate.now().plusMonths(6).toString()
    } else {
        dec2026.toString()
    }
}

class StudentPreferencesStore(
    context: Context,
    private val userId: String
) {
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }

    private val groupKeyPref = stringPreferencesKey("${userId}_selected_group")
    private val groupKeysJsonPref = stringPreferencesKey("${userId}_selected_group_keys_json")
    private val onboardingPref = booleanPreferencesKey("${userId}_course_onboarding_done")
    private val trackedChaptersPref = stringPreferencesKey("${userId}_tracked_chapters_json")
    private val examTitlePref = stringPreferencesKey("${userId}_exam_title")
    private val examDatePref = stringPreferencesKey("${userId}_exam_date_iso")
    private val notesPref = stringPreferencesKey("${userId}_notes_json")
    private val tasksPref = stringPreferencesKey("${userId}_planner_tasks_json")
    private val notifReadPref = booleanPreferencesKey("${userId}_notif_read_v1")
    private val defaultOrderPref = stringPreferencesKey("${userId}_default_order")
    private val defaultMcqCountPref = intPreferencesKey("${userId}_default_mcq_count")
    private val lastNotifiedPref = stringPreferencesKey("${userId}_last_notified_dates_json")

    val preferencesFlow: Flow<StudentPreferencesSnapshot> =
        appContext.studentPrefsDataStore.data.map { prefs ->
            val groupKey = prefs[groupKeyPref] ?: "final3"
            val groupKeys = prefs[groupKeysJsonPref]?.let { raw ->
                runCatching { json.decodeFromString<List<String>>(raw) }.getOrNull()
            }?.takeIf { it.isNotEmpty() } ?: listOf(groupKey)
            val trackedChapters = prefs[trackedChaptersPref]?.let { raw ->
                runCatching { json.decodeFromString<Set<String>>(raw) }.getOrNull()
            }.orEmpty()
            val defaultTitle = defaultExamTitleForGroup(groupKey)
            val notes = prefs[notesPref]?.let { raw ->
                runCatching { json.decodeFromString<List<StudentNote>>(raw) }.getOrNull()
            }.orEmpty()
            val tasks = prefs[tasksPref]?.let { raw ->
                runCatching { json.decodeFromString<List<StudyPlanTask>>(raw) }.getOrNull()
            }.orEmpty()
            val notifiedDates = prefs[lastNotifiedPref]?.let { raw ->
                runCatching { json.decodeFromString<Map<String, String>>(raw) }.getOrNull()
            }.orEmpty()
            StudentPreferencesSnapshot(
                selectedGroupKey = groupKeys.firstOrNull() ?: groupKey,
                selectedGroupKeys = groupKeys,
                onboardingCompletedLocally = prefs[onboardingPref] ?: false,
                trackedChapters = trackedChapters,
                targetExamTitle = prefs[examTitlePref] ?: defaultTitle,
                targetExamDateIso = prefs[examDatePref] ?: defaultExamDateIso(),
                notes = notes,
                plannerTasks = tasks,
                hasUnreadNotifications = !(prefs[notifReadPref] ?: false),
                defaultQuestionOrder = prefs[defaultOrderPref] ?: "random",
                defaultMcqCount = (prefs[defaultMcqCountPref] ?: 20).coerceIn(5, 100),
                lastNotifiedDates = notifiedDates
            )
        }

    suspend fun setSelectedGroup(groupKey: String) {
        setSelectedGroupKeys(listOf(groupKey), markOnboarded = false)
    }

    suspend fun setSelectedGroupKeys(groupKeys: List<String>, markOnboarded: Boolean = true) {
        val cleanKeys = groupKeys.distinct().ifEmpty { listOf("final3") }
        val primaryKey = cleanKeys.first()
        appContext.studentPrefsDataStore.edit { prefs ->
            prefs[groupKeyPref] = primaryKey
            prefs[groupKeysJsonPref] = json.encodeToString(cleanKeys)
            if (markOnboarded) {
                prefs[onboardingPref] = true
            }
            if (prefs[examTitlePref].isNullOrBlank() || prefs[examTitlePref]?.startsWith("CMA ") == true) {
                prefs[examTitlePref] = defaultExamTitleForGroup(primaryKey)
            }
        }
    }

    suspend fun toggleTrackedChapter(chapterToken: String) {
        appContext.studentPrefsDataStore.edit { prefs ->
            val current = prefs[trackedChaptersPref]?.let { raw ->
                runCatching { json.decodeFromString<Set<String>>(raw) }.getOrNull()
            }.orEmpty().toMutableSet()
            if (!current.add(chapterToken)) {
                current.remove(chapterToken)
            }
            prefs[trackedChaptersPref] = json.encodeToString(current)
        }
    }

    suspend fun saveExamTarget(title: String, dateIso: String) {
        appContext.studentPrefsDataStore.edit { prefs ->
            prefs[examTitlePref] = title.trim().ifBlank { "CMA Exam" }
            prefs[examDatePref] = dateIso
        }
    }

    suspend fun saveNotes(notes: List<StudentNote>) {
        appContext.studentPrefsDataStore.edit { prefs ->
            prefs[notesPref] = json.encodeToString(notes)
        }
    }

    suspend fun savePlannerTasks(tasks: List<StudyPlanTask>) {
        appContext.studentPrefsDataStore.edit { prefs ->
            prefs[tasksPref] = json.encodeToString(tasks)
        }
    }

    suspend fun markNotificationsRead() {
        appContext.studentPrefsDataStore.edit { prefs ->
            prefs[notifReadPref] = true
        }
    }

    suspend fun savePracticeDefaults(order: String, mcqCount: Int) {
        appContext.studentPrefsDataStore.edit { prefs ->
            prefs[defaultOrderPref] = if (order == "same") "same" else "random"
            prefs[defaultMcqCountPref] = mcqCount.coerceIn(5, 100)
        }
    }

    suspend fun markCategoryNotifiedToday(category: String, dateIso: String) {
        appContext.studentPrefsDataStore.edit { prefs ->
            val existing = prefs[lastNotifiedPref]?.let { raw ->
                runCatching { json.decodeFromString<Map<String, String>>(raw) }.getOrNull()
            }.orEmpty().toMutableMap()
            existing[category] = dateIso
            prefs[lastNotifiedPref] = json.encodeToString(existing)
        }
    }

    companion object {
        fun chapterToken(subject: String, chapter: String): String =
            "${ChapterMaster.normalizeChapterName(ChapterMaster.officialSubjectName(subject))}||${ChapterMaster.normalizeChapterName(chapter)}"

        fun defaultExamTitleForGroup(groupKey: String): String = when (groupKey) {
            "foundation" -> "CMA Foundation – Dec 2026"
            "inter1", "inter2" -> "CMA Inter – Dec 2026"
            else -> "CMA Final – Dec 2026"
        }
    }
}
