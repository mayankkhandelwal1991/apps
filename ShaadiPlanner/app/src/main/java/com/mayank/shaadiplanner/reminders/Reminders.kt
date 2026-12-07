package com.mayank.shaadiplanner.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mayank.shaadiplanner.AppMain
import com.mayank.shaadiplanner.MainActivity
import com.mayank.shaadiplanner.R
import com.mayank.shaadiplanner.data.prefs.PreferenceStore
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** What the rest of the app needs from reminders; faked in unit tests. */
interface ReminderControl {
    /** (Re)plans the daily check at [hour] o'clock, or cancels it when [on] is false. */
    fun schedule(on: Boolean, hour: Int, replace: Boolean)
    /** Posts today's reminder now. Returns the number of lines shown (0 = nothing to remind). */
    suspend fun remindNow(force: Boolean): Int
    /** False when the user has blocked notifications (or not yet allowed them on Android 13+). */
    fun canNotify(): Boolean
}

/**
 * The app-specific part: what to remind about [today], as ready-to-show lines (most urgent first),
 * written with [ctx] so they are in the app's language.
 */
fun interface ReminderContent {
    suspend fun lines(ctx: Context, today: LocalDate): List<String>
}

class WorkReminders(
    private val context: Context,
    private val prefs: PreferenceStore,
    private val clock: Clock,
    private val content: ReminderContent,
) : ReminderControl {

    override fun schedule(on: Boolean, hour: Int, replace: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!on) { wm.cancelUniqueWork(WORK_NAME); return }
        val req = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayUntil(hour, LocalDateTime.now(clock)).toMinutes(), TimeUnit.MINUTES)
            .build()
        wm.enqueueUniquePeriodicWork(
            WORK_NAME,
            if (replace) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.KEEP,
            req,
        )
    }

    override suspend fun remindNow(force: Boolean): Int {
        val p = prefs.prefs.first()
        val today = LocalDate.now(clock)
        if (!force && (!p.remindersOn || p.lastRemindedDay == today.toEpochDay())) return 0
        val lines = content.lines(Notifier.localized(context), today)
        if (lines.isNotEmpty() && canNotify()) {
            Notifier.show(context, lines)
            prefs.setLastReminded(today.toEpochDay())
        }
        return lines.size
    }

    override fun canNotify(): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    companion object {
        const val WORK_NAME = "daily-reminder"

        /** Time from [now] to the next [hour]:00 (tomorrow when it has passed today). */
        fun delayUntil(hour: Int, now: LocalDateTime): Duration {
            var next = now.toLocalDate().atTime(hour, 0)
            if (!next.isAfter(now)) next = next.plusDays(1)
            return Duration.between(now, next)
        }
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        (applicationContext as AppMain).container.reminders.remindNow(force = false)
        return Result.success()
    }
}

object Notifier {
    const val CHANNEL_ID = "reminders"
    const val NOTIFICATION_ID = 1001

    fun createChannel(context: Context) {
        val ctx = localized(context)
        val ch = NotificationChannel(CHANNEL_ID, ctx.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_DEFAULT)
        ch.description = ctx.getString(R.string.notif_channel_desc)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
    }

    /** One notification listing [lines] (most urgent first). */
    @android.annotation.SuppressLint("MissingPermission") // checked by the caller through areNotificationsEnabled()
    fun show(context: Context, lines: List<String>) {
        val ctx = localized(context)
        val title = if (lines.size == 1) lines.first() else ctx.getString(R.string.notif_title_many, lines.size)
        val text = if (lines.size == 1) ctx.getString(R.string.notif_tap) else lines.take(2).joinToString(" · ")
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val style = NotificationCompat.InboxStyle().also { s -> lines.take(6).forEach { s.addLine(it) } }
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_bell)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(if (lines.size > 1) style else null)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, n)
    }

    /** Resources in the language picked inside the app (the app context does not follow it before Android 13). */
    fun localized(context: Context): Context {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) return context
        val conf = Configuration(context.resources.configuration)
        conf.setLocale(locales[0])
        return context.createConfigurationContext(conf)
    }

    /** "Due today", "Due in 3 days", "Overdue by 2 days" in the context's language. */
    fun dueText(ctx: Context, days: Int): String = when {
        days < 0 -> ctx.resources.getQuantityString(R.plurals.overdue_days, -days, -days)
        days == 0 -> ctx.getString(R.string.due_today)
        days == 1 -> ctx.getString(R.string.due_tomorrow)
        else -> ctx.resources.getQuantityString(R.plurals.due_in_days, days, days)
    }
}
