package com.mayank.tuitionfees.di

import android.content.Context
import com.mayank.tuitionfees.data.TuitionBackup
import com.mayank.tuitionfees.data.TuitionReminders
import com.mayank.tuitionfees.data.TuitionRepository
import com.mayank.tuitionfees.data.db.AppDatabase
import com.mayank.tuitionfees.data.prefs.DataStorePreferences
import com.mayank.tuitionfees.data.prefs.PreferenceStore
import com.mayank.tuitionfees.reminders.ReminderControl
import com.mayank.tuitionfees.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = TuitionRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = TuitionBackup(repository)
    val recordCount = repository.studentCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, TuitionReminders(repository))
}
