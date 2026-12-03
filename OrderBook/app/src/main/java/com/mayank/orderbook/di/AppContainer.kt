package com.mayank.orderbook.di

import android.content.Context
import com.mayank.orderbook.data.OrderBackup
import com.mayank.orderbook.data.OrderReminders
import com.mayank.orderbook.data.OrderRepository
import com.mayank.orderbook.data.db.AppDatabase
import com.mayank.orderbook.data.prefs.DataStorePreferences
import com.mayank.orderbook.data.prefs.PreferenceStore
import com.mayank.orderbook.reminders.ReminderControl
import com.mayank.orderbook.reminders.WorkReminders
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository = OrderRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
    val backup = OrderBackup(repository)
    val recordCount = repository.orderCount
    val reminders: ReminderControl = WorkReminders(context.applicationContext, preferences, clock, OrderReminders(repository))
}
