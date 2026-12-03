package com.mayank.kiraayabook.di

import android.content.Context
import com.mayank.kiraayabook.data.RentBackup
import com.mayank.kiraayabook.data.RentReminders
import com.mayank.kiraayabook.data.RentRepository
import com.mayank.kiraayabook.data.db.AppDatabase
import com.mayank.kiraayabook.data.prefs.DataStorePreferences
import com.mayank.kiraayabook.data.prefs.PreferenceStore
import com.mayank.kiraayabook.reminders.ReminderControl
import com.mayank.kiraayabook.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = RentRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = RentBackup(repository)
    val recordCount = repository.tenantCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, RentReminders(repository))
}
