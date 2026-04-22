package com.rentdesk.app.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rentdesk.app.data.model.Message
import com.rentdesk.app.data.repository.AppwriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repo: AppwriteRepository
) : ViewModel() {

    private val _messages  = MutableStateFlow<List<Message>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    private val _sendError = MutableSharedFlow<String>()

    val messages: StateFlow<List<Message>> = _messages.asStateFlow()
    val isLoading: StateFlow<Boolean>      = _isLoading.asStateFlow()
    val sendError: SharedFlow<String>      = _sendError.asSharedFlow()

    fun loadMessages(brokerId: String, tenantId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repo.getMessages(brokerId, tenantId)
            _messages.value  = result.getOrDefault(emptyList())
            _isLoading.value = false
        }
    }

    fun sendMessage(message: Message) {
        viewModelScope.launch {
            // Optimistic update — show message immediately
            val optimisticId = "temp_${System.currentTimeMillis()}"
            val optimisticMsg = message.copy(id = optimisticId)
            _messages.value = _messages.value + optimisticMsg

            val result = repo.sendMessage(message)

            if (result.isSuccess) {
                // Replace temp message with real one from server
                val real = result.getOrNull()!!
                _messages.value = _messages.value.map {
                    if (it.id == optimisticId) real else it
                }
            } else {
                // Rollback
                _messages.value = _messages.value.filter { it.id != optimisticId }
                _sendError.emit(result.exceptionOrNull()?.message ?: "Failed to send message")
            }
        }
    }

    /** Called from Appwrite Realtime subscription to refresh */
    fun onRealtimeUpdate(brokerId: String, tenantId: String) {
        viewModelScope.launch {
            val result = repo.getMessages(brokerId, tenantId)
            result.getOrNull()?.let { _messages.value = it }
        }
    }
}