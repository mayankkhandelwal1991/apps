package com.mayank.followup.di

import android.content.Context
import com.mayank.followup.data.FollowUpBackup
import com.mayank.followup.data.FollowUpReminders
import com.mayank.followup.data.LeadRepository
import com.mayank.followup.data.db.AppDatabase
import com.mayank.followup.data.prefs.DataStorePreferences
import com.mayank.followup.data.prefs.PreferenceStore
import com.mayank.followup.reminders.ReminderControl
import com.mayank.followup.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = LeadRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = FollowUpBackup(repository)
    val recordCount = repository.leadCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, FollowUpReminders(repository))
}
