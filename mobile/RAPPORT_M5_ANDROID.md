# Section – Application Android (M5)

## 1. Présentation générale

L'application Android du projet **Gestion de bibliothèque** est développée en Kotlin avec Jetpack Compose et Material 3. Elle consomme l'API REST JSON Laravel via Retrofit et Gson. La partie M5 regroupe les écrans d'authentification, le catalogue avec recherche, le détail d'un livre, la liste et la fiche des lecteurs, ainsi que la gestion des états de chargement, d'erreur et de liste vide.

L'architecture suit une séparation simple en couches :

- **Couche données** (`data/`) : `ApiService` (interface Retrofit), `ApiClient` (OkHttp + jeton Bearer), `ApiParser` (mapping JSON tolérant), `LibraryRepository` (interface et implémentation réseau), `SessionManager` (jeton Sanctum et profil dans `SharedPreferences`) et les modèles `Livre`, `Lecteur`, `UserSession`.
- **ViewModels** (`ui/auth`, `ui/catalogue`, `ui/lecteurs`) : exposent un état immuable via `StateFlow` et exécutent les appels réseau dans `viewModelScope`.
- **Interface** : écrans Compose organisés par fonctionnalité, composants communs d'état (`LoadingState`, `ErrorState`, `EmptyState`), navigation par `NavHost` et barre inférieure à deux onglets (Catalogue, Lecteurs).
- **Injection légère** : `AppContainer` construit manuellement les dépendances, sans bibliothèque d'injection supplémentaire.

## 2. Écrans réalisés

### 2.1 Connexion et inscription

L'écran de connexion utilise l'API réelle de M1 (`POST /api/login`) : adresse e-mail et mot de passe, bouton de visibilité du mot de passe, validation locale (champ obligatoire, format d'e-mail) et messages d'erreur explicites (identifiants incorrects, serveur injoignable). L'écran d'inscription envoie `name`, `email`, `password`, `password_confirmation` et `role` (`lecteur` ou `bibliothecaire`) à `POST /api/register`, avec validation du mot de passe (8 caractères minimum et confirmation identique). Après succès, le jeton Sanctum et le profil sont conservés localement ; la session est restaurée au redémarrage de l'application.

![Écran de connexion](docs/captures/01_connexion.png)

![Écran d'inscription](docs/captures/02_inscription.png)

![Validation du formulaire d'inscription](docs/captures/03_inscription_validation.png)

### 2.2 Catalogue et recherche

Le catalogue charge les livres depuis `GET /api/livres` et les présente sous forme de cartes (couverture avec initiales, titre, auteur, catégorie, année, badge de disponibilité). La barre de recherche filtre en temps réel par **titre ou auteur**, sans tenir compte de la casse ni des accents. Un compteur de résultats, un état vide spécifique (« Aucun résultat ») et un bouton d'effacement sont prévus. L'écran gère le chargement, l'erreur avec bouton « Réessayer », l'actualisation et la déconnexion.

![Catalogue des livres](docs/captures/04_catalogue.png)

![Recherche par auteur](docs/captures/05_catalogue_recherche.png)

![Recherche sans résultat](docs/captures/06_aucun_resultat.png)

### 2.3 Détail d'un livre

La fiche d'un livre est chargée depuis `GET /api/livres/{id}`. Elle affiche le titre, l'auteur, la catégorie, la disponibilité, l'ISBN, l'éditeur, l'année de publication, la langue, le nombre d'exemplaires disponibles et la description. Les champs absents sont affichés comme « Non renseigné ».

![Détail d'un livre](docs/captures/07_detail_livre.png)

### 2.4 Liste et fiche des lecteurs

L'onglet **Lecteurs** charge `GET /api/lecteurs` et affiche chaque lecteur avec ses initiales, son nom complet, son e-mail, son téléphone, son numéro de carte et un badge de statut (Actif / Inactif). La fiche détaillée (`GET /api/lecteurs/{id}`) regroupe les coordonnées (e-mail, téléphone, adresse) et les informations d'inscription (numéro de carte, date d'inscription formatée, statut).

![Liste des lecteurs](docs/captures/08_lecteurs.png)

![Fiche d'un lecteur](docs/captures/09_fiche_lecteur.png)

### 2.5 Gestion des états

Chaque écran de données s'appuie sur un état scellé `UiState` (`Loading`, `Success`, `Error`) complété par un état vide :
- **Chargement** : indicateur circulaire et message contextuel ;
- **Erreur** : message lisible (serveur injoignable, session expirée, ressource introuvable, erreur 5xx) et bouton « Réessayer » ;
- **Liste vide** : message dédié (catalogue vide, aucun résultat de recherche, aucun lecteur) avec action adaptée ;
- **Contenu chargé** : liste ou fiche complète.

![État d'erreur avec réessai](docs/captures/10_erreur_catalogue.png)

## 3. Navigation

La navigation repose sur un `NavHost` unique :

- `login` → `register` (retour possible) ;
- après connexion ou inscription → `catalogue` (racine de l'application connectée) ;
- onglets `catalogue` et `lecteurs` via la barre inférieure, avec sauvegarde/restauration de l'état des onglets ;
- `catalogue` → `livre/{livreId}` et `lecteurs` → `lecteur/{lecteurId}` (retour par la flèche ou le bouton système) ;
- déconnexion → retour à `login` après suppression de la session locale et appel best-effort de `POST /api/logout`.

## 4. Vérifications et limites

- Compilation Android réussie (`assembleDebug`) et **27 tests unitaires** réussis (parsing des réponses JSON, recherche titre/auteur, validation des formulaires, ViewModels avec repository simulé).
- Parcours vérifiés sur émulateur Android 16 (Pixel 8) : connexion, inscription, catalogue, recherche, détail livre, lecteurs, fiche lecteur, erreur réseau et réessai, persistance de session.
- **Limite actuelle** : les routes Laravel livres et lecteurs de M3 ne sont pas encore publiées dans le dépôt. Les captures ci-dessus ont donc été prises sur l'émulateur avec un serveur local temporaire (hors dépôt) conforme au contrat JSON attendu, tandis que le format d'authentification reproduit celui de `AuthController`. Les endpoints et champs exacts restent à valider avec M3 ; le mapping est centralisé dans `ApiParser.kt`.
- La recherche est effectuée localement sur la liste chargée (aucun paramètre de recherche serveur n'a été inventé) ; la pagination complète du catalogue pourra être ajoutée selon l'API finale.
