package com.alikone.myapplication.data.repository

import com.alikone.myapplication.data.model.ApiResponse
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

/** Resultat d'un appel a l'API : soit des donnees, soit un message d'erreur lisible. */
sealed class Resultat<out T> {
    data class Succes<T>(val donnees: T, val message: String? = null) : Resultat<T>()
    data class Erreur(val message: String, val code: Int? = null) : Resultat<Nothing>()
}

/**
 * Appelle l'API et transforme la reponse en Resultat.
 * Lit le message d'erreur de Laravel ("message") pour l'afficher tel quel a l'utilisateur.
 */
suspend fun <T> appelApi(appel: suspend () -> Response<ApiResponse<T>>): Resultat<T> {
    return try {
        val reponse = appel()
        val corps = reponse.body()
        if (reponse.isSuccessful && corps != null && corps.success) {
            @Suppress("UNCHECKED_CAST")
            Resultat.Succes(corps.data as T, corps.message)
        } else {
            val message = reponse.errorBody()?.string()?.let { texte ->
                runCatching { JSONObject(texte).optString("message") }.getOrNull()
            }.takeUnless { it.isNullOrBlank() } ?: corps?.message ?: "Erreur du serveur (${reponse.code()})"
            Resultat.Erreur(message, reponse.code())
        }
    } catch (e: IOException) {
        Resultat.Erreur("Impossible de joindre le serveur. Vérifiez que Laravel tourne (php artisan serve).")
    } catch (e: Exception) {
        Resultat.Erreur("Erreur inattendue : ${e.message}")
    }
}
