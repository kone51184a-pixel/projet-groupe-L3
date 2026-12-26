package com.alikone.myapplication.ui.common

import java.text.Normalizer
import java.util.Locale

/** Formate une date ISO (2026-12-24T10:00:00) en 24/12/2026. */
fun formatDateFr(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val trimmed = raw.trim()
    val datePart = trimmed.substringBefore('T').substringBefore(' ')
    val parts = datePart.split('-')
    return if (parts.size == 3 && parts[0].length == 4) {
        "${parts[2]}/${parts[1]}/${parts[0]}"
    } else {
        trimmed
    }
}

/** Minuscules sans accents pour comparer une recherche. */
fun normaliserRecherche(texte: String): String {
    val decompose = Normalizer.normalize(texte, Normalizer.Form.NFD)
    return decompose.replace(Regex("\\p{M}+"), "").lowercase(Locale.FRENCH).trim()
}

/** Deux premieres initiales pour les avatars / couvertures. */
fun initiales(texte: String?): String {
    val mots = texte.orEmpty().trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    if (mots.isEmpty()) return "?"
    return mots.take(2).joinToString("") { it.first().uppercaseChar().toString() }
}
