package com.alikone.myapplication

import android.content.Context
import com.alikone.myapplication.data.LibraryRepository
import com.alikone.myapplication.data.M1LibraryRepositoryAdapter
import com.alikone.myapplication.data.UserSession
import com.alikone.myapplication.data.local.SessionManager
import com.alikone.myapplication.data.remote.RetrofitClient
import com.alikone.myapplication.data.repository.AuthRepository
import com.alikone.myapplication.data.repository.BibliothequeRepository

/** Graphe de dépendances partagé par les écrans M1, M4 et M5. */
class AppContainer private constructor(context: Context) {
    // Source de vérité unique pour la session (couche M1).
    val session = SessionManager(context.applicationContext)
    private val api = RetrofitClient.api(session)

    val auth = AuthRepository(api, session)
    val bibliotheque = BibliothequeRepository(api)

    // Adaptateur de compatibilité : les ViewModels M5 utilisent les repositories M1.
    val repository: LibraryRepository = M1LibraryRepositoryAdapter(auth, bibliotheque)

    val isLoggedIn: Boolean
        get() = session.estConnecte

    val currentUser: UserSession?
        get() = if (!session.estConnecte) {
            null
        } else {
            UserSession(
                id = session.utilisateurId?.toLong(),
                name = session.nomUtilisateur.orEmpty().ifBlank { "Utilisateur" },
                email = session.email.orEmpty(),
                role = session.role.orEmpty().ifBlank { "lecteur" },
            )
        }

    companion object {
        @Volatile
        private var instance: AppContainer? = null

        fun get(context: Context): AppContainer =
            instance ?: synchronized(this) {
                instance ?: AppContainer(context.applicationContext).also { instance = it }
            }
    }
}
