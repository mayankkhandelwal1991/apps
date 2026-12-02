package com.mayank.udhaaros.ui.screens.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.CustomerSort
import com.mayank.udhaaros.domain.ReportCalculator
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CustomersUiState(
    val loading: Boolean = true,
    val all: List<Customer> = emptyList(),
    val visible: List<Customer> = emptyList(),
    val query: String = "",
    val sort: CustomerSort = CustomerSort.RECENT,
    val errorRes: Int? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class CustomersViewModel(private val repo: LedgerRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val sort = MutableStateFlow(CustomerSort.RECENT)
    private val retry = MutableStateFlow(0)

    private val source = retry.flatMapLatest {
        repo.observeCustomers().map { Result.success(it) }.catch { emit(Result.failure(it)) }
    }

    val state: StateFlow<CustomersUiState> = combine(source, query, sort) { res, q, s ->
        res.fold(
            onSuccess = { list ->
                CustomersUiState(false, list, ReportCalculator.sortCustomers(ReportCalculator.search(list, q), s), q, s)
            },
            onFailure = { CustomersUiState(false, query = q, sort = s, errorRes = it.toMessageRes()) }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CustomersUiState())

    fun onQuery(v: String) { query.value = v }
    fun onSort(s: CustomerSort) { sort.value = s }
    fun retry() { retry.value++ }
}
