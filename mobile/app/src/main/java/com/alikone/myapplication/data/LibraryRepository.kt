package com.alikone.myapplication.data

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Point d'acces unique aux donnees pour les ecrans M5.
 * L'implementation reseau pourra etre remplacee par la couche de M1 sans
 * toucher aux ViewModels ni aux ecrans.
 */
interface LibraryRepository {
    suspend fun login(email: String, password: String): ApiResult<AuthPayload>
    suspend fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
        role: String,
    ): ApiResult<AuthPayload>

    suspend fun logout()

    suspend fun getLivres(): ApiResult<List<Livre>>
    suspend fun getLivre(id: Long): ApiResult<Livre>
    suspend fun getLecteurs(): ApiResult<List<Lecteur>>
    suspend fun getLecteur(id: Long): ApiResult<Lecteur>
}

class NetworkLibraryRepository(
    private val api: ApiService,
    private val sessionManager: SessionManager,
) : LibraryRepository {

    override suspend fun login(email: String, password: String): ApiResult<AuthPayload> {
        return authCall(fallback = "Email ou mot de passe incorrect.") {
            api.login(LoginRequest(email = email, password = password))
        }
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
        role: String,
    ): ApiResult<AuthPayload> {
        return authCall(fallback = "Inscription impossible. Vérifiez les informations saisies.") {
            api.register(
                RegisterRequest(
                    name = name,
                    email = email,
                    password = password,
                    passwordConfirmation = passwordConfirmation,
                    role = role,
                )
            )
        }
    }

    override suspend fun logout() {
        try {
            if (sessionManager.token != null) {
                withTimeoutOrNull(3_000) { api.logout() }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // La deconnexion locale doit aboutir meme si le serveur est injoignable.
        } finally {
            sessionManager.clear()
        }
    }

    override suspend fun getLivres(): ApiResult<List<Livre>> {
        return dataCall(
            fallback = "Impossible de charger le catalogue.",
            notFoundMessage = "Catalogue introuvable.",
            request = { api.getLivres() },
            parse = { body -> ApiParser.parseLivreList(body) },
        )
    }

    override suspend fun getLivre(id: Long): ApiResult<Livre> {
        return dataCall(
            fallback = "Impossible de charger ce livre.",
            notFoundMessage = "Livre introuvable.",
            request = { api.getLivre(id) },
            parse = { body -> ApiParser.parseLivre(body) },
        )
    }

    override suspend fun getLecteurs(): ApiResult<List<Lecteur>> {
        return dataCall(
            fallback = "Impossible de charger la liste des lecteurs.",
            notFoundMessage = "Liste des lecteurs introuvable.",
            request = { api.getLecteurs() },
            parse = { body -> ApiParser.parseLecteurList(body) },
        )
    }

    override suspend fun getLecteur(id: Long): ApiResult<Lecteur> {
        return dataCall(
            fallback = "Impossible de charger la fiche du lecteur.",
            notFoundMessage = "Lecteur introuvable.",
            request = { api.getLecteur(id) },
            parse = { body -> ApiParser.parseLecteur(body) },
        )
    }

    // ----- Appels et gestion d'erreurs -----

    private suspend fun authCall(
        fallback: String,
        request: suspend () -> Response<JsonElement>,
    ): ApiResult<AuthPayload> {
        return try {
            val response = request()
            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    ApiResult.Error("Réponse vide du serveur. Réessayez.")
                } else {
                    val parsed = ApiParser.parseAuth(body)
                    if (parsed is ApiResult.Success) {
                        sessionManager.save(parsed.data)
                    }
                    parsed
                }
            } else {
                val errorBody = parseJson(response.errorBody()?.string())
                val defaultMessage = if (response.code() == 401) {
                    fallback
                } else {
                    httpFallback(response.code(), fallback)
                }
                val (message, errors) = ApiParser.errorMessage(errorBody, defaultMessage)
                ApiResult.Error(message = message, fieldErrors = errors)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.Error(networkErrorMessage(e))
        }
    }

    private suspend fun <T> dataCall(
        fallback: String,
        notFoundMessage: String,
        request: suspend () -> Response<JsonElement>,
        parse: (JsonElement) -> T?,
    ): ApiResult<T> {
        return try {
            val response = request()
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.let(parse)
                if (data == null) {
                    ApiResult.Error("Réponse inattendue du serveur.")
                } else {
                    ApiResult.Success(data)
                }
            } else {
                val errorBody = parseJson(response.errorBody()?.string())
                val defaultMessage = if (response.code() == 404) {
                    notFoundMessage
                } else {
                    httpFallback(response.code(), fallback)
                }
                val (message, errors) = ApiParser.errorMessage(errorBody, defaultMessage)
                ApiResult.Error(message = message, fieldErrors = errors)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.Error(networkErrorMessage(e))
        }
    }

    private fun parseJson(raw: String?): JsonElement? {
        if (raw.isNullOrBlank()) return null
        return runCatching { JsonParser.parseString(raw) }.getOrNull()
    }

    private fun httpFallback(code: Int, fallback: String): String = when (code) {
        400 -> fallback
        401 -> "Session expirée ou accès non autorisé. Déconnectez-vous puis reconnectez-vous."
        403 -> "Accès refusé : vous n'avez pas les droits nécessaires."
        404 -> "Ressource introuvable."
        405 -> "Opération non autorisée par l'API."
        422 -> "Les informations envoyées sont invalides."
        429 -> "Trop de requêtes. Réessayez dans quelques instants."
        in 500..599 -> "Le serveur a rencontré une erreur. Réessayez plus tard."
        else -> fallback
    }

    private fun networkErrorMessage(error: Throwable): String = when (error) {
        is SocketTimeoutException -> "Le serveur met trop de temps à répondre. Réessayez."
        is UnknownHostException -> "Serveur introuvable. Vérifiez l'adresse de l'API et votre connexion."
        is ConnectException -> "Impossible de joindre le serveur. Vérifiez que l'API Laravel est démarrée."
        is IOException -> "Impossible de joindre le serveur. Vérifiez votre connexion et que l'API est démarrée."
        else -> "Une erreur inattendue est survenue. Réessayez."
    }
}
