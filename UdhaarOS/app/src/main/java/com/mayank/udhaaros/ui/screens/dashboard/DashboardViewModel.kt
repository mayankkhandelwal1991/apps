package com.mayank.udhaaros.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.domain.LedgerTxn
import com.mayank.udhaaros.domain.ReportCalculator
import com.mayank.udhaaros.domain.ShopTotals
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Content(val totals: ShopTotals, val recent: List<LedgerTxn>) : DashboardUiState
    data class Error(val messageRes: Int) : DashboardUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(private val repo: LedgerRepository) : ViewModel() {
    private val retry = MutableStateFlow(0)
    val state: StateFlow<DashboardUiState> = retry.flatMapLatest {
        combine(repo.observeCustomers(), repo.observeRecentTxns(16)) { customers, recent ->
            // Deleted / edited entries (cancelled pairs) are not "recent activity".
            val visible = recent.filter { !it.isReversed && !it.isReversal }.take(8)
            DashboardUiState.Content(ReportCalculator.shopTotals(customers), visible) as DashboardUiState
        }.catch { emit(DashboardUiState.Error(it.toMessageRes())) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState.Loading)

    fun retry() { retry.value++ }
}
