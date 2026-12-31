package com.alikone.myapplication.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alikone.myapplication.data.ApiResult
import com.alikone.myapplication.data.LibraryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
)

class LoginViewModel(private val repository: LibraryRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        val validation = AuthValidation.validateLogin(state.email, state.password)
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    emailError = validation.emailError,
                    passwordError = validation.passwordError,
                    errorMessage = null,
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    emailError = null,
                    passwordError = null,
                )
            }
            when (val result = repository.login(state.email.trim(), state.password)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, isSuccess = true)
                }
                is ApiResult.Error -> _uiState.update {
                    val emailError = result.fieldErrors["email"]
                    val passwordError = result.fieldErrors["password"]
                    val hasFieldError = emailError != null || passwordError != null
                    it.copy(
                        isLoading = false,
                        emailError = emailError,
                        passwordError = passwordError,
                        errorMessage = if (hasFieldError) {
                            null
                        } else {
                            result.message.ifBlank { "Connexion impossible. Réessayez." }
                        },
                    )
                }
            }
        }
    }
}
