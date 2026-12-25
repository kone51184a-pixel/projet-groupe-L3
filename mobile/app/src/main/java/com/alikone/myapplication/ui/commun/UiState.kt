package com.alikone.myapplication.ui.commun

/** Etat d'un ecran qui charge des donnees depuis l'API. */
sealed interface UiState<out T> {
    data object Chargement : UiState<Nothing>
    data class Succes<T>(val donnees: T) : UiState<T>
    data class Erreur(val message: String) : UiState<Nothing>
}
