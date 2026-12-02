package com.mayank.udhaaros.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.data.repo.ProfileRepository
import com.mayank.udhaaros.data.repo.WriteResult
import com.mayank.udhaaros.domain.ShopProfile
import com.mayank.udhaaros.domain.Validators
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val ownerName: String = "",
    val shopName: String = "",
    val ownerErrorRes: Int? = null,
    val shopErrorRes: Int? = null,
    val saving: Boolean = false,
    val errorRes: Int? = null,
    val saved: WriteResult? = null,
)

/** Shop profile create (onboarding) and edit (settings). */
class ProfileViewModel(
    private val repo: ProfileRepository,
    private val uid: String,
    private val phone: String,
    initial: ShopProfile? = null,
) : ViewModel() {
    private val language = initial?.language ?: "en"
    private val _state = MutableStateFlow(ProfileUiState(ownerName = initial?.ownerName.orEmpty(), shopName = initial?.shopName.orEmpty()))
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    fun onOwner(v: String) = _state.update { it.copy(ownerName = v.take(Validators.NAME_MAX), ownerErrorRes = null) }
    fun onShop(v: String) = _state.update { it.copy(shopName = v.take(Validators.SHOP_MAX), shopErrorRes = null) }

    fun save(languageTag: String = language) {
        val s = _state.value
        val oErr = Validators.name(s.ownerName)
        val sErr = Validators.name(s.shopName, Validators.SHOP_MAX)
        if (oErr != null || sErr != null) {
            _state.update { it.copy(ownerErrorRes = oErr?.toMessageRes(), shopErrorRes = sErr?.toMessageRes()) }
            return
        }
        _state.update { it.copy(saving = true, errorRes = null) }
        viewModelScope.launch {
            try {
                val r = repo.saveProfile(ShopProfile(uid, s.ownerName.trim(), s.shopName.trim(), phone, languageTag))
                _state.update { it.copy(saving = false, saved = r) }
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, errorRes = e.toMessageRes()) }
            }
        }
    }

    fun consumeSaved() = _state.update { it.copy(saved = null) }
}
