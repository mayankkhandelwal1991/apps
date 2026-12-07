package com.mayank.gymdesk.di

import android.content.Context
import com.mayank.gymdesk.data.GymBackup
import com.mayank.gymdesk.data.GymReminders
import com.mayank.gymdesk.data.GymRepository
import com.mayank.gymdesk.data.db.AppDatabase
import com.mayank.gymdesk.data.prefs.DataStorePreferences
import com.mayank.gymdesk.data.prefs.PreferenceStore
import com.mayank.gymdesk.reminders.ReminderControl
import com.mayank.gymdesk.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = GymRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = GymBackup(repository)
    val recordCount = repository.memberCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, GymReminders(repository))
}
