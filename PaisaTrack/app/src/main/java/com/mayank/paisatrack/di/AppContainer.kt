package com.mayank.paisatrack.di

import android.content.Context
import com.mayank.paisatrack.data.ExpenseRepository
import com.mayank.paisatrack.data.RoomExpenseRepository
import com.mayank.paisatrack.data.db.AppDatabase
import com.mayank.paisatrack.data.prefs.DataStorePreferences
import com.mayank.paisatrack.data.prefs.PreferenceStore
import java.time.Clock

/** Manual dependency container; everything is on the phone, nothing goes over the network. */
class AppContainer(context: Context, inMemoryDb: Boolean = false, val clock: Clock = Clock.systemDefaultZone()) {
    val database: AppDatabase = AppDatabase.create(context, inMemoryDb)
    val repository: ExpenseRepository = RoomExpenseRepository(database.dao())
    val preferences: PreferenceStore = DataStorePreferences(context)
}
