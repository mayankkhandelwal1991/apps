package com.mayank.medremind.di

import android.content.Context
import com.mayank.medremind.data.MedBackup
import com.mayank.medremind.data.MedReminders
import com.mayank.medremind.data.MedRepository
import com.mayank.medremind.data.db.AppDatabase
import com.mayank.medremind.data.prefs.DataStorePreferences
import com.mayank.medremind.data.prefs.PreferenceStore
import com.mayank.medremind.reminders.DoseAlarms
import com.mayank.medremind.reminders.ReminderControl
import com.mayank.medremind.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = MedRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = MedBackup(repository)
    val recordCount = repository.medicineCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, MedReminders(repository))
    val doses = DoseAlarms(context.applicationContext, repository, clock)
}
