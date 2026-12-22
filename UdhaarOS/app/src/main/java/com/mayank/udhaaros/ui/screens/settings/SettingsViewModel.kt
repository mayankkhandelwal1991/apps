package com.mayank.udhaaros.ui.screens.settings

import com.mayank.udhaaros.domain.Money
import kotlinx.coroutines.flow.first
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

    /** All customers and entries as CSV (opens in Excel / Google Sheets), for the Google Drive copy. */
    suspend fun exportCsv(): String {
        val customers = ledger.observeCustomers().first()
        val txns = ledger.txnsBetween(0, Long.MAX_VALUE).sortedBy { it.occurredAtMillis }
        val fmt = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        fun day(ms: Long) = java.time.Instant.ofEpochMilli(ms).atZone(java.time.ZoneId.systemDefault()).format(fmt)
        fun esc(s: String): String {
            val safe = if (s.isNotEmpty() && s[0] in "=+-@") "'$s" else s
            return if (safe.any { it == ',' || it == '"' || it == '\n' }) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
        }
        return buildString {
            append("# UdhaarOS export,").append(day(System.currentTimeMillis())).append('\n')
            append("customer,phone,address,balance\n")
            customers.sortedBy { it.name.lowercase() }.forEach { c ->
                append(listOf(c.name, c.phone, c.address, Money.toEditable(c.balancePaise)).joinToString(",") { esc(it) }).append('\n')
            }
            append('\n').append("date,customer,type,amount,note,status\n")
            txns.forEach { t ->
                val status = when { t.isReversal -> "cancel entry"; t.isReversed -> "deleted/edited"; else -> "" }
                append(listOf(day(t.occurredAtMillis), t.customerName, t.type.name, Money.toEditable(t.amountPaise), t.note, status).joinToString(",") { esc(it) }).append('\n')
            }
        }
    }
}
