package com.mayank.tiffinbook.di

import android.content.Context
import com.mayank.tiffinbook.data.TiffinBackup
import com.mayank.tiffinbook.data.TiffinReminders
import com.mayank.tiffinbook.data.TiffinRepository
import com.mayank.tiffinbook.data.db.AppDatabase
import com.mayank.tiffinbook.data.prefs.DataStorePreferences
import com.mayank.tiffinbook.data.prefs.PreferenceStore
import com.mayank.tiffinbook.reminders.ReminderControl
import com.mayank.tiffinbook.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = TiffinRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = TiffinBackup(repository)
    val recordCount = repository.customerCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, TiffinReminders(repository))
}
