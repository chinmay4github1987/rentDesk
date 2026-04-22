package com.rentdesk.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rentdesk.app.data.model.DashboardSummary
import com.rentdesk.app.data.model.RentFilter
import com.rentdesk.app.data.model.Tenant
import com.rentdesk.app.data.repository.AppwriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repo: AppwriteRepository
) : ViewModel() {

    // ── Private backing state ─────────────────────────────────────────────────
    private val _allTenants  = MutableStateFlow<List<Tenant>>(emptyList())
    private val _filter      = MutableStateFlow(RentFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading   = MutableStateFlow(false)
    private val _error       = MutableStateFlow<String?>(null)
    private val _summary     = MutableStateFlow(DashboardSummary())

    // ── Public exposed state ──────────────────────────────────────────────────
    val isLoading: StateFlow<Boolean>          = _isLoading.asStateFlow()
    val error: StateFlow<String?>              = _error.asStateFlow()
    val summary: StateFlow<DashboardSummary>   = _summary.asStateFlow()

    /** Derived: filtered + searched list, updates reactively */
    val tenants: StateFlow<List<Tenant>> = combine(
        _allTenants, _filter, _searchQuery
    ) { tenants, filter, query ->
        tenants
            .let { list ->
                if (filter == RentFilter.ALL) list
                else list.filter { it.rentStatus == filter.key }
            }
            .let { list ->
                if (query.isBlank()) list
                else list.filter {
                    it.name.contains(query, ignoreCase = true) ||
                            it.unitNumber.contains(query, ignoreCase = true) ||
                            it.address.contains(query, ignoreCase = true)
                }
            }
    }.stateIn(
        scope         = viewModelScope,
        started       = SharingStarted.WhileSubscribed(5_000),
        initialValue  = emptyList()
    )

    // ─────────────────────────────────────────────────────────────────────────

    fun loadDashboard(brokerId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value     = null

            // Fetch tenants + all payments in parallel
            val tenantsResult  = repo.getTenants(brokerId)
            val paymentsResult = repo.getAllPayments(brokerId)

            if (tenantsResult.isFailure) {
                _error.value  = tenantsResult.exceptionOrNull()?.message ?: "Failed to load tenants"
                _isLoading.value = false
                return@launch
            }

            val tenants  = tenantsResult.getOrDefault(emptyList()).toMutableList()
            val payments = paymentsResult.getOrDefault(emptyList())

            // Join latest payment per tenant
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

            _allTenants.value = tenants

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

    fun applyFilter(filter: String) {
        _filter.value = RentFilter.fromKey(filter)
    }

    fun search(query: String) {
        _searchQuery.value = query
    }

    fun refresh(brokerId: String) = loadDashboard(brokerId)
}