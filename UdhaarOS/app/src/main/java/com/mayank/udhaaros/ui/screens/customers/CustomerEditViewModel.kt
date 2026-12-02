package com.mayank.udhaaros.ui.screens.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.Validators
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CustomerEditUiState(
    val loading: Boolean = false,
    val isNew: Boolean = true,
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val nameErrorRes: Int? = null,
    val phoneErrorRes: Int? = null,
    val addressErrorRes: Int? = null,
    val saving: Boolean = false,
    val errorRes: Int? = null,
    val balancePaise: Long = 0,
    /** id of the created/updated customer once saved. */
    val savedId: String? = null,
    val deleted: Boolean = false,
)

class CustomerEditViewModel(private val repo: LedgerRepository, private val customerId: String?) : ViewModel() {
    private val _state = MutableStateFlow(CustomerEditUiState(loading = customerId != null, isNew = customerId == null))
    val state: StateFlow<CustomerEditUiState> = _state.asStateFlow()

    init {
        if (customerId != null) viewModelScope.launch {
            try {
                val c: Customer? = repo.observeCustomer(customerId).firstOrNull()
                _state.update {
                    if (c == null) it.copy(loading = false, errorRes = com.mayank.udhaaros.R.string.customer_not_found)
                    else it.copy(loading = false, name = c.name, phone = c.phone, address = c.address, balancePaise = c.balancePaise)
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, errorRes = e.toMessageRes()) }
            }
        }
    }

    fun onName(v: String) = _state.update { it.copy(name = v.take(Validators.NAME_MAX), nameErrorRes = null) }
    fun onPhone(v: String) = _state.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(16), phoneErrorRes = null) }
    fun onAddress(v: String) = _state.update { it.copy(address = v.take(Validators.ADDRESS_MAX), addressErrorRes = null) }

    fun save() {
        val s = _state.value
        val nErr = Validators.name(s.name)
        val pErr = Validators.customerPhone(s.phone)
        val aErr = Validators.optional(s.address, Validators.ADDRESS_MAX)
        if (nErr != null || pErr != null || aErr != null) {
            _state.update { it.copy(nameErrorRes = nErr?.toMessageRes(), phoneErrorRes = pErr?.toMessageRes(), addressErrorRes = aErr?.toMessageRes()) }
            return
        }
        _state.update { it.copy(saving = true, errorRes = null) }
        viewModelScope.launch {
            try {
                val id = if (customerId == null) repo.addCustomer(s.name, s.phone, s.address)
                else { repo.updateCustomer(customerId, s.name, s.phone, s.address); customerId }
                _state.update { it.copy(saving = false, savedId = id) }
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, errorRes = e.toMessageRes()) }
            }
        }
    }

    /** Soft delete: the customer is hidden; ledger history stays intact for audit. */
    fun delete() {
        val id = customerId ?: return
        _state.update { it.copy(saving = true, errorRes = null) }
        viewModelScope.launch {
            try {
                repo.archiveCustomer(id)
                _state.update { it.copy(saving = false, deleted = true) }
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, errorRes = e.toMessageRes()) }
            }
        }
    }
}
