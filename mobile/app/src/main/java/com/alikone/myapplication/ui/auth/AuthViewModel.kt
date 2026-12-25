package com.alikone.myapplication.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alikone.myapplication.AppContainer
import com.alikone.myapplication.data.repository.Resultat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Etat des ecrans de connexion / inscription. */
data class AuthUiState(
    val chargement: Boolean = false,
    val erreur: String? = null,
    val connecte: Boolean = false
)

/**
 * Logique de connexion, inscription et deconnexion.
 * Les ecrans de M5 l'utilisent : val vm: AuthViewModel = viewModel()
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val container = AppContainer.get(application)
    private val repo = container.auth

    private val _etat = MutableStateFlow(AuthUiState(connecte = container.session.estConnecte))
    val etat: StateFlow<AuthUiState> = _etat.asStateFlow()

    val nomUtilisateur: String? get() = container.session.nomUtilisateur

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _etat.value = _etat.value.copy(erreur = "Remplissez l'e-mail et le mot de passe.")
            return
        }
        lancer { repo.login(email, password) }
    }

    fun register(nom: String, email: String, password: String, confirmation: String) {
        if (password != confirmation) {
            _etat.value = _etat.value.copy(erreur = "Les deux mots de passe ne sont pas identiques.")
            return
        }
        lancer { repo.register(nom, email, password, confirmation) }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _etat.value = AuthUiState(connecte = false)
        }
    }

    fun effacerErreur() {
        _etat.value = _etat.value.copy(erreur = null)
    }

    private fun lancer(appel: suspend () -> Resultat<*>) {
        viewModelScope.launch {
            _etat.value = _etat.value.copy(chargement = true, erreur = null)
            _etat.value = when (val r = appel()) {
                is Resultat.Succes -> AuthUiState(connecte = true)
                is Resultat.Erreur -> AuthUiState(erreur = r.message)
            }
        }
    }
}
