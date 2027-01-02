package com.alikone.myapplication.data

import com.alikone.myapplication.data.model.AuthData
import com.alikone.myapplication.data.model.Categorie
import com.alikone.myapplication.data.model.Lecteur
import com.alikone.myapplication.data.model.Livre
import com.alikone.myapplication.data.model.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Verifie le mapping des modeles M1 vers le contrat M5 (adapte par M1LibraryRepositoryAdapter). */
class M1LibraryRepositoryAdapterMappingTest {

    @Test
    fun `auth M1 vers payload M5 conserve utilisateur et jeton`() {
        val payload = AuthData(
            user = User(id = 12, name = "Awa Traore", email = "awa@example.com", role = "bibliothecaire"),
            token = "jeton-123",
        ).toM5Payload()

        assertEquals(12L, payload.user.id)
        assertEquals("Awa Traore", payload.user.name)
        assertEquals("awa@example.com", payload.user.email)
        assertEquals("bibliothecaire", payload.user.role)
        assertEquals("jeton-123", payload.token)
    }

    @Test
    fun `auth M1 sans role retombe sur lecteur`() {
        val payload = AuthData(
            user = User(id = 1, name = "Ali", email = "ali@example.com", role = null),
            token = "t",
        ).toM5Payload()

        assertEquals("lecteur", payload.user.role)
    }

    @Test
    fun `livre M1 complet vers livre M5`() {
        val livre = Livre(
            id = 3,
            titre = "Le Petit Prince",
            auteur = "Antoine de Saint-Exupery",
            isbn = "978-2-07-040850-4",
            anneePublication = 1943,
            nombreExemplaires = 4,
            exemplairesDisponibles = 2,
            categorie = Categorie(id = 1, nom = "Conte"),
        ).toM5Livre()

        assertEquals(3L, livre.id)
        assertEquals("Le Petit Prince", livre.titre)
        assertEquals("Antoine de Saint-Exupery", livre.auteur)
        assertEquals("Conte", livre.categorie)
        assertEquals("978-2-07-040850-4", livre.isbn)
        assertEquals("1943", livre.anneePublication)
        assertEquals(4, livre.nombreExemplaires)
        assertEquals(2, livre.exemplairesDisponibles)
        // Champs absents du modele M1 : non inventes.
        assertNull(livre.editeur)
        assertNull(livre.description)
        assertNull(livre.langue)
    }

    @Test
    fun `livre M1 sans auteur ni categorie recoit les libelles par defaut`() {
        val livre = Livre(
            id = 7,
            titre = "Titre",
            auteur = "  ",
            categorie = null,
        ).toM5Livre()

        assertEquals("Auteur non renseigné", livre.auteur)
        assertEquals("Non classé", livre.categorie)
        assertNull(livre.anneePublication)
    }

    @Test
    fun `livre M1 avec categorie vide recoit Non classe`() {
        val livre = Livre(
            id = 8,
            titre = "Titre",
            auteur = "Auteur",
            categorie = Categorie(id = 2, nom = " "),
        ).toM5Livre()

        assertEquals("Non classé", livre.categorie)
    }

    @Test
    fun `lecteur M1 vers lecteur M5 compose le nom complet`() {
        val lecteur = Lecteur(
            id = 5,
            nom = "Diallo",
            prenom = "Amina",
            email = "amina@example.com",
            telephone = "0102030405",
        ).toM5Lecteur()

        assertEquals(5L, lecteur.id)
        assertEquals("Amina Diallo", lecteur.nomComplet)
        assertEquals("amina@example.com", lecteur.email)
        assertEquals("0102030405", lecteur.telephone)
        // Champs absents du modele M1 : non inventes.
        assertNull(lecteur.adresse)
        assertNull(lecteur.numeroCarte)
        assertNull(lecteur.dateInscription)
        assertNull(lecteur.statut)
    }

    @Test
    fun `lecteur M1 avec numero de carte conserve la carte fournie par l API`() {
        val lecteur = Lecteur(
            id = 1,
            nom = "Alice Benali",
            prenom = null,
            email = "alice.benali@etudiant.fr",
            telephone = null,
            numeroCarte = "CARD-2026-001",
        ).toM5Lecteur()

        assertEquals("Alice Benali", lecteur.nomComplet)
        assertEquals("CARD-2026-001", lecteur.numeroCarte)
        assertEquals("alice.benali@etudiant.fr", lecteur.email)
        assertNull(lecteur.telephone)
        assertNull(lecteur.adresse)
        assertNull(lecteur.dateInscription)
        assertNull(lecteur.statut)
    }

    @Test
    fun `lecteur M1 sans prenom ni nom recoit un libelle par defaut`() {
        val sansPrenom = Lecteur(id = 6, nom = "Kone", prenom = null).toM5Lecteur()
        assertEquals("Kone", sansPrenom.nomComplet)

        val vide = Lecteur(id = 7, nom = " ", prenom = "").toM5Lecteur()
        assertEquals("Lecteur", vide.nomComplet)
        assertTrue(vide.email.isNullOrBlank())
    }
}
