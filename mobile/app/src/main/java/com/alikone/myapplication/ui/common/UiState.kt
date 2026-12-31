package com.alikone.myapplication.ui.common

/** Etat d'ecran commun : chargement, contenu charge ou erreur avec reessai. */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
