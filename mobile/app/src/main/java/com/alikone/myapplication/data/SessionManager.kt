package com.alikone.myapplication.data

import android.content.Context

/**
 * Conserve le jeton Sanctum et le profil connecte entre deux lancements.
 * Stockage SharedPreferences simple (pas de dependance supplementaire).
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val token: String?
        get() = prefs.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() }

    val isLoggedIn: Boolean
        get() = token != null

    val user: UserSession?
        get() {
            if (!isLoggedIn) return null
            return UserSession(
                id = prefs.getLong(KEY_USER_ID, -1L).takeIf { it >= 0 },
                name = prefs.getString(KEY_USER_NAME, null).orEmpty().ifBlank { "Utilisateur" },
                email = prefs.getString(KEY_USER_EMAIL, null).orEmpty(),
                role = prefs.getString(KEY_USER_ROLE, null).orEmpty().ifBlank { "lecteur" },
            )
        }

    fun save(payload: AuthPayload) {
        prefs.edit()
            .putString(KEY_TOKEN, payload.token)
            .putLong(KEY_USER_ID, payload.user.id ?: -1L)
            .putString(KEY_USER_NAME, payload.user.name)
            .putString(KEY_USER_EMAIL, payload.user.email)
            .putString(KEY_USER_ROLE, payload.user.role)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "bibliotheque_session"
        const val KEY_TOKEN = "token"
        const val KEY_USER_ID = "user_id"
        const val KEY_USER_NAME = "user_name"
        const val KEY_USER_EMAIL = "user_email"
        const val KEY_USER_ROLE = "user_role"
    }
}
