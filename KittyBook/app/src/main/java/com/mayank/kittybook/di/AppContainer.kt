package com.mayank.kittybook.di

import android.content.Context
import com.mayank.kittybook.data.KittyBackup
import com.mayank.kittybook.data.KittyReminders
import com.mayank.kittybook.data.KittyRepository
import com.mayank.kittybook.data.db.AppDatabase
import com.mayank.kittybook.data.prefs.DataStorePreferences
import com.mayank.kittybook.data.prefs.PreferenceStore
import com.mayank.kittybook.reminders.ReminderControl
import com.mayank.kittybook.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = KittyRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = KittyBackup(repository)
    val recordCount = repository.groupCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, KittyReminders(repository))
}
