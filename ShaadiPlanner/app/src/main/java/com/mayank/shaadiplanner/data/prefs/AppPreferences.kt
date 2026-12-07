package com.mayank.shaadiplanner.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [reminderHour] is the hour of day (0-23) for the daily reminder. [lastRemindedDay] is an epoch day. */
data class Prefs(
    val onboarded: Boolean = false,
    val remindersOn: Boolean = true,
    val reminderHour: Int = DEFAULT_HOUR,
    val lastRemindedDay: Long = -1,
) {
    companion object {
        const val DEFAULT_HOUR = 9
        val HOURS = listOf(8, 10, 13, 18, 21)
    }
}

interface PreferenceStore {
    val prefs: Flow<Prefs>
    suspend fun setOnboarded()
    suspend fun setReminders(on: Boolean, hour: Int)
    suspend fun setLastReminded(epochDay: Long)
}

private val Context.dataStore by preferencesDataStore("shaadiplanner_prefs")

class DataStorePreferences(private val context: Context) : PreferenceStore {
    private val onboardedKey = booleanPreferencesKey("onboarded")
    private val remindersKey = booleanPreferencesKey("reminders_on")
    private val hourKey = intPreferencesKey("reminder_hour")
    private val lastKey = longPreferencesKey("last_reminded_day")

    override val prefs: Flow<Prefs> = context.dataStore.data.map { p ->
        Prefs(p[onboardedKey] ?: false, p[remindersKey] ?: true, p[hourKey] ?: Prefs.DEFAULT_HOUR, p[lastKey] ?: -1)
    }

    override suspend fun setOnboarded() { context.dataStore.edit { it[onboardedKey] = true } }
    override suspend fun setReminders(on: Boolean, hour: Int) {
        context.dataStore.edit { it[remindersKey] = on; it[hourKey] = hour.coerceIn(0, 23) }
    }
    override suspend fun setLastReminded(epochDay: Long) { context.dataStore.edit { it[lastKey] = epochDay } }

    /** Tests only: back to a fresh install. */
    suspend fun clearAll() { context.dataStore.edit { it.clear() } }
}
