package com.mayank.doodhhisaab.di

import android.content.Context
import com.mayank.doodhhisaab.data.HisaabBackup
import com.mayank.doodhhisaab.data.HisaabReminders
import com.mayank.doodhhisaab.data.HisaabRepository
import com.mayank.doodhhisaab.data.db.AppDatabase
import com.mayank.doodhhisaab.data.prefs.DataStorePreferences
import com.mayank.doodhhisaab.data.prefs.PreferenceStore
import com.mayank.doodhhisaab.reminders.ReminderControl
import com.mayank.doodhhisaab.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = HisaabRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = HisaabBackup(repository)
    val recordCount = repository.serviceCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, HisaabReminders(repository))
}
