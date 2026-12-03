package com.mayank.dukaanos.di

import android.content.Context
import com.mayank.dukaanos.data.LowStockReminders
import com.mayank.dukaanos.data.ShopBackup
import com.mayank.dukaanos.data.ShopInfo
import com.mayank.dukaanos.data.ShopRepository
import com.mayank.dukaanos.data.db.AppDatabase
import com.mayank.dukaanos.data.prefs.DataStorePreferences
import com.mayank.dukaanos.data.prefs.PreferenceStore
import com.mayank.dukaanos.reminders.ReminderControl
import com.mayank.dukaanos.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = ShopRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val shop = ShopInfo(context.applicationContext)
    val backup = ShopBackup(repository)
    val recordCount = repository.recordCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, LowStockReminders(repository))
}
