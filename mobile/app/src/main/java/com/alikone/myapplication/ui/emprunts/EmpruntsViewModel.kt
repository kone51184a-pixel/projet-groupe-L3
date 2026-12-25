package com.alikone.myapplication.ui.emprunts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alikone.myapplication.AppContainer
import com.alikone.myapplication.data.model.Emprunt
import com.alikone.myapplication.data.model.Lecteur
import com.alikone.myapplication.data.model.Livre
import com.alikone.myapplication.data.remote.Config
import com.alikone.myapplication.data.repository.DonneesTest
import com.alikone.myapplication.data.repository.Resultat
import com.alikone.myapplication.ui.commun.Dates
import com.alikone.myapplication.ui.commun.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Un emprunt est-il en retard ? (pas encore rendu et date prevue depassee) */
val Emprunt.estRendu: Boolean get() = dateRetourEffective != null || statut == "rendu"
val Emprunt.estEnRetard: Boolean get() = !estRendu && (enRetard == true || Dates.joursDeRetard(dateRetourPrevue) > 0)

/**
 * Logique des ecrans Emprunts, Historique et Retards (M1).
 * Charge tous les emprunts une fois ; chaque ecran filtre ce dont il a besoin.
 */
class EmpruntsViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppContainer.get(application).bibliotheque

    private val _etat = MutableStateFlow<UiState<List<Emprunt>>>(UiState.Chargement)
    val etat: StateFlow<UiState<List<Emprunt>>> = _etat.asStateFlow()

    /** Message court a afficher en bas de l'ecran (Snackbar). */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _livres = MutableStateFlow<List<Livre>>(emptyList())
    val livres: StateFlow<List<Livre>> = _livres.asStateFlow()
    private val _lecteurs = MutableStateFlow<List<Lecteur>>(emptyList())
    val lecteurs: StateFlow<List<Lecteur>> = _lecteurs.asStateFlow()

    init { charger() }

    fun charger() {
        viewModelScope.launch {
            _etat.value = UiState.Chargement
            val r = if (Config.DONNEES_DE_TEST) Resultat.Succes(DonneesTest.emprunts) else repo.emprunts()
            _etat.value = when (r) {
                is Resultat.Succes -> UiState.Succes(r.donnees.sortedByDescending { it.dateEmprunt ?: "" })
                is Resultat.Erreur -> UiState.Erreur(r.message)
            }
        }
    }

    /** Enregistre le retour d'un livre. */
    fun retourner(emprunt: Emprunt) {
        viewModelScope.launch {
            val r = if (Config.DONNEES_DE_TEST) Resultat.Succes(DonneesTest.retourner(emprunt.id)) else repo.retournerEmprunt(emprunt.id)
            _message.value = when (r) {
                is Resultat.Succes -> "Retour enregistré : ${emprunt.livre?.titre ?: "livre"}"
                is Resultat.Erreur -> r.message
            }
            charger()
        }
    }

    /** Charge les livres et lecteurs pour la fenetre "Nouvel emprunt". */
    fun chargerChoix() {
        viewModelScope.launch {
            if (Config.DONNEES_DE_TEST) {
                _livres.value = DonneesTest.livres
                _lecteurs.value = DonneesTest.lecteurs
            } else {
                (repo.livres() as? Resultat.Succes)?.let { _livres.value = it.donnees }
                (repo.lecteurs() as? Resultat.Succes)?.let { _lecteurs.value = it.donnees }
            }
        }
    }

    fun nouvelEmprunt(livre: Livre, lecteur: Lecteur, dureeJours: Int) {
        viewModelScope.launch {
            val dateRetour = Dates.dansJours(dureeJours)
            val r = if (Config.DONNEES_DE_TEST) Resultat.Succes(DonneesTest.creer(livre.id, lecteur.id, dateRetour))
                    else repo.creerEmprunt(livre.id, lecteur.id, dateRetour)
            _message.value = when (r) {
                is Resultat.Succes -> "Emprunt enregistré, retour prévu le ${Dates.lisible(dateRetour)}"
                is Resultat.Erreur -> r.message
            }
            charger()
        }
    }

    fun messageVu() { _message.value = null }
}
