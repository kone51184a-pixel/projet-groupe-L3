package com.alikone.myapplication.data.local

import android.content.Context

/**
 * Garde le jeton de connexion (Sanctum) et le nom de l'utilisateur sur le telephone.
 * Le jeton est ajoute automatiquement a chaque requete (voir RetrofitClient).
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("session_bibliotheque", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_TOKEN, value).apply()

    var nomUtilisateur: String?
        get() = prefs.getString(KEY_NOM, null)
        set(value) = prefs.edit().putString(KEY_NOM, value).apply()

    var role: String?
        get() = prefs.getString(KEY_ROLE, null)
        set(value) = prefs.edit().putString(KEY_ROLE, value).apply()

    val estConnecte: Boolean get() = !token.isNullOrBlank()

    fun fermer() = prefs.edit().clear().apply()

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_NOM = "nom"
        const val KEY_ROLE = "role"
    }
}
