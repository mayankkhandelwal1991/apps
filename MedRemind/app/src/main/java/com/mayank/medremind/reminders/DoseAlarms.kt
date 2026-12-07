package com.mayank.medremind.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mayank.medremind.AppMain
import com.mayank.medremind.MainActivity
import com.mayank.medremind.R
import com.mayank.medremind.data.MedRepository
import com.mayank.medremind.domain.DoseStatus
import com.mayank.medremind.domain.Medicine
import com.mayank.medremind.domain.Schedule
import com.mayank.medremind.ui.doseLine
import com.mayank.medremind.util.Dates
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Dose-time alarms. Only one alarm is set at a time: the next dose time of any medicine. When it fires, the
 * medicines due then (and not yet marked) are shown in one notification with Taken and Snooze buttons, and the
 * following dose time is set. Uses exact alarms when the user allows them, otherwise inexact ones (may be a few minutes late).
 */
class DoseAlarms(private val context: Context, private val repo: MedRepository, private val clock: Clock) {
    private val am get() = context.getSystemService(AlarmManager::class.java)

    fun canExact(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()

    suspend fun reschedule() {
        val next = Schedule.nextSlot(repo.allMedicines(), LocalDateTime.now(clock))
        val pi = pending(ACTION_DUE, REQ_NEXT, next)
        if (next == null) { am.cancel(pi); return }
        set(next, pi)
    }

    private fun set(at: LocalDateTime, pi: PendingIntent) {
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (canExact()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
    }

    private fun pending(action: String, req: Int, slot: LocalDateTime?): PendingIntent {
        val i = Intent(context, DoseReceiver::class.java).setAction(action)
        if (slot != null) i.putExtra(EXTRA_DAY, slot.toLocalDate().toEpochDay()).putExtra(EXTRA_MINUTE, slot.hour * 60 + slot.minute)
        return PendingIntent.getBroadcast(context, req, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    suspend fun handle(intent: Intent) {
        val slot = intent.takeIf { it.hasExtra(EXTRA_DAY) }?.let {
            LocalDate.ofEpochDay(it.getLongExtra(EXTRA_DAY, 0)).atTime(it.getIntExtra(EXTRA_MINUTE, 0) / 60, it.getIntExtra(EXTRA_MINUTE, 0) % 60)
        }
        when (intent.action) {
            ACTION_DUE, ACTION_SNOOZED -> if (slot != null) {
                val due = Schedule.dueAt(slot, repo.allMedicines(), repo.dosesBetween(slot.toLocalDate(), slot.toLocalDate()))
                if (due.isNotEmpty()) show(slot, due)
            }
            ACTION_TAKEN -> if (slot != null) {
                val now = LocalDateTime.now(clock)
                Schedule.dueAt(slot, repo.allMedicines(), repo.dosesBetween(slot.toLocalDate(), slot.toLocalDate()))
                    .forEach { repo.mark(it.id, slot.toLocalDate(), slot.hour * 60 + slot.minute, DoseStatus.TAKEN, now) }
                NotificationManagerCompat.from(context).cancel(notificationId(slot))
            }
            ACTION_SNOOZE -> if (slot != null) {
                NotificationManagerCompat.from(context).cancel(notificationId(slot))
                set(LocalDateTime.now(clock).plusMinutes(SNOOZE_MIN), pending(ACTION_SNOOZED, REQ_SNOOZE, slot))
            }
        }
        reschedule()
    }

    /** Clears a dose notification once its doses are marked in the app. */
    fun cancelShown(slot: LocalDateTime) = NotificationManagerCompat.from(context).cancel(notificationId(slot))

    @android.annotation.SuppressLint("MissingPermission") // checked through areNotificationsEnabled()
    private suspend fun show(slot: LocalDateTime, due: List<Medicine>) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        val ctx = Notifier.localized(context)
        val people = repo.allPeople().associateBy { it.id }
        val lines = due.map { m -> doseLine(ctx, m, people[m.personId]) }
        val title = ctx.getString(R.string.dose_notif_title, Dates.time(slot.toLocalTime()))
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_bell)
            .setContentTitle(title)
            .setContentText(lines.joinToString(" · "))
            .setStyle(NotificationCompat.InboxStyle().also { s -> lines.take(7).forEach(s::addLine) })
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .addAction(0, ctx.getString(R.string.dose_action_taken), pending(ACTION_TAKEN, REQ_TAKEN + notificationId(slot), slot))
            .addAction(0, ctx.getString(R.string.dose_action_snooze, SNOOZE_MIN.toInt()), pending(ACTION_SNOOZE, REQ_SNOOZE_BTN + notificationId(slot), slot))
            .build()
        NotificationManagerCompat.from(context).notify(notificationId(slot), n)
    }

    companion object {
        const val CHANNEL_ID = "doses"
        const val ACTION_DUE = "com.mayank.medremind.DOSE_DUE"
        const val ACTION_TAKEN = "com.mayank.medremind.DOSE_TAKEN"
        const val ACTION_SNOOZE = "com.mayank.medremind.DOSE_SNOOZE"
        const val ACTION_SNOOZED = "com.mayank.medremind.DOSE_SNOOZED"
        private const val EXTRA_DAY = "day"
        private const val EXTRA_MINUTE = "minute"
        private const val REQ_NEXT = 1
        private const val REQ_SNOOZE = 2
        private const val REQ_TAKEN = 100_000
        private const val REQ_SNOOZE_BTN = 200_000
        const val SNOOZE_MIN = 10L

        /** One notification per dose time of the day. */
        fun notificationId(slot: LocalDateTime) = 2000 + slot.hour * 60 + slot.minute

        fun createChannel(context: Context) {
            val ctx = Notifier.localized(context)
            val ch = NotificationChannel(CHANNEL_ID, ctx.getString(R.string.dose_channel), NotificationManager.IMPORTANCE_HIGH)
            ch.description = ctx.getString(R.string.dose_channel_desc)
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }
}

/** Dose alarms, notification buttons, and re-planning after a restart, time change or exact-alarm permission change. */
class DoseReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val done = goAsync()
        val app = context.applicationContext as AppMain
        CoroutineScope(Dispatchers.Default).launch {
            try { app.container.doses.handle(intent) } finally { done.finish() }
        }
    }
}
