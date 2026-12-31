package com.alikone.myapplication.data

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiParserTest {

    @Test
    fun `parseAuth lit la reponse reelle de AuthController`() {
        val json = JsonParser.parseString(
            """
            {
              "success": true,
              "message": "Connexion réussie",
              "data": {
                "user": {
                  "id": 7,
                  "name": "Ali Koné",
                  "email": "ali@example.com",
                  "role": "bibliothecaire"
                },
                "token": "12|abcDEF"
              }
            }
            """.trimIndent()
        )
        val result = ApiParser.parseAuth(json)
        assertTrue(result is ApiResult.Success)
        val payload = (result as ApiResult.Success).data
        assertEquals("12|abcDEF", payload.token)
        assertEquals(7L, payload.user.id)
        assertEquals("Ali Koné", payload.user.name)
        assertEquals("ali@example.com", payload.user.email)
        assertEquals("bibliothecaire", payload.user.role)
    }

    @Test
    fun `parseAuth retourne une erreur sur une reponse 401`() {
        val json = JsonParser.parseString(
            """{"success":false,"message":"Email ou mot de passe incorrect"}"""
        )
        val result = ApiParser.parseAuth(json)
        assertTrue(result is ApiResult.Error)
        assertEquals("Email ou mot de passe incorrect", (result as ApiResult.Error).message)
    }

    @Test
    fun `parseLivreList accepte une enveloppe avec relations objet`() {
        val json = JsonParser.parseString(
            """
            {
              "success": true,
              "data": [
                {
                  "id": 1,
                  "titre": "Les Misérables",
                  "auteur": {"id": 3, "prenom": "Victor", "nom": "Hugo"},
                  "categorie": {"id": 2, "nom": "Roman"},
                  "isbn": "978-2-07-040850-4",
                  "editeur": "Gallimard",
                  "annee_publication": 1862,
                  "description": "Un grand roman.",
                  "nombre_exemplaires": 4,
                  "exemplaires_disponibles": 2
                }
              ]
            }
            """.trimIndent()
        )
        val livres = ApiParser.parseLivreList(json)
        assertEquals(1, livres.size)
        val livre = livres.first()
        assertEquals(1L, livre.id)
        assertEquals("Les Misérables", livre.titre)
        assertEquals("Victor Hugo", livre.auteur)
        assertEquals("Roman", livre.categorie)
        assertEquals("1862", livre.anneePublication)
        assertEquals(4, livre.nombreExemplaires)
        assertEquals(2, livre.exemplairesDisponibles)
    }

    @Test
    fun `parseLivreList accepte une liste paginee Laravel`() {
        val json = JsonParser.parseString(
            """
            {
              "success": true,
              "data": {
                "current_page": 1,
                "data": [
                  {"id": 5, "titre": "Le Petit Prince", "auteur": "Antoine de Saint-Exupéry", "categorie": "Conte"}
                ]
              }
            }
            """.trimIndent()
        )
        val livres = ApiParser.parseLivreList(json)
        assertEquals(1, livres.size)
        assertEquals("Le Petit Prince", livres.first().titre)
        assertEquals("Antoine de Saint-Exupéry", livres.first().auteur)
    }

    @Test
    fun `parseLivre lit un detail imbrique et le booleen disponible`() {
        val json = JsonParser.parseString(
            """
            {
              "success": true,
              "data": {
                "livre": {
                  "id": 9,
                  "titre": "1984",
                  "auteur_nom": "George Orwell",
                  "categorie_nom": "Science-fiction",
                  "nombre_exemplaires": 3,
                  "disponible": true
                }
              }
            }
            """.trimIndent()
        )
        val livre = ApiParser.parseLivre(json)
        assertEquals(9L, livre?.id)
        assertEquals("George Orwell", livre?.auteur)
        assertEquals("Science-fiction", livre?.categorie)
        assertEquals(3, livre?.exemplairesDisponibles)
    }

    @Test
    fun `parseLecteurList combine prenom et nom et lit actif`() {
        val json = JsonParser.parseString(
            """
            {
              "success": true,
              "data": [
                {
                  "id": 12,
                  "prenom": "Awa",
                  "nom": "Diallo",
                  "email": "awa@example.com",
                  "telephone": "+223 70 00 00 00",
                  "adresse": "Bamako",
                  "numero_carte": "L-012",
                  "date_inscription": "2026-12-24T10:30:00Z",
                  "actif": true
                }
              ]
            }
            """.trimIndent()
        )
        val lecteurs = ApiParser.parseLecteurList(json)
        assertEquals(1, lecteurs.size)
        val lecteur = lecteurs.first()
        assertEquals("Awa Diallo", lecteur.nomComplet)
        assertEquals("awa@example.com", lecteur.email)
        assertEquals("L-012", lecteur.numeroCarte)
        assertEquals("Actif", lecteur.statut)
    }

    @Test
    fun `parseLecteur retourne null si l'entite est absente`() {
        val json = JsonParser.parseString("""{"success":true,"data":{}}""")
        assertNull(ApiParser.parseLecteur(json))
    }

    @Test
    fun `errorMessage extrait le message et les erreurs de validation`() {
        val json = JsonParser.parseString(
            """
            {
              "message": "The email field has already been taken.",
              "errors": {"email": ["The email field has already been taken."]}
            }
            """.trimIndent()
        )
        val (message, errors) = ApiParser.errorMessage(json, "Erreur")
        assertEquals("The email field has already been taken.", message)
        assertEquals("The email field has already been taken.", errors["email"])
    }
}
