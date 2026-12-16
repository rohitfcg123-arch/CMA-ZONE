package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.NotificationPreferences
import java.time.LocalDate

object StudyReminderNotifier {

    const val CHANNEL_ID = "cma_study_reminders"
    private const val CHANNEL_NAME = "CMA Study Reminders"
    private const val CHANNEL_DESC = "Opt-in exam countdown, revision, weak chapter, and daily study reminders"

    const val CATEGORY_COUNTDOWN = "exam_countdown"
    const val CATEGORY_BOOKMARKS = "bookmark_revision"
    const val CATEGORY_WRONG = "wrong_revision"
    const val CATEGORY_WEAK = "weak_alerts"
    const val CATEGORY_DAILY = "daily_study"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = CHANNEL_DESC
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun dispatchOptInReminders(
        context: Context,
        prefs: NotificationPreferences,
        lastNotifiedDates: Map<String, String>,
        examTitle: String,
        daysToExam: Long,
        bookmarkCount: Int,
        wrongCount: Int,
        weakTopics: List<String>,
        practicedToday: Boolean,
        onCategoryNotified: (category: String, dateIso: String) -> Unit
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val todayIso = LocalDate.now().toString()
        val candidates = mutableListOf<Triple<String, String, String>>()

        if (prefs.examCountdownReminders &&
            daysToExam in 0..60 &&
            lastNotifiedDates[CATEGORY_COUNTDOWN] != todayIso
        ) {
            candidates += Triple(
                CATEGORY_COUNTDOWN,
                "$examTitle Countdown",
                "$daysToExam day(s) left. Stay consistent with your planned revision."
            )
        }

        if (prefs.wrongAnswerRevision &&
            wrongCount > 0 &&
            lastNotifiedDates[CATEGORY_WRONG] != todayIso
        ) {
            candidates += Triple(
                CATEGORY_WRONG,
                "Wrong Answers Revision",
                "You have $wrongCount missed MCQ(s) waiting for review in Wrong Answers."
            )
        }

        if (prefs.weakSubjectChapterAlerts &&
            weakTopics.isNotEmpty() &&
            lastNotifiedDates[CATEGORY_WEAK] != todayIso
        ) {
            val focus = weakTopics.take(2).joinToString(", ")
            candidates += Triple(
                CATEGORY_WEAK,
                "Weak Topic Focus Alert",
                "Needs extra practice: $focus."
            )
        }

        if (prefs.bookmarkedQuestionRevision &&
            bookmarkCount > 0 &&
            lastNotifiedDates[CATEGORY_BOOKMARKS] != todayIso
        ) {
            candidates += Triple(
                CATEGORY_BOOKMARKS,
                "Bookmarked Questions Revision",
                "Revisit your $bookmarkCount saved bookmark(s) for quick retention."
            )
        }

        if (prefs.dailyStudyReminders &&
            !practicedToday &&
            lastNotifiedDates[CATEGORY_DAILY] != todayIso
        ) {
            candidates += Triple(
                CATEGORY_DAILY,
                "Daily CMA Study Reminder",
                "Complete one quick MCQ round or answer key check to keep momentum today."
            )
        }

        // Send at most 2 notifications per check so reminders stay helpful and never spammy
        candidates.take(2).forEachIndexed { offset, (category, title, body) ->
            postLocalNotification(
                context = context,
                notificationId = 4100 + category.hashCode().and(0xFF) + offset,
                title = title,
                body = body
            )
            onCategoryNotified(category, todayIso)
        }
    }

    private fun postLocalNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
