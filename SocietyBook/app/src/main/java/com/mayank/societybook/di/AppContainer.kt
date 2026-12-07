package com.mayank.societybook.di

import android.content.Context
import com.mayank.societybook.data.SocietyBackup
import com.mayank.societybook.data.SocietyReminders
import com.mayank.societybook.data.SocietyRepository
import com.mayank.societybook.data.db.AppDatabase
import com.mayank.societybook.data.prefs.DataStorePreferences
import com.mayank.societybook.data.prefs.PreferenceStore
import com.mayank.societybook.reminders.ReminderControl
import com.mayank.societybook.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = SocietyRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = SocietyBackup(repository)
    val recordCount = repository.flatCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, SocietyReminders(repository))
}
