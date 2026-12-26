package com.alikone.myapplication.ui.catalogue

import com.alikone.myapplication.data.Livre
import com.alikone.myapplication.ui.common.normaliserRecherche

/** Recherche locale par titre ou auteur (insensible a la casse et aux accents). */
fun filtrerLivres(livres: List<Livre>, query: String): List<Livre> {
    val terme = normaliserRecherche(query)
    if (terme.isEmpty()) return livres
    return livres.filter { livre ->
        normaliserRecherche(livre.titre).contains(terme) ||
            normaliserRecherche(livre.auteur).contains(terme)
    }
}
