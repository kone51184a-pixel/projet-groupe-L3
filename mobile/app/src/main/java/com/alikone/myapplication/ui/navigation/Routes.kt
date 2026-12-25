package com.alikone.myapplication.ui.navigation

/** Noms des ecrans de l'application (un par route). */
object Routes {
    const val CONNEXION = "connexion"        // M5
    const val INSCRIPTION = "inscription"    // M5
    const val ACCUEIL = "accueil"            // M1
    const val CATALOGUE = "catalogue"        // M5
    const val DETAIL_LIVRE = "livre/{id}"    // M5
    const val LECTEURS = "lecteurs"          // M5
    const val EMPRUNTS = "emprunts"          // M1
    const val HISTORIQUE = "historique"      // M1
    const val RETARDS = "retards"            // M1

    fun detailLivre(id: Int) = "livre/$id"
}
