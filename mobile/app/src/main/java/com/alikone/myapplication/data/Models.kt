package com.alikone.myapplication.data

import com.google.gson.annotations.SerializedName

/** Utilisateur connecte (retourne par l'API d'authentification de M1). */
data class UserSession(
    val id: Long?,
    val name: String,
    val email: String,
    val role: String,
) {
    val roleLabel: String
        get() = when (role.lowercase()) {
            "bibliothecaire" -> "Bibliothécaire"
            "lecteur" -> "Lecteur"
            else -> role.ifBlank { "Utilisateur" }
        }
}

/** Livre tel qu'affiche par le catalogue et la fiche detail. */
data class Livre(
    val id: Long,
    val titre: String,
    val auteur: String,
    val categorie: String,
    val isbn: String? = null,
    val editeur: String? = null,
    val anneePublication: String? = null,
    val description: String? = null,
    val langue: String? = null,
    val nombreExemplaires: Int? = null,
    val exemplairesDisponibles: Int? = null,
)

/** Lecteur tel qu'affiche par la liste et la fiche lecteur. */
data class Lecteur(
    val id: Long,
    val nomComplet: String,
    val email: String? = null,
    val telephone: String? = null,
    val adresse: String? = null,
    val numeroCarte: String? = null,
    val dateInscription: String? = null,
    val statut: String? = null,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
    val role: String,
)

data class AuthPayload(
    val user: UserSession,
    val token: String,
)

/** Resultat d'un appel API : succes avec donnees ou erreur lisible. */
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
    ) : ApiResult<Nothing>
}
