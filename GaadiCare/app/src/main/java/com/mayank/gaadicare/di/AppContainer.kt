package com.mayank.gaadicare.di

import android.content.Context
import com.mayank.gaadicare.data.GarageBackup
import com.mayank.gaadicare.data.GarageReminders
import com.mayank.gaadicare.data.GarageRepository
import com.mayank.gaadicare.data.db.AppDatabase
import com.mayank.gaadicare.data.prefs.DataStorePreferences
import com.mayank.gaadicare.data.prefs.PreferenceStore
import com.mayank.gaadicare.reminders.ReminderControl
import com.mayank.gaadicare.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = GarageRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = GarageBackup(repository)
    val recordCount = repository.vehicleCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, GarageReminders(repository))
}
