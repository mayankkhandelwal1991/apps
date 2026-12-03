package com.mayank.billbuddy

import android.app.NotificationManager
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.domain.Repeat
import com.mayank.billbuddy.reminders.Notifier
import com.mayank.billbuddy.reminders.ReminderWorker
import com.mayank.billbuddy.reminders.WorkReminders
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

/** The daily reminder: which bills it lists, once a day, the worker and its schedule. */
@RunWith(AndroidJUnit4::class)
class ReminderTest {
    private val ctx: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val nm = ctx.getSystemService(NotificationManager::class.java)
    private val zone = ZoneId.systemDefault()
    private val today = LocalDate.of(2026, 12, 3)
    private val clock = Clock.fixed(today.atTime(9, 0).atZone(zone).toInstant(), zone)

    @Before fun english() { TestSupport.setLocale("en"); nm.cancelAll() }
    @After fun clean() = nm.cancelAll()

    private fun posted() = nm.activeNotifications.filter { it.id == Notifier.NOTIFICATION_ID }

    @Test fun lists_due_bills_once_a_day() = runBlocking {
        val c = TestSupport.freshApp(clock = clock)
        c.repository.save(Bill(0, "Home electricity", BillKind.ELECTRICITY, 1840_00, today.minusDays(1), Repeat.MONTHLY))
        c.repository.save(Bill(0, "Mobile", BillKind.MOBILE, 399_00, today.plusDays(2), Repeat.MONTHLY, remindDaysBefore = 3))
        c.repository.save(Bill(0, "Rent", BillKind.RENT, 18000_00, today.plusDays(10), Repeat.MONTHLY))

        assertEquals(2, c.reminders.remindNow(force = false))
        val n = posted().single().notification
        assertEquals("Bills to pay soon: 2", n.extras.getString("android.title"))
        val lines = n.extras.getCharSequenceArray("android.textLines")!!.map { it.toString() }
        assertEquals(listOf("Home electricity · ₹1,840 · Overdue by 1 day", "Mobile · ₹399 · Due in 2 days"), lines)
        assertEquals(today.toEpochDay(), c.preferences.prefs.first().lastRemindedDay)

        nm.cancelAll()
        for (i in 0 until 20) { if (posted().isEmpty()) break; Thread.sleep(100) }
        assertEquals("second run the same day posts nothing", 0, c.reminders.remindNow(force = false))
        assertTrue(posted().isEmpty())
        assertEquals("forced (Settings button) posts again", 2, c.reminders.remindNow(force = true))
        for (i in 0 until 20) { if (posted().isNotEmpty()) break; Thread.sleep(100) }
        assertEquals(1, posted().size)
    }

    @Test fun nothing_when_turned_off() = runBlocking {
        val c = TestSupport.freshApp(clock = clock)
        c.repository.save(Bill(0, "Water", BillKind.WATER, 300_00, today, Repeat.MONTHLY))
        c.preferences.setReminders(false, 9)
        assertEquals(0, c.reminders.remindNow(force = false))
        assertTrue(posted().isEmpty())
        assertEquals(-1L, c.preferences.prefs.first().lastRemindedDay)
    }

    @Test fun worker_runs_and_daily_work_is_scheduled() = runBlocking {
        val c = TestSupport.freshApp(clock = clock)
        c.repository.save(Bill(0, "Single bill", BillKind.DTH, 350_00, today, Repeat.MONTHLY))
        val result = TestListenableWorkerBuilder<ReminderWorker>(ctx.applicationContext).build().doWork()
        assertEquals(ListenableWorker.Result.success(), result)
        for (i in 0 until 20) { if (posted().isNotEmpty()) break; Thread.sleep(100) }
        assertEquals("Single bill · ₹350 · Due today", posted().single().notification.extras.getString("android.title"))

        c.reminders.schedule(on = true, hour = 9, replace = true)
        val wm = WorkManager.getInstance(ctx)
        assertEquals(WorkInfo.State.ENQUEUED, wm.getWorkInfosForUniqueWork(WorkReminders.WORK_NAME).get().single().state)
        c.reminders.schedule(on = false, hour = 9, replace = true)
        assertTrue(wm.getWorkInfosForUniqueWork(WorkReminders.WORK_NAME).get().all { it.state == WorkInfo.State.CANCELLED })
        c.reminders.schedule(on = true, hour = 9, replace = false) // leave it scheduled like a normal install
    }
}
