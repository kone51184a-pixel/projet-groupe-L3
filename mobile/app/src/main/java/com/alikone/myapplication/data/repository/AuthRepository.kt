package com.alikone.myapplication.data.repository

import com.alikone.myapplication.data.local.SessionManager
import com.alikone.myapplication.data.model.AuthData
import com.alikone.myapplication.data.model.LoginRequest
import com.alikone.myapplication.data.model.RegisterRequest
import com.alikone.myapplication.data.remote.ApiService

/** Connexion, inscription et deconnexion : parle a l'API et garde la session. */
class AuthRepository(
    private val api: ApiService,
    private val session: SessionManager
) {

    suspend fun login(email: String, password: String): Resultat<AuthData> =
        appelApi { api.login(LoginRequest(email.trim(), password)) }
            .also { if (it is Resultat.Succes) enregistrer(it.donnees) }

    suspend fun register(
        nom: String, email: String, password: String, confirmation: String
    ): Resultat<AuthData> =
        appelApi { api.register(RegisterRequest(nom.trim(), email.trim(), password, confirmation)) }
            .also { if (it is Resultat.Succes) enregistrer(it.donnees) }

    suspend fun logout(): Resultat<Unit> {
        val resultat = appelApi { api.logout() }
        session.fermer()            // on ferme la session meme si le serveur ne repond pas
        return resultat
    }

    private fun enregistrer(auth: AuthData) {
        session.utilisateurId = auth.user.id
        session.token = auth.token
        session.nomUtilisateur = auth.user.name
        session.email = auth.user.email
        session.role = auth.user.role
    }
}
