package com.alikone.myapplication.ui.catalogue

import com.alikone.myapplication.data.Livre
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueFiltersTest {

    private val livres = listOf(
        Livre(id = 1, titre = "Les Misérables", auteur = "Victor Hugo", categorie = "Roman"),
        Livre(id = 2, titre = "Le Petit Prince", auteur = "Antoine de Saint-Exupéry", categorie = "Conte"),
        Livre(id = 3, titre = "1984", auteur = "George Orwell", categorie = "Science-fiction"),
    )

    @Test
    fun `recherche vide retourne tout le catalogue`() {
        assertEquals(livres, filtrerLivres(livres, "   "))
    }

    @Test
    fun `recherche par titre ignore la casse et les accents`() {
        val resultat = filtrerLivres(livres, "miserables")
        assertEquals(listOf(1L), resultat.map { it.id })
    }

    @Test
    fun `recherche par auteur fonctionne`() {
        val resultat = filtrerLivres(livres, "ORWELL")
        assertEquals(listOf(3L), resultat.map { it.id })
    }

    @Test
    fun `recherche sans correspondance retourne une liste vide`() {
        assertEquals(emptyList<Livre>(), filtrerLivres(livres, "introuvable"))
    }
}
