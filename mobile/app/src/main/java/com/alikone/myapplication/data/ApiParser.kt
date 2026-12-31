package com.alikone.myapplication.data

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.Locale

/**
 * Mapping JSON tolérant vers les modèles de l'application.
 *
 * L'API livres / lecteurs n'étant pas encore publiée par M3, ce fichier
 * accepte les variantes usuelles :
 * - enveloppe { "success": true, "data": ... } ou réponse directe ;
 * - liste directe, { "data": [...] } ou { "data": { "data": [...] } } (pagination Laravel) ;
 * - relations "auteur" / "categorie" sous forme de texte ou d'objet { "nom": ... } ;
 * - noms de champs français courants (titre, auteur, categorie, nom, prenom, ...).
 * À aligner avec le contrat définitif de M3 (voir M5_INTEGRATION.md).
 */
internal object ApiParser {

    private data class Envelope(
        val success: Boolean,
        val message: String?,
        val data: JsonElement?,
        val errors: Map<String, String>,
    )

    // ----- Authentification -----

    fun parseAuth(root: JsonElement): ApiResult<AuthPayload> {
        val envelope = parseEnvelope(root)
        val dataObj = envelope.data?.asObj
            ?: return ApiResult.Error(envelope.message ?: "Réponse inattendue du serveur.")
        val userObj = dataObj.obj("user") ?: dataObj.obj("utilisateur") ?: dataObj
        val token = dataObj.string("token") ?: dataObj.string("access_token")
            ?: root.asObj?.string("token")
        val user = parseUser(userObj)
        if (token.isNullOrBlank() || user == null) {
            return ApiResult.Error(envelope.message ?: "Réponse inattendue du serveur.")
        }
        return ApiResult.Success(AuthPayload(user, token))
    }

    private fun parseUser(obj: JsonObject): UserSession? {
        if (!obj.has("id") && !obj.has("email") && !obj.has("name") && !obj.has("nom")) {
            return null
        }
        val nom = obj.string("nom")
        val prenom = obj.string("prenom")
        val name = obj.string("name")
            ?: obj.string("nom_complet")
            ?: listOfNotNull(prenom, nom).joinToString(" ").trim().takeIf { it.isNotEmpty() }
            ?: obj.string("email")
            ?: "Utilisateur"
        return UserSession(
            id = obj.long("id") ?: obj.long("user_id"),
            name = name,
            email = obj.string("email").orEmpty(),
            role = obj.string("role")?.lowercase(Locale.ROOT) ?: "lecteur",
        )
    }

    // ----- Livres -----

    fun parseLivreList(root: JsonElement): List<Livre> {
        val envelope = parseEnvelope(root)
        val array = findArray(envelope.data, 0) ?: findArray(root, 0) ?: return emptyList()
        return array.mapNotNull { element ->
            element.asObj?.let { obj -> runCatching { toLivre(obj) }.getOrNull() }
        }
    }

    fun parseLivre(root: JsonElement): Livre? {
        val envelope = parseEnvelope(root)
        val obj = unwrapObject(envelope.data) ?: return null
        return runCatching { toLivre(obj) }.getOrNull()
    }

    private fun toLivre(obj: JsonObject): Livre? {
        val id = obj.long("id") ?: obj.long("id_livre") ?: obj.long("livre_id") ?: return null
        val titre = obj.string("titre") ?: obj.string("title") ?: obj.string("titre_livre")
            ?: "Titre non renseigné"
        val auteur = readPerson(
            obj = obj,
            relationKeys = listOf("auteur", "author"),
            directKeys = listOf("auteur_nom", "nom_auteur"),
        ) ?: "Auteur non précisé"
        val categorie = readCategory(obj) ?: "Non classé"

        val total = obj.int("nombre_exemplaires")
            ?: obj.int("nb_exemplaires")
            ?: obj.int("total_exemplaires")
            ?: obj.int("quantite")
            ?: obj.int("stock")
            ?: exemplairesArraySize(obj)
        val disponibles = obj.int("exemplaires_disponibles")
            ?: obj.int("nb_disponibles")
            ?: obj.int("stock_disponible")
            ?: obj.int("disponibles")
            ?: readDisponibleFlag(obj, total)

        val annee = obj.string("annee_publication")
            ?: obj.string("annee")
            ?: obj.string("annee_edition")
            ?: obj.string("date_publication")?.let(::extractYear)
            ?: obj.string("year")

        return Livre(
            id = id,
            titre = titre,
            auteur = auteur,
            categorie = categorie,
            isbn = obj.string("isbn") ?: obj.string("isbn_13") ?: obj.string("isbn10")
                ?: obj.string("code_isbn"),
            editeur = obj.string("editeur") ?: obj.string("publisher") ?: obj.string("maison_edition"),
            anneePublication = annee,
            description = obj.string("description") ?: obj.string("resume")
                ?: obj.string("synopsis") ?: obj.string("presentation"),
            langue = obj.string("langue") ?: obj.string("language"),
            nombreExemplaires = total,
            exemplairesDisponibles = disponibles,
        )
    }

