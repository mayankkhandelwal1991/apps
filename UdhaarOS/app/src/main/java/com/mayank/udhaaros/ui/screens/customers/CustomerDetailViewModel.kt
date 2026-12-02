package com.mayank.udhaaros.ui.screens.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.R
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.LedgerMath
import com.mayank.udhaaros.domain.LedgerTxn
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CustomerDetailUiState {
    data object Loading : CustomerDetailUiState
    data object NotFound : CustomerDetailUiState
    data class Content(val customer: Customer, val txns: List<LedgerTxn>) : CustomerDetailUiState
    data class Error(val messageRes: Int) : CustomerDetailUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class CustomerDetailViewModel(private val repo: LedgerRepository, private val customerId: String) : ViewModel() {
    private val retry = MutableStateFlow(0)
    private val _messages = Channel<Int>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    val state: StateFlow<CustomerDetailUiState> = retry.flatMapLatest {
        combine(repo.observeCustomer(customerId), repo.observeCustomerTxns(customerId)) { c, txns ->
            when {
                c == null || c.archived -> CustomerDetailUiState.NotFound
                else -> CustomerDetailUiState.Content(c, txns)
            }
        }.catch { emit(CustomerDetailUiState.Error(it.toMessageRes())) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CustomerDetailUiState.Loading)

    fun retry() { retry.value++ }

    fun reverse(txn: LedgerTxn, reason: String) {
        if (LedgerMath.reversalBlocker(txn) != null) { _messages.trySend(R.string.txn_cannot_reverse); return }
        viewModelScope.launch {
            try {
                repo.reverseEntry(txn, reason)
                _messages.send(R.string.txn_reversed_done)
            } catch (e: Exception) {
                _messages.send(e.toMessageRes())
            }
        }
    }
}
