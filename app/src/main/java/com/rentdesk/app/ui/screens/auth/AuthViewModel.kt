package com.rentdesk.app.ui.screens.auth



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rentdesk.app.data.repository.AppwriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    object Idle    : AuthState()
    object Loading : AuthState()
    data class Success(val userId: String, val userName: String) : AuthState()
    data class Error(val message: String)  : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo: AppwriteRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            repo.login(email, password)
                .onSuccess { _authState.value = AuthState.Success(it, it) }
                .onFailure { _authState.value = AuthState.Error(it.message ?: "Login failed") }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            repo.register(name, email, password)
                .onSuccess { _authState.value = AuthState.Success(it, it) }
                .onFailure { _authState.value = AuthState.Error(it.message ?: "Registration failed") }
        }
    }

    fun resetState() { _authState.value = AuthState.Idle }
}