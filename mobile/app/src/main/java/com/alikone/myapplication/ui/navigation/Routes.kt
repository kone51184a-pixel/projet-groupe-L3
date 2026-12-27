package com.alikone.myapplication.ui.navigation

/** Routes uniques de l'application (écrans M5, M4 et M1). */
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CATALOGUE = "catalogue"
    const val LECTEURS = "lecteurs"
    const val EMPRUNTS = "emprunts"
    const val HISTORIQUE = "historique"
    const val RETARDS = "retards"
    const val LIVRE_DETAIL = "livre/{livreId}"
    const val LECTEUR_DETAIL = "lecteur/{lecteurId}"

    fun livreDetail(id: Long) = "livre/$id"
    fun lecteurDetail(id: Long) = "lecteur/$id"
}
