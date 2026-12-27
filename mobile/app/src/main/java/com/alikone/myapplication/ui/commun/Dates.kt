package com.alikone.myapplication.ui.commun

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Petites fonctions de dates (format de l'API : "yyyy-MM-dd").
 * java.util est utilise exprès : java.time n'existe pas avant Android 8 (minSdk 24).
 */
object Dates {
    private val api = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE)
    private val affichage = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)

    fun aujourdHui(): String = api.format(Calendar.getInstance().time)
    fun dansJours(n: Int): String = api.format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, n) }.time)
    fun ilYa(n: Int): String = dansJours(-n)

    /** "2026-12-20" ou "2026-12-20T10:00:00.000000Z" -> "20/12/2026" */
    fun lisible(date: String?): String =
        date?.take(10)?.let { runCatching { affichage.format(api.parse(it)!!) }.getOrNull() } ?: "—"

    /** Nombre de jours de retard (0 si pas en retard). */
    fun joursDeRetard(dateRetourPrevue: String?): Int {
        val prevue = dateRetourPrevue?.take(10)?.let { runCatching { api.parse(it) }.getOrNull() } ?: return 0
        val auj = api.parse(aujourdHui()) ?: return 0
        val jours = TimeUnit.MILLISECONDS.toDays(auj.time - prevue.time).toInt()
        return if (jours > 0) jours else 0
    }
}
