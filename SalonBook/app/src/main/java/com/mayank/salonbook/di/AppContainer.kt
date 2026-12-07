package com.mayank.salonbook.di

import android.content.Context
import com.mayank.salonbook.data.SalonBackup
import com.mayank.salonbook.data.SalonReminders
import com.mayank.salonbook.data.SalonRepository
import com.mayank.salonbook.data.db.AppDatabase
import com.mayank.salonbook.data.prefs.DataStorePreferences
import com.mayank.salonbook.data.prefs.PreferenceStore
import com.mayank.salonbook.reminders.ReminderControl
import com.mayank.salonbook.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = SalonRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = SalonBackup(repository)
    val recordCount = repository.visitCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, SalonReminders(repository))
}
