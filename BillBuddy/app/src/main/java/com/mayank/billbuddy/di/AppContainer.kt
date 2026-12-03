package com.mayank.billbuddy.di

import android.content.Context
import com.mayank.billbuddy.data.BillRepository
import com.mayank.billbuddy.data.RoomBillRepository
import com.mayank.billbuddy.data.db.AppDatabase
import com.mayank.billbuddy.data.prefs.DataStorePreferences
import com.mayank.billbuddy.data.prefs.PreferenceStore
import com.mayank.billbuddy.reminders.ReminderControl
import com.mayank.billbuddy.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository: BillRepository = RoomBillRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val reminders: ReminderControl = WorkReminders(context.applicationContext, repository, preferences, clock)
}
