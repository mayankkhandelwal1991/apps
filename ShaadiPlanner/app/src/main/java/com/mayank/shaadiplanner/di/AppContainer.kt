package com.mayank.shaadiplanner.di

import android.content.Context
import com.mayank.shaadiplanner.data.PlannerBackup
import com.mayank.shaadiplanner.data.PlannerReminders
import com.mayank.shaadiplanner.data.PlannerRepository
import com.mayank.shaadiplanner.data.db.AppDatabase
import com.mayank.shaadiplanner.data.prefs.DataStorePreferences
import com.mayank.shaadiplanner.data.prefs.PreferenceStore
import com.mayank.shaadiplanner.reminders.ReminderControl
import com.mayank.shaadiplanner.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = PlannerRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = PlannerBackup(repository)
    val recordCount = repository.count
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, PlannerReminders(repository))
}
