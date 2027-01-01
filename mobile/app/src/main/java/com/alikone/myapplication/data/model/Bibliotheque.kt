package com.alikone.myapplication.data.model

import com.google.gson.annotations.SerializedName

/*
 * Modeles des donnees de la bibliotheque.
 * IMPORTANT : les noms des champs doivent etre EXACTEMENT ceux des colonnes
 * de la base Laravel (migrations de M2). A ajuster des que M2 les a fixes.
 */

data class Categorie(
    val id: Int,
    val nom: String
)

data class Livre(
    val id: Int,
    val titre: String,
    val auteur: String? = null,
    val isbn: String? = null,
    @SerializedName("annee_publication") val anneePublication: Int? = null,
    @SerializedName("nombre_exemplaires") val nombreExemplaires: Int? = null,
    @SerializedName("exemplaires_disponibles") val exemplairesDisponibles: Int? = null,
    val categorie: Categorie? = null
)

data class Lecteur(
    val id: Int,
    val nom: String,
    val prenom: String? = null,
    val email: String? = null,
    val telephone: String? = null,
    @SerializedName("numero_carte") val numeroCarte: String? = null
)

data class Emprunt(
    val id: Int,
    val livre: Livre? = null,
    val lecteur: Lecteur? = null,
    @SerializedName("date_emprunt") val dateEmprunt: String? = null,
    @SerializedName("date_retour_prevue") val dateRetourPrevue: String? = null,
    @SerializedName("date_retour_effective") val dateRetourEffective: String? = null,
    val statut: String? = null,            // ex. "en_cours", "rendu", "en_retard"
    @SerializedName("en_retard") val enRetard: Boolean? = null
)

/** Corps envoye a POST /api/emprunts */
data class NouvelEmpruntRequest(
    @SerializedName("livre_id") val livreId: Int,
    @SerializedName("lecteur_id") val lecteurId: Int,
    @SerializedName("date_retour_prevue") val dateRetourPrevue: String
)
