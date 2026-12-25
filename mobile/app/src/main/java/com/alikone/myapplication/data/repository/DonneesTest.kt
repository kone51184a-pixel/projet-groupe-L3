package com.alikone.myapplication.data.repository

import com.alikone.myapplication.data.model.Categorie
import com.alikone.myapplication.data.model.Emprunt
import com.alikone.myapplication.data.model.Lecteur
import com.alikone.myapplication.data.model.Livre
import com.alikone.myapplication.ui.commun.Dates

/** Fausses donnees pour developper les ecrans avant que l'API d'emprunts (M4) soit prete. */
object DonneesTest {

    private val roman = Categorie(1, "Roman")
    private val science = Categorie(2, "Sciences")
    private val info = Categorie(3, "Informatique")

    val livres = listOf(
        Livre(1, "L'Aventure ambiguë", "Cheikh Hamidou Kane", categorie = roman, nombreExemplaires = 3, exemplairesDisponibles = 2),
        Livre(2, "Une si longue lettre", "Mariama Bâ", categorie = roman, nombreExemplaires = 2, exemplairesDisponibles = 1),
        Livre(3, "Soundjata ou l'épopée mandingue", "Djibril Tamsir Niane", categorie = roman, nombreExemplaires = 4, exemplairesDisponibles = 4),
        Livre(4, "Introduction aux algorithmes", "Thomas Cormen", categorie = info, nombreExemplaires = 2, exemplairesDisponibles = 1),
        Livre(5, "Physique générale", "Douglas Giancoli", categorie = science, nombreExemplaires = 1, exemplairesDisponibles = 0)
    )

    val lecteurs = listOf(
        Lecteur(1, "Traoré", "Aminata", "aminata@mail.ml"),
        Lecteur(2, "Diarra", "Moussa", "moussa@mail.ml"),
        Lecteur(3, "Coulibaly", "Fatoumata", "fatou@mail.ml"),
        Lecteur(4, "Keïta", "Ibrahim", "ibrahim@mail.ml")
    )

    private var prochainId = 7

    var emprunts: List<Emprunt> = listOf(
        Emprunt(1, livres[0], lecteurs[0], Dates.ilYa(5), Dates.dansJours(9), null, "en_cours"),
        Emprunt(2, livres[1], lecteurs[1], Dates.ilYa(20), Dates.ilYa(6), null, "en_cours"),
        Emprunt(3, livres[3], lecteurs[2], Dates.ilYa(16), Dates.ilYa(2), null, "en_cours"),
        Emprunt(4, livres[4], lecteurs[3], Dates.ilYa(3), Dates.dansJours(11), null, "en_cours"),
        Emprunt(5, livres[2], lecteurs[0], Dates.ilYa(40), Dates.ilYa(26), Dates.ilYa(27), "rendu"),
        Emprunt(6, livres[0], lecteurs[2], Dates.ilYa(30), Dates.ilYa(16), Dates.ilYa(12), "rendu")
    )
        private set

    fun retourner(id: Int): Emprunt? {
        val e = emprunts.find { it.id == id } ?: return null
        val rendu = e.copy(dateRetourEffective = Dates.aujourdHui(), statut = "rendu", enRetard = false)
        emprunts = emprunts.map { if (it.id == id) rendu else it }
        return rendu
    }

    fun creer(livreId: Int, lecteurId: Int, dateRetourPrevue: String): Emprunt {
        val e = Emprunt(
            prochainId++, livres.first { it.id == livreId }, lecteurs.first { it.id == lecteurId },
            Dates.aujourdHui(), dateRetourPrevue, null, "en_cours"
        )
        emprunts = listOf(e) + emprunts
        return e
    }
}
