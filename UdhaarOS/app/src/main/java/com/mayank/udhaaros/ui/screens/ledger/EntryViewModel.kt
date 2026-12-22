package com.mayank.udhaaros.ui.screens.ledger

import com.mayank.udhaaros.domain.LedgerTxn
import kotlinx.coroutines.flow.first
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
    /** The entry being edited (null = a new entry). Saving cancels it and records the corrected one. */
    val editing: LedgerTxn? = null,
) {
    val isEdit: Boolean get() = editing != null

    /** Live preview of the customer's balance if this entry is saved. */
    val balanceAfterPaise: Long?
        get() {
            val c = selected ?: return null
            val amt = Money.parseToPaise(amount) ?: return null
            // When editing, the old amount comes off first.
            val undo = editing?.let { LedgerMath.deltaFor(it.type, it.amountPaise, true).balancePaise } ?: 0L
            return c.balancePaise + undo + LedgerMath.deltaFor(type, amt, false).balancePaise
        }
}

class EntryViewModel(
    private val repo: LedgerRepository,
    type: TxnType,
    private val presetCustomerId: String?,
    /** Id of the entry to edit, or null for a new entry. */
    private val editTxnId: String? = null,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    private val _state = MutableStateFlow(EntryUiState(type = type, occurredAtMillis = clock()))
    val state: StateFlow<EntryUiState> = _state.asStateFlow()

    init {
        if (editTxnId != null && presetCustomerId != null) viewModelScope.launch {
            val t = runCatching { repo.observeCustomerTxns(presetCustomerId).first().find { it.id == editTxnId } }.getOrNull()
            if (t == null || LedgerMath.reversalBlocker(t) != null) _state.update { it.copy(errorRes = R.string.txn_cannot_reverse) }
            else _state.update {
                it.copy(editing = t, amount = Money.toEditable(t.amountPaise), note = t.note, occurredAtMillis = t.occurredAtMillis)
            }
        }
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

    fun onCustomer(c: Customer) = _state.update { if (it.isEdit) it else it.copy(selected = c, customerErrorRes = null) }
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
                val old = s.editing
                if (old != null) {
                    // Edit = cancel the old entry, then record the corrected one (history stays complete).
                    repo.reverseEntry(old, EDITED_NOTE)
                    repo.addEntry(s.selected!!, s.type, paise, s.note, s.occurredAtMillis)
                } else {
                    repo.addEntry(s.selected!!, s.type, paise, s.note, s.occurredAtMillis)
                }
                _state.update { it.copy(saving = false, saved = true) }
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, errorRes = e.toMessageRes()) }
            }
        }
    }

    companion object {
        /** Note stored on the cancel entry made by an edit (the history list hides such pairs). */
        const val EDITED_NOTE = "Edited"
    }
}
