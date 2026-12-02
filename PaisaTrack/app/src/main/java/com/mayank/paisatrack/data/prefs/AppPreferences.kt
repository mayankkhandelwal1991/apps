package com.mayank.paisatrack.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Prefs(val onboarded: Boolean, val members: List<String>)

interface PreferenceStore {
    val prefs: Flow<Prefs>
    suspend fun setOnboarded()
    suspend fun setMembers(members: List<String>)
}

private val Context.dataStore by preferencesDataStore("paisatrack_prefs")

class DataStorePreferences(private val context: Context) : PreferenceStore {
    private val onboardedKey = booleanPreferencesKey("onboarded")
    private val membersKey = stringPreferencesKey("members")

    override val prefs: Flow<Prefs> = context.dataStore.data.map { p ->
        Prefs(p[onboardedKey] ?: false, p[membersKey].orEmpty().split('\n').filter { it.isNotBlank() })
    }

    override suspend fun setOnboarded() { context.dataStore.edit { it[onboardedKey] = true } }
    override suspend fun setMembers(members: List<String>) { context.dataStore.edit { it[membersKey] = members.joinToString("\n") } }

    /** Tests only: back to a fresh install. */
    suspend fun clearAll() { context.dataStore.edit { it.clear() } }
}
