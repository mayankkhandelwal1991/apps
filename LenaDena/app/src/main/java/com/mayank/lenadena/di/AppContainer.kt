package com.mayank.lenadena.di

import android.content.Context
import com.mayank.lenadena.data.LedgerBackup
import com.mayank.lenadena.data.LedgerReminders
import com.mayank.lenadena.data.LedgerRepository
import com.mayank.lenadena.data.db.AppDatabase
import com.mayank.lenadena.data.prefs.DataStorePreferences
import com.mayank.lenadena.data.prefs.PreferenceStore
import com.mayank.lenadena.reminders.ReminderControl
import com.mayank.lenadena.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = LedgerRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = LedgerBackup(repository)
    val recordCount = repository.count
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, LedgerReminders(repository))
}
