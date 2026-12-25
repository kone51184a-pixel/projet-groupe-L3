package com.alikone.myapplication

import android.content.Context
import com.alikone.myapplication.data.local.SessionManager
import com.alikone.myapplication.data.remote.RetrofitClient
import com.alikone.myapplication.data.repository.AuthRepository
import com.alikone.myapplication.data.repository.BibliothequeRepository

/**
 * Cree une seule fois la session, l'API et les repositories.
 * Dans un ViewModel : val repo = AppContainer.get(context).bibliotheque
 */
class AppContainer private constructor(context: Context) {

    val session = SessionManager(context)
    private val api = RetrofitClient.api(session)

    val auth = AuthRepository(api, session)
    val bibliotheque = BibliothequeRepository(api)

    companion object {
        @Volatile private var instance: AppContainer? = null

        fun get(context: Context): AppContainer =
            instance ?: synchronized(this) {
                instance ?: AppContainer(context.applicationContext).also { instance = it }
            }
    }
}
