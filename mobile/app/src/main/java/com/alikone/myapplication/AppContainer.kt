package com.alikone.myapplication

import android.content.Context
import com.alikone.myapplication.data.ApiClient
import com.alikone.myapplication.data.LibraryRepository
import com.alikone.myapplication.data.NetworkLibraryRepository
import com.alikone.myapplication.data.SessionManager
import com.alikone.myapplication.data.UserSession

/**
 * Graphe de dependances manuel (sans Hilt) partage par l'application.
 * M1 pourra brancher ici sa propre couche reseau / session.
 */
class AppContainer(context: Context) {
    val sessionManager = SessionManager(context)
    private val api = ApiClient.create(sessionManager)
    val repository: LibraryRepository = NetworkLibraryRepository(api, sessionManager)

    val isLoggedIn: Boolean
        get() = sessionManager.isLoggedIn

    val currentUser: UserSession?
        get() = sessionManager.user
}
