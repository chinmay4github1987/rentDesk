package com.rentdesk.app.ui.screens.email

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rentdesk.app.data.model.EmailRequest
import com.rentdesk.app.data.repository.AppwriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmailViewModel @Inject constructor(
    private val repo: AppwriteRepository
) : ViewModel() {

    private val _isSending = MutableStateFlow(false)
    private val _result    = MutableStateFlow<Boolean?>(null)
    private val _error     = MutableSharedFlow<String>()

    val isSending: StateFlow<Boolean>  = _isSending.asStateFlow()
    val result: StateFlow<Boolean?>    = _result.asStateFlow()
    val error: SharedFlow<String>      = _error.asSharedFlow()

    fun sendEmail(request: EmailRequest) {
        viewModelScope.launch {
            _isSending.value = true
            _result.value    = null

            val res = repo.sendEmail(request)

            if (res.isSuccess) {
                _result.value = res.getOrDefault(false)
            } else {
                _error.emit(res.exceptionOrNull()?.message ?: "Failed to send email")
                _result.value = false
            }
            _isSending.value = false
        }
    }

    fun resetResult() {
        _result.value = null
    }
}