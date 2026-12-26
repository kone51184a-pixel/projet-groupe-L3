package com.alikone.myapplication.ui.auth

data class LoginValidation(
    val emailError: String? = null,
    val passwordError: String? = null,
) {
    val isValid: Boolean get() = emailError == null && passwordError == null
}

data class RegisterValidation(
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmationError: String? = null,
    val roleError: String? = null,
) {
    val isValid: Boolean
        get() = nameError == null && emailError == null && passwordError == null &&
            confirmationError == null && roleError == null
}

object AuthValidation {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val ROLES = setOf("lecteur", "bibliothecaire")

    fun validateEmail(email: String): String? = when {
        email.isBlank() -> "L'adresse e-mail est obligatoire."
        !EMAIL_REGEX.matches(email.trim()) -> "Adresse e-mail invalide."
        else -> null
    }

    fun validateLogin(email: String, password: String): LoginValidation {
        return LoginValidation(
            emailError = validateEmail(email),
            passwordError = if (password.isBlank()) "Le mot de passe est obligatoire." else null,
        )
    }

    fun validateRegister(
        name: String,
        email: String,
        password: String,
        confirmation: String,
        role: String,
    ): RegisterValidation {
        return RegisterValidation(
            nameError = if (name.isBlank()) "Le nom complet est obligatoire." else null,
            emailError = validateEmail(email),
            passwordError = when {
                password.isBlank() -> "Le mot de passe est obligatoire."
                password.length < 8 -> "Le mot de passe doit contenir au moins 8 caractères."
                else -> null
            },
            confirmationError = when {
                confirmation.isBlank() -> "Veuillez confirmer le mot de passe."
                confirmation != password -> "Les mots de passe ne correspondent pas."
                else -> null
            },
            roleError = if (role !in ROLES) "Rôle invalide." else null,
        )
    }
}