    private fun exemplairesArraySize(obj: JsonObject): Int? {
        val el = obj.get("exemplaires") ?: return null
        return if (el.isJsonArray) el.asJsonArray.size() else null
    }

    private fun readDisponibleFlag(obj: JsonObject, total: Int?): Int? {
        for (key in listOf("disponible", "available")) {
            val el = obj.get(key) ?: continue
            if (el.isJsonNull || !el.isJsonPrimitive) continue
            val primitive = el.asJsonPrimitive
            if (primitive.isBoolean) return if (primitive.asBoolean) (total ?: 1) else 0
            if (primitive.isNumber) return primitive.asInt
            val text = primitive.asString.trim().lowercase(Locale.ROOT)
            if (text == "true" || text == "1") return total ?: 1
            if (text == "false" || text == "0") return 0
        }
        return null
    }

    private fun readCategory(obj: JsonObject): String? {
        obj.string("categorie_nom")?.let { return it }
        obj.string("nom_categorie")?.let { return it }
        val el = obj.get("categorie") ?: obj.get("category")
        if (el == null || el.isJsonNull) return null
        if (el.isJsonPrimitive) return el.asString.trim().takeIf { it.isNotEmpty() }
        val category = el.asObj ?: return null
        return category.string("nom") ?: category.string("libelle") ?: category.string("name")
            ?: category.string("titre") ?: category.string("label")
    }

    private fun readPerson(
        obj: JsonObject,
        relationKeys: List<String>,
        directKeys: List<String>,
    ): String? {
        directKeys.forEach { key -> obj.string(key)?.let { return it } }
        for (key in relationKeys) {
            val el = obj.get(key) ?: continue
            if (el.isJsonNull) continue
            if (el.isJsonPrimitive) {
                el.asString.trim().takeIf { it.isNotEmpty() }?.let { return it }
                continue
            }
            val person = el.asObj ?: continue
            person.string("nom_complet")?.let { return it }
            person.string("name")?.let { return it }
            val combined = listOfNotNull(person.string("prenom"), person.string("nom"))
                .joinToString(" ").trim()
            if (combined.isNotEmpty()) return combined
        }
        return null
    }

    // ----- Lecteurs -----

    fun parseLecteurList(root: JsonElement): List<Lecteur> {
        val envelope = parseEnvelope(root)
        val array = findArray(envelope.data, 0) ?: findArray(root, 0) ?: return emptyList()
        return array.mapNotNull { element ->
            element.asObj?.let { obj -> runCatching { toLecteur(obj) }.getOrNull() }
        }
    }

    fun parseLecteur(root: JsonElement): Lecteur? {
        val envelope = parseEnvelope(root)
        val obj = unwrapObject(envelope.data) ?: return null
        return runCatching { toLecteur(obj) }.getOrNull()
    }

    private fun toLecteur(obj: JsonObject): Lecteur? {
        val id = obj.long("id") ?: obj.long("id_lecteur") ?: obj.long("lecteur_id") ?: return null
        val prenom = obj.string("prenom") ?: obj.string("first_name")
        val nom = obj.string("nom") ?: obj.string("last_name")
        val nomComplet = when {
            !prenom.isNullOrBlank() && !nom.isNullOrBlank() -> "$prenom $nom"
            !nom.isNullOrBlank() -> nom
            !prenom.isNullOrBlank() -> prenom
            else -> obj.string("nom_complet") ?: obj.string("name") ?: "Lecteur non renseigné"
        }
        val statut = obj.string("statut")?.let(::capitalize)
            ?: obj.bool("actif")?.let { if (it) "Actif" else "Inactif" }
            ?: obj.bool("active")?.let { if (it) "Actif" else "Inactif" }

        return Lecteur(
            id = id,
            nomComplet = nomComplet,
            email = obj.string("email") ?: obj.string("mail"),
            telephone = obj.string("telephone") ?: obj.string("tel")
                ?: obj.string("phone") ?: obj.string("portable")
                ?: obj.string("numero_telephone"),
            adresse = obj.string("adresse") ?: obj.string("address")
                ?: obj.string("quartier") ?: obj.string("localisation"),
            numeroCarte = obj.string("numero_carte") ?: obj.string("num_carte")
                ?: obj.string("matricule") ?: obj.string("code_lecteur")
                ?: obj.string("numero_lecteur"),
            dateInscription = obj.string("date_inscription") ?: obj.string("date_adhesion")
                ?: obj.string("inscription") ?: obj.string("created_at"),
            statut = statut,
        )
    }

    // ----- Outils communs -----

