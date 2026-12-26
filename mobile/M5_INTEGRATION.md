# M5 – Écrans Android : compte rendu d'intégration

## 1. État du dépôt avant M5

- `backend/` : API Laravel 12 + Sanctum de M1 (`feature/auth` fusionnée) : `POST /api/register`, `POST /api/login`, `GET /api/user`, `POST /api/logout`. Les réponses suivent l'enveloppe `{ success, message, data }` ; l'utilisateur contient `id`, `name`, `email`, `role` (`lecteur` ou `bibliothecaire`).
- `mobile/` : squelette Jetpack Compose (Kotlin 2.2.10, Compose BOM 2026.02.01, Material 3, AGP 9.2.1) avec un seul écran « Hello Android ».
- **Absents au moment du travail** : couche réseau Android de M1 (Retrofit, modèles, ViewModels, navigation) et routes Laravel livres / lecteurs / catégories de M2–M3. Aucune branche distante correspondante n'était publiée.

## 2. Architecture M5 ajoutée

```
mobile/app/src/main/java/com/alikone/myapplication/
├── AppContainer.kt                 # graphe de dépendances manuel (sans Hilt)
├── data/
│   ├── ApiConfig.kt                # BASE_URL = http://10.0.2.2:8000/api/
│   ├── ApiService.kt               # interface Retrofit (auth + livres + lecteurs)
│   ├── ApiClient.kt                # OkHttp + en-tête Authorization: Bearer <token>
│   ├── ApiParser.kt                # mapping JSON tolérant -> modèles métier
│   ├── LibraryRepository.kt        # interface + implémentation réseau
│   ├── Models.kt                   # Livre, Lecteur, UserSession, ApiResult...
│   └── SessionManager.kt           # SharedPreferences : token + profil
└── ui/
    ├── auth/                       # LoginScreen, RegisterScreen, ViewModels, validation
    ├── catalogue/                  # CatalogueScreen, BookDetailScreen, recherche locale
    ├── lecteurs/                   # LecteursScreen, LecteurDetailScreen
    ├── common/                     # UiState, composants d'état, formats
    ├── navigation/AppNavigation.kt # NavHost + barre inférieure Catalogue / Lecteurs
    └── theme/                      # thème existant conservé
```

Les écrans ne dépendent que de l'interface `LibraryRepository`. Si M1 publie sa propre couche réseau, il suffit d'adapter `NetworkLibraryRepository` / `ApiService` / `SessionManager` (ou de fournir une autre implémentation de `LibraryRepository` dans `AppContainer`) sans toucher aux écrans ni aux ViewModels.

## 3. Contrat API utilisé

### Authentification (réel, aligné sur `AuthController` de M1)

| Requête | Corps | Réponse succès |
|---|---|---|
| `POST /api/register` | `name`, `email`, `password`, `password_confirmation`, `role` (`lecteur`/`bibliothecaire`) | 201 `data.user`, `data.token` |
| `POST /api/login` | `email`, `password` | 200 `data.user`, `data.token` ; 401 `message` |
| `POST /api/logout` | en-tête Bearer | 200 (appel best-effort, 3 s max, la session locale est toujours effacée) |

Erreurs 422 : `errors` est lu pour afficher les messages par champ ; les erreurs réseau / 401 / 404 / 5xx sont traduites en messages compréhensibles avec bouton « Réessayer ».

### Livres et lecteurs (hypothèses à valider avec M3 – routes absentes du backend actuel)

| Requête | Usage M5 |
|---|---|
| `GET /api/livres` | catalogue complet, puis recherche locale par titre ou auteur |
| `GET /api/livres/{id}` | fiche détail d'un livre |
| `GET /api/lecteurs` | liste des lecteurs |
| `GET /api/lecteurs/{id}` | fiche d'un lecteur |

Le jeton Bearer est envoyé automatiquement s'il existe (donc compatible avec des routes protégées par `auth:sanctum` comme avec des routes publiques).

