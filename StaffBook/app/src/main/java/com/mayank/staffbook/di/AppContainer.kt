package com.mayank.staffbook.di

import android.content.Context
import com.mayank.staffbook.data.StaffBackup
import com.mayank.staffbook.data.StaffReminders
import com.mayank.staffbook.data.StaffRepository
import com.mayank.staffbook.data.db.AppDatabase
import com.mayank.staffbook.data.prefs.DataStorePreferences
import com.mayank.staffbook.data.prefs.PreferenceStore
import com.mayank.staffbook.reminders.ReminderControl
import com.mayank.staffbook.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = StaffRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = StaffBackup(repository)
    val recordCount = repository.staffCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, StaffReminders(repository))
}
