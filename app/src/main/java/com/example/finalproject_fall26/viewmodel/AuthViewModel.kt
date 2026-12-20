
package com.example.finalproject_fall26.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject_fall26.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val user: FirebaseUser? = null,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(user = repository.getCurrentCaregiver())
    )

    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun registerCaregiver(
        name: String,
        homeDisplayName: String,
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            val result = repository.registerCaregiver(
                name = name,
                homeDisplayName = homeDisplayName,
                email = email,
                password = password
            )

            result.onSuccess { user ->
                _uiState.value = AuthUiState(
                    user = user,
                    isSuccess = true
                )
            }.onFailure { error ->
                _uiState.value = AuthUiState(
                    errorMessage = error.message ?: "Registration failed"
                )
            }
        }
    }

    fun loginCaregiver(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            val result = repository.loginCaregiver(email, password)

            result.onSuccess { user ->
                _uiState.value = AuthUiState(
                    user = user,
                    isSuccess = true
                )
            }.onFailure { error ->
                _uiState.value = AuthUiState(
                    errorMessage = error.message ?: "Login failed"
                )
            }
        }
    }

    fun logoutCaregiver() {
        repository.logoutCaregiver()
        _uiState.value = AuthUiState()
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            isSuccess = false
        )
    }
}