`ApiParser` accepte volontairement plusieurs variantes pour réduire le couplage tant que M3 n'a pas publié son contrat :
- enveloppe `{ success, message, data }` ou réponse directe ;
- liste directe, `{ data: [...] }`, `{ data: { data: [...] } }` (pagination Laravel, première page) ou `{ livres: [...] }` / `{ lecteurs: [...] }` ;
- détail `data` direct ou `{ livre: {...} }` / `{ lecteur: {...} }` ;
- relations `auteur` / `categorie` en texte ou en objet (`nom`, `prenom`, `libelle`...) ;
- champs livres : `id`, `titre`/`title`, `auteur`/`auteur_nom`/`nom_auteur`, `categorie`/`categorie_nom`/`nom_categorie`, `isbn`, `editeur`, `annee_publication`/`annee`, `description`/`resume`, `langue`, `nombre_exemplaires`/`nb_exemplaires`/`exemplaires` (tableau), `exemplaires_disponibles`/`disponibles`/`disponible` (booléen) ;
- champs lecteurs : `id`, `prenom` + `nom` (ou `nom`/`nom_complet`/`name`), `email`, `telephone`/`tel`/`phone`, `adresse`, `numero_carte`/`matricule`, `date_inscription`/`created_at`, `statut`/`actif`.

Points à confirmer avec M3 :
1. noms exacts des routes et des champs JSON (sinon ajuster uniquement `ApiParser.kt`) ;
2. recherche : M5 filtre **localement** la liste chargée (aucun paramètre de requête inventé) ; si M3 expose `?search=` ou `?titre=`/`?auteur=`, on pourra déléguer la recherche au serveur ;
3. pagination : seule la première page est affichée actuellement ; prévoir un chargement paginé si le catalogue est grand ;
4. protection éventuelle des routes livres/lecteurs par rôle `bibliothecaire` : aucune restriction d'accès n'a été inventée côté mobile.

## 4. Raccordement avec le travail du groupe

- **M1 (auth + réseau + navigation)** : les endpoints et le format d'authentification réels sont utilisés. `SessionManager` conserve le jeton Sanctum et le profil dans `SharedPreferences` (pas de nouvelle dépendance). La navigation est centralisée dans `ui/navigation/AppNavigation.kt` ; M1 peut y greffer ses écrans Emprunts / Historique / Retards.
- **M2 (migrations/modèles)** : aucun accès direct à la base ; seuls les formats JSON comptent.
- **M3 (API livres/lecteurs)** : le backend doit exposer les routes du tableau ci-dessus ; en attendant, l'application affiche l'état d'erreur avec « Réessayer ». Les captures ont été réalisées avec un serveur local temporaire **hors dépôt** simulant ce contrat (l'authentification reprend exactement la réponse de `AuthController`).
- **M4 (emprunts)** : non traité par M5.

## 5. Vérifications réellement effectuées

- **Compilation** : `testDebugUnitTest` et `assembleDebug` réussis (APK debug généré). Le wrapper Gradle 9.4.1 n'a pas pu être téléchargé dans cet environnement (`services.gradle.org` inaccessible) ; compilation lancée avec Gradle 9.8.0 déjà présent en cache + JDK 21. Le wrapper du dépôt n'a pas été modifié.
- **Correction de configuration nécessaire** : `compileSdk` est passé de `36.1` à `37` car les dépendances déjà présentes (`androidx.core:core-ktx:1.19.1`, `lifecycle 2.11.1`) exigent l'API 37. `targetSdk` reste 36.
- **Tests unitaires** : 27 tests, 0 échec (parsing JSON auth/livres/lecteurs, filtrage titre/auteur avec accents, validation des formulaires, ViewModels de connexion/inscription avec repository simulé).
- **Émulateur** : Pixel 8 API 36 (Android 16), APK debug installé et parcours vérifiés contre le serveur temporaire : connexion, inscription (rôle bibliothécaire), catalogue chargé, recherche « hugo », recherche sans résultat, détail livre, onglet Lecteurs, fiche Awa Diallo, erreur réseau puis récupération via « Réessayer », persistance de session après redémarrage.
- **Non vérifié** : le backend Laravel réel n'a pas été démarré pour les routes livres/lecteurs (elles n'existent pas encore) ; seuls les formats de `AuthController` ont été relus et reproduits.

## 6. Prochaines étapes

1. M3 publie les routes livres/lecteurs (ou confirme le contrat) puis ajuster `ApiParser.kt` si nécessaire.
2. M1 fusionne sa couche réseau/navigation et remplace `NetworkLibraryRepository` / `AppContainer` si elle diffère.
3. Décider de la protection par rôle des écrans Lecteurs (actuellement visibles par tout utilisateur connecté).
4. Refaire éventuellement les captures `mobile/docs/captures/` contre le backend Laravel final avant le rapport.
