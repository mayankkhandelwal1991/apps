package com.mayank.udhaaros.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "udhaaros_prefs")

/** Small device-local preferences (no financial data is stored here). */
class AppPreferences(private val context: Context) {
    private val introSeen = booleanPreferencesKey("intro_seen")

    val hasSeenIntro: Flow<Boolean> = context.dataStore.data.map { it[introSeen] ?: false }

    suspend fun setIntroSeen() {
        context.dataStore.edit { it[introSeen] = true }
    }
}
