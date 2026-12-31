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

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val role: String = "lecteur",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmationError: String? = null,
    val roleError: String? = null,
)

class RegisterViewModel(private val repository: LibraryRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, confirmationError = null, errorMessage = null) }
    }

    fun onConfirmationChange(value: String) {
        _uiState.update { it.copy(confirmation = value, confirmationError = null, errorMessage = null) }
    }

    fun onRoleChange(value: String) {
        _uiState.update { it.copy(role = value, roleError = null, errorMessage = null) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        val validation = AuthValidation.validateRegister(
            name = state.name,
            email = state.email,
            password = state.password,
            confirmation = state.confirmation,
            role = state.role,
        )
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    nameError = validation.nameError,
                    emailError = validation.emailError,
                    passwordError = validation.passwordError,
                    confirmationError = validation.confirmationError,
                    roleError = validation.roleError,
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
                    nameError = null,
                    emailError = null,
                    passwordError = null,
                    confirmationError = null,
                    roleError = null,
                )
            }
            when (
                val result = repository.register(
                    name = state.name.trim(),
                    email = state.email.trim(),
                    password = state.password,
                    passwordConfirmation = state.confirmation,
                    role = state.role,
                )
            ) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, isSuccess = true)
                }
                is ApiResult.Error -> _uiState.update {
                    val nameError = result.fieldErrors["name"] ?: result.fieldErrors["nom"]
                    val emailError = result.fieldErrors["email"]
                    val passwordError = result.fieldErrors["password"]
                    val confirmationError = result.fieldErrors["password_confirmation"]
                    val roleError = result.fieldErrors["role"]
                    val hasFieldError = listOf(
                        nameError, emailError, passwordError, confirmationError, roleError,
                    ).any { it != null }
                    it.copy(
                        isLoading = false,
                        nameError = nameError,
                        emailError = emailError,
                        passwordError = passwordError,
                        confirmationError = confirmationError,
                        roleError = roleError,
                        errorMessage = if (hasFieldError) {
                            null
                        } else {
                            result.message.ifBlank { "Inscription impossible. Réessayez." }
                        },
                    )
                }
            }
        }
    }
}
