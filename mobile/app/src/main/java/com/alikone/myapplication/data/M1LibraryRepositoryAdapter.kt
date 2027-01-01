package com.alikone.myapplication.data

import com.alikone.myapplication.data.model.AuthData
import com.alikone.myapplication.data.repository.AuthRepository
import com.alikone.myapplication.data.repository.BibliothequeRepository
import com.alikone.myapplication.data.repository.Resultat

/** Adapte les repositories typés de M1 au contrat utilisé par les ViewModels M5. */
class M1LibraryRepositoryAdapter(
    private val auth: AuthRepository,
    private val bibliotheque: BibliothequeRepository,
) : LibraryRepository {

    override suspend fun login(email: String, password: String): ApiResult<AuthPayload> =
        auth.login(email, password).toM5Result { it.toM5Payload() }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
        role: String,
    ): ApiResult<AuthPayload> =
        // Le rôle n'est pas transmis : POST /api/register crée toujours un lecteur depuis l'application.
        auth.register(name, email, password, passwordConfirmation).toM5Result { it.toM5Payload() }

    override suspend fun logout() {
        // AuthRepository M1 ferme la session locale même si l'appel réseau échoue.
        auth.logout()
    }

    override suspend fun getLivres(): ApiResult<List<Livre>> =
        bibliotheque.livres().toM5Result { livres -> livres.map { it.toM5Livre() } }

    override suspend fun getLivre(id: Long): ApiResult<Livre> =
        bibliotheque.livre(id.toInt()).toM5Result { it.toM5Livre() }

    override suspend fun getLecteurs(): ApiResult<List<Lecteur>> =
        bibliotheque.lecteurs().toM5Result { lecteurs -> lecteurs.map { it.toM5Lecteur() } }

    // M1 n'a pas de route GET /api/lecteurs/{id} : on cherche dans la liste chargée.
    override suspend fun getLecteur(id: Long): ApiResult<Lecteur> =
        when (val resultat = bibliotheque.lecteurs()) {
            is Resultat.Succes -> {
                val lecteur = resultat.donnees.firstOrNull { it.id.toLong() == id }?.toM5Lecteur()
                if (lecteur != null) ApiResult.Success(lecteur)
                else ApiResult.Error("Lecteur introuvable.")
            }
            is Resultat.Erreur -> ApiResult.Error(resultat.message)
        }

    private inline fun <T, R> Resultat<T>.toM5Result(transform: (T) -> R): ApiResult<R> = when (this) {
        is Resultat.Succes -> runCatching { ApiResult.Success(transform(donnees)) }
            .getOrElse { ApiResult.Error(it.message ?: "Donnée indisponible.") }
        is Resultat.Erreur -> ApiResult.Error(message)
    }
}

internal fun AuthData.toM5Payload() = AuthPayload(
    user = UserSession(
        id = user.id.toLong(),
        name = user.name,
        email = user.email,
        role = user.role.orEmpty().ifBlank { "lecteur" },
    ),
    token = token,
)

// Les modèles M1 ne contiennent ni éditeur, ni description, ni langue.
internal fun com.alikone.myapplication.data.model.Livre.toM5Livre() = Livre(
    id = id.toLong(),
    titre = titre,
    auteur = auteur.orEmpty().ifBlank { "Auteur non renseigné" },
    categorie = categorie?.nom.orEmpty().ifBlank { "Non classé" },
    isbn = isbn,
    anneePublication = anneePublication?.toString(),
    nombreExemplaires = nombreExemplaires,
    exemplairesDisponibles = exemplairesDisponibles,
)

// Les modèles M1 ne contiennent pas adresse, date d'inscription ni statut (le numéro de carte est fourni par l'API).
internal fun com.alikone.myapplication.data.model.Lecteur.toM5Lecteur() = Lecteur(
    id = id.toLong(),
    nomComplet = listOfNotNull(
        prenom?.takeIf(String::isNotBlank),
        nom.takeIf(String::isNotBlank),
    ).joinToString(" ").ifBlank { "Lecteur" },
    email = email,
    telephone = telephone,
    numeroCarte = numeroCarte?.takeIf(String::isNotBlank),
)
