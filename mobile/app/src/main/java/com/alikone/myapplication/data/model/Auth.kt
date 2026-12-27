package com.alikone.myapplication.data.model

import com.google.gson.annotations.SerializedName

/** Utilisateur renvoye par /api/register, /api/login et /api/user */
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String? = null
)

/** Contenu de "data" apres register / login : l'utilisateur + son jeton */
data class AuthData(
    val user: User,
    val token: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
    val role: String = "lecteur"
)
