package com.rentdesk.app.ui.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rentdesk.app.data.model.RentPayment
import com.rentdesk.app.data.repository.AppwriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TenantDetailsViewModel @Inject constructor(
    private val repo: AppwriteRepository
) : ViewModel() {

    private val _payments      = MutableStateFlow<List<RentPayment>>(emptyList())
    private val _isLoading     = MutableStateFlow(false)
    private val _markPaidEvent = MutableSharedFlow<Result<Unit>>()

    val payments: StateFlow<List<RentPayment>>      = _payments.asStateFlow()
    val isLoading: StateFlow<Boolean>               = _isLoading.asStateFlow()
    val markPaidEvent: SharedFlow<Result<Unit>>     = _markPaidEvent.asSharedFlow()

    fun loadPayments(tenantId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.getPaymentsForTenant(tenantId)
            _payments.value  = result.getOrDefault(emptyList())
            _isLoading.value = false
        }
    }

    fun markPaid(paymentId: String) {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val result = repo.markAsPaid(paymentId, today)
            _markPaidEvent.emit(result)

            // Refresh list on success
            if (result.isSuccess) {
                _payments.value = _payments.value.map {
                    if (it.id == paymentId) it.copy(status = "paid", paidDate = today, daysOverdue = 0)
                    else it
                }
            }
        }
    }
}