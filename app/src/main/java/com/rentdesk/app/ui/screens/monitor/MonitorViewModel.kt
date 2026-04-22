package com.rentdesk.app.ui.screens.monitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rentdesk.app.data.model.DashboardSummary
import com.rentdesk.app.data.model.RentFilter
import com.rentdesk.app.data.model.Tenant
import com.rentdesk.app.data.repository.AppwriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class MonitorViewModel @Inject constructor(
    private val repo: AppwriteRepository
) : ViewModel() {

    private val _allTenants    = MutableStateFlow<List<Tenant>>(emptyList())
    private val _filter        = MutableStateFlow(RentFilter.ALL)
    private val _isLoading     = MutableStateFlow(false)
    private val _summary       = MutableStateFlow(DashboardSummary())
    private val _markPaidEvent = MutableSharedFlow<Boolean>()

    val isLoading: StateFlow<Boolean>        = _isLoading.asStateFlow()
    val summary: StateFlow<DashboardSummary> = _summary.asStateFlow()
    val markPaidEvent: SharedFlow<Boolean>   = _markPaidEvent.asSharedFlow()

    /** Reactively filtered tenant list */
    val tenants: StateFlow<List<Tenant>> = combine(
        _allTenants, _filter
    ) { tenants, filter ->
        if (filter == RentFilter.ALL) tenants
        else tenants.filter { it.rentStatus == filter.key }
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun load(brokerId: String) {
        viewModelScope.launch {
            _isLoading.value = true

            val tenantsResult  = repo.getTenants(brokerId)
            val paymentsResult = repo.getAllPayments(brokerId)

            val tenants  = tenantsResult.getOrDefault(emptyList()).toMutableList()
            val payments = paymentsResult.getOrDefault(emptyList())

            val latestByTenant = payments
                .sortedByDescending { it.monthYear }
                .distinctBy { it.tenantId }
                .associateBy { it.tenantId }

            tenants.forEach { tenant ->
                val p = latestByTenant[tenant.id]
                tenant.rentStatus  = p?.status      ?: "pending"
                tenant.amountDue   = if (p?.status != "paid") p?.amount ?: 0 else 0
                tenant.daysOverdue = p?.daysOverdue  ?: 0
            }

            // Sort: overdue first, then pending, then partial, then paid
            val sortOrder = mapOf("overdue" to 0, "pending" to 1, "partial" to 2, "paid" to 3)
            _allTenants.value = tenants.sortedBy { sortOrder[it.rentStatus] ?: 99 }

            _summary.value = DashboardSummary(
                totalTenants = tenants.size,
                paidCount    = tenants.count { it.rentStatus == "paid"    },
                overdueCount = tenants.count { it.rentStatus == "overdue" },
                pendingCount = tenants.count { it.rentStatus == "pending" },
                partialCount = tenants.count { it.rentStatus == "partial" }
            )

            _isLoading.value = false
        }
    }

    fun filter(key: String) {
        _filter.value = RentFilter.fromKey(key)
    }

    fun markPaid(tenant: Tenant) {
        viewModelScope.launch {
            // Find the latest unpaid payment for this tenant
            val paymentsResult = repo.getPaymentsForTenant(tenant.id)
            val unpaid = paymentsResult
                .getOrDefault(emptyList())
                .firstOrNull { it.status != "paid" }
                ?: return@launch

            val today  = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val result = repo.markAsPaid(unpaid.id, today)

            _markPaidEvent.emit(result.isSuccess)

            if (result.isSuccess) {
                // Optimistically update in-memory list
                _allTenants.value = _allTenants.value.map {
                    if (it.id == tenant.id) it.copy(
                        rentStatus  = "paid",
                        amountDue   = 0,
                        daysOverdue = 0
                    )
                    else it
                }
                // Recompute summary
                val updated = _allTenants.value
                _summary.value = DashboardSummary(
                    totalTenants = updated.size,
                    paidCount    = updated.count { it.rentStatus == "paid"    },
                    overdueCount = updated.count { it.rentStatus == "overdue" },
                    pendingCount = updated.count { it.rentStatus == "pending" },
                    partialCount = updated.count { it.rentStatus == "partial" }
                )
            }
        }
    }
}