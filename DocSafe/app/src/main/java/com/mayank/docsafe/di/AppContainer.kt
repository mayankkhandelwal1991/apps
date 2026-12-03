package com.mayank.docsafe.di

import android.content.Context
import com.mayank.docsafe.data.DocBackup
import com.mayank.docsafe.data.DocReminders
import com.mayank.docsafe.data.DocRepository
import com.mayank.docsafe.data.PhotoStore
import com.mayank.docsafe.data.db.AppDatabase
import com.mayank.docsafe.data.prefs.DataStorePreferences
import com.mayank.docsafe.data.prefs.PreferenceStore
import com.mayank.docsafe.lock.AppLock
import com.mayank.docsafe.reminders.ReminderControl
import com.mayank.docsafe.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val photos = PhotoStore(context.applicationContext)
    val repository = DocRepository(database.dao(), photos)
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = DocBackup(repository)
    val recordCount = repository.docCount
    val lock = AppLock(context.applicationContext)
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, DocReminders(repository))
}
