package com.mayank.udhaaros.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.data.repo.AuthRepository
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.data.repo.ProfileRepository
import com.mayank.udhaaros.domain.ShopProfile
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeleteUiState(
    val confirmText: String = "",
    val deleting: Boolean = false,
    val done: Boolean = false,
    val errorRes: Int? = null,
) {
    val confirmed: Boolean get() = confirmText.trim().equals("DELETE", ignoreCase = false)
}

class SettingsViewModel(
    private val auth: AuthRepository,
    private val profiles: ProfileRepository,
    private val ledger: LedgerRepository,
) : ViewModel() {
    private val _delete = MutableStateFlow(DeleteUiState())
    val delete: StateFlow<DeleteUiState> = _delete.asStateFlow()

    /** Mobile number or Google email the user is logged in with. */
    val account: String get() = auth.currentAccount.orEmpty()

    fun saveLanguage(profile: ShopProfile, tag: String) {
        viewModelScope.launch { runCatching { profiles.saveProfile(profile.copy(language = tag)) } }
    }

    fun logout() = auth.signOut()

    fun onConfirmText(v: String) = _delete.update { it.copy(confirmText = v.take(10), errorRes = null) }

    /**
     * Called after the user re-verified their number by OTP. Erases all shop data
     * from Firestore, then the Firebase Auth account itself.
     */
    fun deleteEverything() {
        if (!_delete.value.confirmed || _delete.value.deleting) return
        _delete.update { it.copy(deleting = true, errorRes = null) }
        viewModelScope.launch {
            try {
                ledger.deleteAllShopData()
                auth.deleteAuthUser()
                _delete.update { it.copy(deleting = false, done = true) }
            } catch (e: Exception) {
                _delete.update { it.copy(deleting = false, errorRes = e.toMessageRes()) }
            }
        }
    }
}
