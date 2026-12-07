package com.mayank.shaadiplanner.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mayank.shaadiplanner.AppMain
import com.mayank.shaadiplanner.data.prefs.PreferenceStore
import com.mayank.shaadiplanner.data.prefs.Prefs
import com.mayank.shaadiplanner.di.AppContainer
import com.mayank.shaadiplanner.domain.BackupSource
import com.mayank.shaadiplanner.reminders.ReminderControl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

val WhileSubscribed = SharingStarted.WhileSubscribed(5_000)

@Composable
fun container(): AppContainer = (LocalContext.current.applicationContext as AppMain).container

/** ViewModel built from the app container, surviving configuration changes. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(key: String? = null, crossinline create: (AppContainer) -> VM): VM {
    val c = container()
    return viewModel(key = key, factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = create(c) as T
    })
}

class RootViewModel(private val prefs: PreferenceStore) : ViewModel() {
    /** null while loading. */
    val prefsState: StateFlow<Prefs?> = prefs.prefs.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    fun finishOnboarding() = viewModelScope.launch { prefs.setOnboarded() }
}

sealed interface SettingsEvent {
    data class Exported(val count: Int) : SettingsEvent
    data class Imported(val count: Int, val skipped: Int) : SettingsEvent
    data object ImportFailed : SettingsEvent
    data class Reminded(val count: Int) : SettingsEvent
    data object NotificationsBlocked : SettingsEvent
}

data class SettingsState(val prefs: Prefs = Prefs(), val recordCount: Int = 0, val event: SettingsEvent? = null)

/** Language, reminders, backup / restore: the same in every app. [recordCount] enables "Save backup". */
class SettingsViewModel(
    private val prefs: PreferenceStore,
    private val reminders: ReminderControl,
    private val backup: BackupSource,
    recordCount: Flow<Int>,
) : ViewModel() {
    private val event = MutableStateFlow<SettingsEvent?>(null)

    val state: StateFlow<SettingsState> = combine(prefs.prefs, recordCount, event) { p, c, e -> SettingsState(p, c, e) }
        .stateIn(viewModelScope, WhileSubscribed, SettingsState())

    fun consumeEvent() { event.value = null }

    fun setReminders(on: Boolean, hour: Int) = viewModelScope.launch {
        prefs.setReminders(on, hour)
        reminders.schedule(on, hour, replace = true)
    }

    fun remindNow() = viewModelScope.launch {
        if (!reminders.canNotify()) { event.value = SettingsEvent.NotificationsBlocked; return@launch }
        event.value = SettingsEvent.Reminded(reminders.remindNow(force = true))
    }

    suspend fun exportCsv(): String {
        val (text, count) = backup.export()
        event.value = SettingsEvent.Exported(count)
        return text
    }

    fun importCsv(text: String) = viewModelScope.launch {
        val r = runCatching { backup.import(text) }.getOrNull()
        event.value = if (r == null) SettingsEvent.ImportFailed else SettingsEvent.Imported(r.first, r.second)
    }
}
