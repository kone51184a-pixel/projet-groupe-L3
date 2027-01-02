package com.alikone.myapplication.data.repository

import com.alikone.myapplication.data.model.Emprunt
import com.alikone.myapplication.data.model.Lecteur
import com.alikone.myapplication.data.model.Livre
import com.alikone.myapplication.data.model.NouvelEmpruntRequest
import com.alikone.myapplication.data.remote.ApiService

/** Acces aux livres, lecteurs et emprunts. Utilise par les ViewModels des ecrans. */
class BibliothequeRepository(private val api: ApiService) {

    suspend fun livres(recherche: String? = null): Resultat<List<Livre>> =
        appelApi { api.livres(recherche?.takeIf { it.isNotBlank() }) }

    suspend fun livre(id: Int): Resultat<Livre> = appelApi { api.livre(id) }

    suspend fun lecteurs(): Resultat<List<Lecteur>> = appelApi { api.lecteurs() }

    suspend fun lecteur(id: Int): Resultat<Lecteur> = appelApi { api.lecteur(id) }

    suspend fun emprunts(): Resultat<List<Emprunt>> = appelApi { api.emprunts() }

    suspend fun retards(): Resultat<List<Emprunt>> = appelApi { api.retards() }

    suspend fun creerEmprunt(livreId: Int, lecteurId: Int, dateRetourPrevue: String): Resultat<Emprunt> =
        appelApi { api.creerEmprunt(NouvelEmpruntRequest(livreId, lecteurId, dateRetourPrevue)) }

    suspend fun retournerEmprunt(id: Int): Resultat<Emprunt> = appelApi { api.retournerEmprunt(id) }
}
