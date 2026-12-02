package com.mayank.udhaaros.ui.screens.ledger

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.R
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.LedgerMath
import com.mayank.udhaaros.domain.Money
import com.mayank.udhaaros.domain.TxnType
import com.mayank.udhaaros.domain.Validators
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EntryUiState(
    val type: TxnType,
    val customers: List<Customer> = emptyList(),
    val customersLoaded: Boolean = false,
    val selected: Customer? = null,
    val amount: String = "",
    val note: String = "",
    val occurredAtMillis: Long,
    val amountErrorRes: Int? = null,
    val customerErrorRes: Int? = null,
    val dateErrorRes: Int? = null,
    val saving: Boolean = false,
    val errorRes: Int? = null,
    val saved: Boolean = false,
) {
    /** Live preview of the customer's balance if this entry is saved. */
    val balanceAfterPaise: Long?
        get() {
            val c = selected ?: return null
            val amt = Money.parseToPaise(amount) ?: return null
            return c.balancePaise + LedgerMath.deltaFor(type, amt, false).balancePaise
        }
}

class EntryViewModel(
    private val repo: LedgerRepository,
    type: TxnType,
    private val presetCustomerId: String?,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    private val _state = MutableStateFlow(EntryUiState(type = type, occurredAtMillis = clock()))
    val state: StateFlow<EntryUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.observeCustomers()
                .catch { e -> _state.update { it.copy(customersLoaded = true, errorRes = e.toMessageRes()) } }
                .collect { list ->
                    _state.update { s ->
                        val sel = s.selected?.let { cur -> list.find { it.id == cur.id } }
                            ?: presetCustomerId?.let { id -> list.find { it.id == id } }
                        s.copy(customers = list.sortedBy { it.name.lowercase() }, customersLoaded = true, selected = sel)
                    }
                }
        }
    }

    fun onCustomer(c: Customer) = _state.update { it.copy(selected = c, customerErrorRes = null) }
    fun onAmount(v: String) = _state.update { it.copy(amount = v.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(14), amountErrorRes = null) }
    fun onNote(v: String) = _state.update { it.copy(note = v.take(Validators.NOTE_MAX)) }
    fun onDateTime(millis: Long) = _state.update { it.copy(occurredAtMillis = millis, dateErrorRes = null) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val paise = Money.parseToPaise(s.amount)
        val dErr = Validators.occurredAt(s.occurredAtMillis, clock())
        val cErr = if (s.selected == null) R.string.val_customer else null
        if (paise == null || dErr != null || cErr != null) {
            _state.update {
                it.copy(
                    amountErrorRes = if (paise == null) R.string.val_amount else null,
                    dateErrorRes = dErr?.toMessageRes(),
                    customerErrorRes = cErr,
                )
            }
            return
        }
        _state.update { it.copy(saving = true, errorRes = null) }
        viewModelScope.launch {
            try {
                repo.addEntry(s.selected!!, s.type, paise, s.note, s.occurredAtMillis)
                _state.update { it.copy(saving = false, saved = true) }
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, errorRes = e.toMessageRes()) }
            }
        }
    }
}
