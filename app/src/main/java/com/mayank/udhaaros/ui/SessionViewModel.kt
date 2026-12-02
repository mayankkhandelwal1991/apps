package com.mayank.udhaaros.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.data.prefs.AppPreferences
import com.mayank.udhaaros.data.repo.AuthRepository
import com.mayank.udhaaros.data.repo.ProfileRepository
import com.mayank.udhaaros.domain.ShopProfile
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data class SignedOut(val introSeen: Boolean) : SessionState
    data class NeedsProfile(val uid: String, val phone: String) : SessionState
    data class Ready(val profile: ShopProfile) : SessionState
    data class Error(val messageRes: Int) : SessionState
}

/** Decides which part of the app to show: welcome/login, onboarding, or the main app. */
@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModel(
    private val auth: AuthRepository,
    private val profiles: ProfileRepository,
    private val introSeen: Flow<Boolean>,
    private val setIntroSeen: suspend () -> Unit,
) : ViewModel() {
    constructor(auth: AuthRepository, profiles: ProfileRepository, prefs: AppPreferences) :
        this(auth, profiles, prefs.hasSeenIntro, prefs::setIntroSeen)


    private val retry = MutableStateFlow(0)

    val state: StateFlow<SessionState> = retry.flatMapLatest {
        auth.uid.distinctUntilChanged().flatMapLatest { uid ->
            if (uid == null) introSeen.map { SessionState.SignedOut(it) }
            else profiles.observeProfile(uid).map { p ->
                p?.let { SessionState.Ready(it) } ?: SessionState.NeedsProfile(uid, auth.currentPhone.orEmpty())
            }.catch { emit(SessionState.Error(it.toMessageRes())) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionState.Loading)

    fun retry() { retry.value++ }

    fun markIntroSeen() { viewModelScope.launch { setIntroSeen() } }

    fun signOut() = auth.signOut()
}
