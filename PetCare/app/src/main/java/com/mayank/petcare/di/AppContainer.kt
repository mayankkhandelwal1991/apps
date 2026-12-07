package com.mayank.petcare.di

import android.content.Context
import com.mayank.petcare.data.PetBackup
import com.mayank.petcare.data.PetReminders
import com.mayank.petcare.data.PetRepository
import com.mayank.petcare.data.db.AppDatabase
import com.mayank.petcare.data.prefs.DataStorePreferences
import com.mayank.petcare.data.prefs.PreferenceStore
import com.mayank.petcare.reminders.ReminderControl
import com.mayank.petcare.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = PetRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = PetBackup(repository)
    val recordCount = repository.count
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, PetReminders(repository))
}
