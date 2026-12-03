package com.mayank.padhaiplan.di

import android.content.Context
import com.mayank.padhaiplan.data.StudyBackup
import com.mayank.padhaiplan.data.StudyReminders
import com.mayank.padhaiplan.data.StudyRepository
import com.mayank.padhaiplan.data.db.AppDatabase
import com.mayank.padhaiplan.data.prefs.DataStorePreferences
import com.mayank.padhaiplan.data.prefs.PreferenceStore
import com.mayank.padhaiplan.reminders.ReminderControl
import com.mayank.padhaiplan.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = StudyRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = StudyBackup(repository)
    val recordCount = repository.subjectCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, StudyReminders(repository))
}
