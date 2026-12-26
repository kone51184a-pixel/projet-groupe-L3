package com.alikone.myapplication.data.remote

/**
 * true  = les ecrans d'emprunts utilisent les donnees de test (DonneesTest.kt)
 * false = ils appellent la vraie API Laravel (routes /api/emprunts de M4)
 * Passer a false des que les routes d'emprunts sont sur main.
 */
object Config {
    const val DONNEES_DE_TEST = true
}
