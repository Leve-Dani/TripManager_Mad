package com.tripmanager.presentation.auth

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripmanager.domain.model.User
import com.tripmanager.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = mutableStateOf<AuthState>(AuthState.LoggedOut)
    val authState: State<AuthState> = _authState

    init {
        // Track auth state in real-time
        authRepository.currentUser.onEach { user ->
            _authState.value = if (user != null) {
                AuthState.LoggedIn(user)
            } else {
                AuthState.LoggedOut
            }
        }.launchIn(viewModelScope)
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.login(email, pass).fold(
                onSuccess = { user -> _authState.value = AuthState.LoggedIn(user) },
                onFailure = { e -> _authState.value = AuthState.Error(e.message ?: "Login failed") }
            )
        }
    }

    fun register(email: String, pass: String, name: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.register(email, pass, name).fold(
                onSuccess = { user -> _authState.value = AuthState.LoggedIn(user) },
                onFailure = { e -> _authState.value = AuthState.Error(e.message ?: "Registration failed") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}

sealed class AuthState {
    object Loading : AuthState()
    object LoggedOut : AuthState()
    data class LoggedIn(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}