    private fun parseEnvelope(root: JsonElement): Envelope {
        if (root.isJsonArray) {
            return Envelope(success = true, message = null, data = root, errors = emptyMap())
        }
        val obj = root.asObj
            ?: return Envelope(success = true, message = null, data = root, errors = emptyMap())
        val success = obj.bool("success") ?: true
        val message = obj.string("message") ?: obj.string("error")
        val errors = obj.obj("errors")?.let(::parseErrors).orEmpty()
        val data = obj.get("data")?.takeIf { !it.isJsonNull } ?: obj
        return Envelope(success, message, data, errors)
    }

    private fun parseErrors(obj: JsonObject): Map<String, String> {
        return obj.entrySet().mapNotNull { (key, value) ->
            val message = when {
                value.isJsonArray -> value.asJsonArray.firstOrNull()?.let { element ->
                    if (element.isJsonPrimitive) element.asString else null
                }
                value.isJsonPrimitive -> value.asString
                else -> null
            }?.trim()?.takeIf { it.isNotEmpty() }
            message?.let { key to it }
        }.toMap()
    }

    fun errorMessage(root: JsonElement?, fallback: String): Pair<String, Map<String, String>> {
        if (root == null) return fallback to emptyMap()
        val obj = root.asObj ?: return fallback to emptyMap()
        val message = obj.string("message") ?: obj.string("error") ?: obj.string("detail")
        val errors = obj.obj("errors")?.let(::parseErrors).orEmpty()
        return (message?.takeIf { it.isNotBlank() } ?: fallback) to errors
    }

    private fun findArray(element: JsonElement?, depth: Int): JsonArray? {
        if (element == null || element.isJsonNull || depth > 5) return null
        if (element.isJsonArray) return element.asJsonArray
        val obj = element.asObj ?: return null
        val priorityKeys = listOf("data", "livres", "books", "lecteurs", "readers", "items")
        for (key in priorityKeys) {
            val child = obj.get(key) ?: continue
            if (child.isJsonArray) return child.asJsonArray
        }
        for (key in priorityKeys) {
            val child = obj.get(key) ?: continue
            if (child.isJsonObject) findArray(child, depth + 1)?.let { return it }
        }
        for ((_, child) in obj.entrySet()) {
            if (child.isJsonArray) return child.asJsonArray
        }
        for ((_, child) in obj.entrySet()) {
            if (child.isJsonObject) findArray(child, depth + 1)?.let { return it }
        }
        return null
    }

    private fun unwrapObject(element: JsonElement?): JsonObject? {
        var current = element
        repeat(4) {
            val obj = current?.asObj ?: return null
            val nested = listOf("livre", "book", "lecteur", "reader", "data")
                .firstNotNullOfOrNull { key -> obj.get(key)?.asObj }
            if (nested != null && !looksLikeEntity(obj)) {
                current = nested
                return@repeat
            }
            return obj
        }
        return current?.asObj
    }

    private fun looksLikeEntity(obj: JsonObject): Boolean {
        return obj.has("titre") || obj.has("title") || obj.has("isbn") ||
            obj.has("nom") || obj.has("prenom") || obj.has("email") ||
            obj.has("name") || obj.has("nom_complet") || obj.has("id")
    }

    private fun extractYear(value: String): String {
        return Regex("\\b(\\d{4})\\b").find(value)?.groupValues?.get(1) ?: value
    }

    private fun capitalize(value: String): String {
        if (value.isEmpty()) return value
        return value.substring(0, 1).uppercase(Locale.FRENCH) +
            value.substring(1).lowercase(Locale.FRENCH)
    }

    private val JsonElement?.asObj: JsonObject?
        get() = if (this != null && this.isJsonObject) this.asJsonObject else null

    private fun JsonObject.obj(name: String): JsonObject? = get(name)?.asObj

    private fun JsonObject.string(name: String): String? {
        val element = get(name) ?: return null
        if (element.isJsonNull || !element.isJsonPrimitive) return null
        return element.asString.trim().takeIf { it.isNotEmpty() && it != "null" }
    }

    private fun JsonObject.long(name: String): Long? {
        val text = string(name) ?: return null
        return text.toLongOrNull() ?: text.toDoubleOrNull()?.toLong()
    }

    private fun JsonObject.int(name: String): Int? {
        val text = string(name) ?: return null
        return text.toIntOrNull() ?: text.toDoubleOrNull()?.toInt()
    }

    private fun JsonObject.bool(name: String): Boolean? {
        val element = get(name) ?: return null
        if (element.isJsonNull || !element.isJsonPrimitive) return null
        val primitive = element.asJsonPrimitive
        return when {
            primitive.isBoolean -> primitive.asBoolean
            primitive.isString -> when (primitive.asString.trim().lowercase(Locale.ROOT)) {
                "true", "1", "oui", "yes" -> true
                "false", "0", "non", "no" -> false
                else -> null
            }
            primitive.isNumber -> primitive.asInt != 0
            else -> null
        }
    }
}
