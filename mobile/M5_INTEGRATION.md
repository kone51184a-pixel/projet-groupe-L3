# M5 – Écrans Android : intégration avec M1, M3 et M4

## 1. État de l'intégration

- Fusion locale de `origin/main` (`348bc2c`, couche réseau M1 + écrans M4) dans `feature/ecrans-m5` (`3055b2e`, travail M5), finalisée par un commit de fusion local sur `feature/ecrans-m5` (aucun push, aucune PR).
- Conflits résolus dans :
  - `mobile/app/src/main/java/com/alikone/myapplication/MainActivity.kt`
  - `mobile/app/src/main/java/com/alikone/myapplication/AppContainer.kt`
  - `mobile/app/build.gradle.kts`
  - `mobile/gradle/libs.versions.toml`
  - `mobile/app/src/main/AndroidManifest.xml`
- Contrôle distant effectué le 27/12/2026 (`git fetch origin --prune`) : `origin/main` = `348bc2c`, `feature/auth` = `cdd0682`, `feature/couche-reseau` = `dcb90cc`, `feature/ecrans-emprunts` = `37baa43`, `fix/role-inscription` = `2741964`. **Aucune route livres / lecteurs / catégories / emprunts n'est présente dans `origin/main`** : `backend/routes/api.php` n'expose que l'authentification.

## 2. Architecture après fusion

```
mobile/app/src/main/java/com/alikone/myapplication/
├── MainActivity.kt                      # crée/obtient AppContainer puis affiche LibraryApp(container)
├── AppContainer.kt                      # conteneur unique (singleton) : session M1 + repositories M1 + adaptateur M5
├── data/
│   ├── local/SessionManager.kt          # M1 : source de vérité unique de la session (jeton, id, nom, e-mail, rôle)
│   ├── remote/                          # M1 : RetrofitClient, ApiService, Config (DONNEES_DE_TEST)
│   ├── model/                           # M1 : ApiResponse, Auth, Bibliotheque (Livre, Lecteur, Emprunt…)
│   ├── repository/                      # M1 : AuthRepository, BibliothequeRepository, Resultat, DonneesTest
│   ├── M1LibraryRepositoryAdapter.kt    # adapte les repositories M1 au contrat LibraryRepository utilisé par M5
│   └── Models.kt / LibraryRepository.kt / ApiService.kt / ApiParser.kt / ApiClient.kt / ApiConfig.kt / SessionManager.kt
│                                        # ancienne couche réseau M5 conservée (tests uniquement, non branchée à l'exécution)
└── ui/
    ├── auth/                            # M5 : LoginScreen, LoginViewModel, RegisterScreen, RegisterViewModel, AuthValidation
    │                                    # M1 : AuthViewModel, AuthComponents, EcranTestConnexion (hors navigation)
    ├── catalogue/                       # M5 : CatalogueScreen, BookDetailScreen, ViewModels, recherche locale
    ├── lecteurs/                        # M5 : LecteursScreen, LecteurDetailScreen, ViewModels
    ├── emprunts/                        # M4 : EmpruntsScreen, HistoriqueScreen, RetardsScreen, ViewModels
    ├── accueil/                         # M1 : AccueilScreen (conservé, hors navigation unifiée)
    ├── common/                          # M5 : UiState, StateViews, composants, formats
    ├── commun/                          # M1/M4 : UiState, Composants, Dates
    ├── navigation/
    │   ├── Routes.kt                    # objet Routes unique
    │   ├── AppNavigation.kt             # navigation unique LibraryApp + barre inférieure 5 onglets
    │   └── AppNavHost.kt                # simple alias de compatibilité vers LibraryApp
    └── theme/
```

- **Un seul conteneur** : `AppContainer.get(context)` (singleton) expose `session`, `auth`, `bibliotheque` et `repository` (adaptateur M5).
- **Une seule session** : `AppContainer.session` (`data.local.SessionManager` de M1) est la seule utilisée à l'exécution. L'ancien `data.SessionManager` M5 n'est plus branché dans `AppContainer` ni dans l'adaptateur.
- **Écrans M5 branchés sur M1** : les ViewModels M5 conservent leur contrat `LibraryRepository` ; `M1LibraryRepositoryAdapter` appelle `AuthRepository` et `BibliothequeRepository` de M1, convertit les modèles et les résultats, et ne parle jamais directement à Retrofit.
- **Navigation unique** : `LibraryApp(container)` dans `ui/navigation/AppNavigation.kt` ; un seul `object Routes` dans `Routes.kt`. La barre inférieure donne accès à Catalogue, Lecteurs, Emprunts, Historique et Retards. Les détails livre et lecteur et la déconnexion sont conservés.
- **Placeholders remplacés** : les routes M5 de l'ancien `AppNavHost` (`EcranAFaire`, `EcranTestConnexion`) ne sont plus utilisées par la navigation ; les vrais écrans M5 et M4 sont affichés.
- **Pas de navigation en double** : `AppNavHost()` ne crée pas de second `NavHost`, il appelle simplement `LibraryApp` avec le conteneur existant.

## 3. Inscription, session et rôles

- `POST /api/register` est appelé via `AuthRepository` de M1 avec `name`, `email`, `password`, `password_confirmation` et le rôle par défaut `lecteur` du modèle `RegisterRequest` M1.
- `M1LibraryRepositoryAdapter.register(...)` **ignore le paramètre `role`** : l'écran d'inscription ne propose plus de choix « Bibliothécaire » et affiche « Un compte créé depuis l'application est enregistré comme lecteur. ».
- `POST /api/login`, `GET /api/user`, `POST /api/logout` restent ceux de M1 ; `AuthRepository` enregistre le jeton Sanctum, l'identifiant, le nom, l'e-mail et le rôle dans `SessionManager` M1.
- La déconnexion passe par `AuthRepository.logout()` (M1), qui ferme la session locale même en cas d'échec réseau.
- **Adaptations d'intégration mobile limitées** :
  - `data/local/SessionManager.kt` (M1) conserve en plus `utilisateurId` et `email`, nécessaires au profil `UserSession` M5 (`AppContainer.currentUser`). Le nom, le jeton et le rôle existaient déjà.
  - `AuthRepository.enregistrer(...)` enregistre ces deux champs après login/register.
  - `AppContainer.currentUser` mappe désormais `id = session.utilisateurId?.toLong()` et `email = session.email.orEmpty()`.
  - Dans `M1LibraryRepositoryAdapter`, les fonctions de mapping sont extraites en fonctions `internal` de premier niveau (`AuthData.toM5Payload()`, `Livre.toM5Livre()`, `Lecteur.toM5Lecteur()`) pour être testées unitairement ; le comportement ne change pas.
  - Aucun autre code M1/M4 n'a été modifié.
- **Rôle côté serveur** : le backend de `origin/main` accepte toujours un champ `role` optionnel (défaut `lecteur`). L'inscription réelle depuis l'application crée bien un `lecteur` (vérifié en base), mais un appel direct à `POST /api/register` avec `role=bibliothecaire` est encore accepté sur `origin/main`. La branche distante `origin/fix/role-inscription` (`2741964`, « Force le role lecteur a l'inscription ») corrige ce point côté backend mais n'est pas encore fusionnée dans `main`. L'application n'a pas été modifiée côté backend.

## 4. Contrat API, raccordements et limites

### Authentification (M1, réelle)

| Requête | Corps | Réponse succès |
|---|---|---|
| `POST /api/register` | `name`, `email`, `password`, `password_confirmation` (`role` par défaut `lecteur` dans le modèle M1, ignoré s'il est fourni à l'adaptateur) | 201 `data.user`, `data.token` |
| `POST /api/login` | `email`, `password` | 200 `data.user`, `data.token` ; 401 `message` |
| `GET /api/user` | en-tête Bearer | 200 `data` utilisateur |
| `POST /api/logout` | en-tête Bearer | 200 ; la session locale est fermée dans tous les cas |

### Livres et lecteurs (M3, routes non publiées dans le backend actuel)

| Requête déclarée dans `data/remote/ApiService.kt` (M1) | Usage M5 |
|---|---|
| `GET /api/livres` | catalogue complet ; la recherche M5 reste locale (titre/auteur, casse/accents ignorés). Le paramètre `recherche` existe dans `ApiService` mais l'adaptateur appelle `livres()` sans filtre serveur. |
| `GET /api/livres/{id}` | fiche détail d'un livre |
| `GET /api/lecteurs` | liste des lecteurs et recherche du lecteur pour la fiche détail |

- Ces trois routes restent marquées « à confirmer » dans `ApiService.kt`. Le backend Laravel présent dans le dépôt n'expose que l'authentification (`routes/api.php` contient le commentaire « Les routes protegees des autres membres viendront ici »).
- `GET /api/lecteurs/{id}` **n'est pas déclarée** dans `ApiService` M1. L'adaptateur `getLecteur(id)` recharge `GET /api/lecteurs` puis cherche l'identifiant dans la liste (message « Lecteur introuvable. » sinon).
- En l'état, sur le vrai backend Laravel, le catalogue et les lecteurs affichent donc l'état d'erreur « Ressource introuvable. » avec le bouton « Réessayer » (vérifié sur émulateur).
- Limites des modèles M1 exploitées par l'adaptateur :
  - `data.model.Livre` M1 ne contient pas `editeur`, `description` ni `langue` : ces champs restent absents (`null`) et s'affichent « Non renseigné » / « Aucune description disponible pour ce livre. » dans la fiche M5. L'adaptateur ne les invente pas.
  - `data.model.Lecteur` M1 ne contient ni `adresse`, ni `numero_carte`, ni `date_inscription`, ni `statut` : la fiche les affiche « Non renseigné » et aucun badge de statut n'est affiché. La liste n'affiche que les initiales, le nom complet, l'e-mail et le téléphone.
  - Mappings par défaut ajoutés : `auteur` vide → `Auteur non renseigné` ; `categorie` absente ou vide → `Non classé` ; `nomComplet` vide → `Lecteur` ; rôle vide → `lecteur`.

### Emprunts (M4, mode démonstration)

- `Config.DONNEES_DE_TEST = true` est conservé : les écrans Emprunts, Historique et Retards travaillent sur `DonneesTest.kt` (données fictives), pas sur Laravel.
- Un bandeau « Mode démonstration : emprunts fictifs (API M4 non branchée). » est affiché sur ces trois écrans quand le mode test est actif.
- Les routes `GET /api/emprunts`, `GET /api/emprunts/retards`, `POST /api/emprunts` et `POST /api/emprunts/{id}/retour` sont déclarées dans `ApiService` M1 mais absentes du backend actuel ; passer `DONNEES_DE_TEST` à `false` devra être validé après disponibilité réelle de ces routes.

### Configuration réseau et manifeste

- `compileSdk` est passé à **37** (les versions `core-ktx 1.19.1` et `lifecycle 2.11.1` l'exigent) ; `targetSdk` reste 36.
- Dépendances unifiées : Retrofit 3.0.0, converter-gson, OkHttp 4.12.0, Navigation Compose 2.9.8, Lifecycle Compose 2.11.1, material-icons-core, kotlinx-coroutines-test. Les alias `retrofit-converter-gson` (M5) et `retrofit-gson` (M1) ont été fusionnés en un seul alias.
- Manifeste : permission `INTERNET` conservée ; `usesCleartextTraffic="true"` retiré au profit de `networkSecurityConfig` limité à `10.0.2.2`, `localhost` et `127.0.0.1`.
- `RetrofitClient.BASE_URL = "http://10.0.2.2:8000/api/"` : cette adresse correspond à la machine hôte vue depuis l'émulateur Android. Un téléphone physique nécessiterait une autre adresse IP et une mise à jour de `network_security_config`.

## 5. Captures d'écran et provenance des données

Captures refaites le **27/12/2026** sur l'émulateur `Pixel_8_API_36` (Android 16 / API 36, 1080 × 2400), avec l'APK debug construit après fusion (`app-debug.apk`). Les 13 fichiers sont dans `mobile/docs/captures/`.

| Fichier | Écran | Source des données affichées |
|---|---|---|
| `01_connexion.png` | Connexion | Interface réelle, aucun appel de données |
| `02_inscription.png` | Inscription (sans choix de rôle, mention « lecteur ») | Interface réelle, aucun appel de données |
| `03_inscription_validation.png` | Validation locale du formulaire d'inscription | Interface réelle, aucun appel de données |
| `04_catalogue.png` | Catalogue (8 livres) | **Données simulées** : serveur mock local temporaire hors dépôt, conforme au contrat JSON de `ApiService` M1 ; M3 n'a pas publié ces routes |
| `05_catalogue_recherche.png` | Recherche « mariama » (2 résultats) | **Données simulées** (même serveur mock) ; filtrage local réel de l'application |
| `06_aucun_resultat.png` | Recherche « victor hugo » (aucun résultat) | **Données simulées** (même serveur mock) ; filtrage local réel |
| `07_detail_livre.png` | Détail du livre « Le Petit Prince » | **Données simulées** (même serveur mock) ; les champs absents du modèle M1 sont affichés « Non renseigné » |
| `08_lecteurs.png` | Liste de 6 lecteurs | **Données simulées** (même serveur mock) |
| `09_fiche_lecteur.png` | Fiche d'Aminata Traoré | **Données simulées** (même serveur mock) |
| `10_erreur_catalogue.png` | Erreur catalogue + « Réessayer » | **Backend Laravel réel** après inscription réelle dans l'application : `GET /api/livres` renvoie 404 « Ressource introuvable. » car la route M3 n'existe pas |
| `11_emprunts_demo.png` | Emprunts en cours + barre 5 onglets | **Mode démonstration M4** : `DonneesTest.kt` (`Config.DONNEES_DE_TEST = true`), bandeau affiché ; pas de données Laravel |
| `12_historique_demo.png` | Historique des emprunts | **Mode démonstration M4** : `DonneesTest.kt`, bandeau affiché |
| `13_retards_demo.png` | Retards | **Mode démonstration M4** : `DonneesTest.kt`, bandeau affiché |

Les captures `01`–`03` montrent l'interface réelle ; `04`–`09` ne doivent pas être présentées comme provenant de Laravel. Aucune autre capture de l'ancien jeu du 24/12/2026 n'est conservée dans le dépôt.

## 6. Vérifications réellement effectuées

- **Compilation** : `assembleDebug` réussie avec Gradle 9.8.0 présent en cache et JDK 21 (le wrapper Gradle 9.4.1 n'a pas pu être téléchargé dans cet environnement ; wrapper non modifié). APK debug généré dans `mobile/app/build/outputs/apk/debug/app-debug.apk`.
- **Tests unitaires** : `testDebugUnitTest` réussi — **30 tests, 0 échec** :
  - `ApiParserTest` : 8 tests (parsing de l'ancienne couche M5 conservée) ;
  - `M1LibraryRepositoryAdapterMappingTest` : 7 tests (mapping auth, livre, lecteur, valeurs par défaut et champs absents) ;
  - `AuthValidationTest` : 6 tests ;
  - `AuthViewModelTest` : 4 tests ;
  - `CatalogueFiltersTest` : 4 tests ;
  - `ExampleUnitTest` : 1 test.
- **Backend Laravel réellement lancé localement** (PHP 8.2.12, `.env` local ignoré par Git, base SQLite temporaire dans `%TEMP%` avec migrations) :
  - inscription depuis l'application de Moussa Diarra (`moussa.diarra@example.com`) → 201, utilisateur créé avec `role = lecteur` en base, arrivée sur le catalogue ;
  - catalogue sur vrai backend → erreur « Ressource introuvable. » (route `GET /api/livres` absente) avec état d'erreur et bouton « Réessayer » ;
  - déconnexion depuis l'application → `POST /api/logout` 200, jeton supprimé en base, retour à l'écran de connexion ;
  - connexion réelle avec le compte créé → `POST /api/login` 200, nouveau jeton, arrivée sur le catalogue ;
  - fermeture forcée puis relance de l'application → session restaurée, écran de démarrage sur Catalogue avec « Moussa Diarra · Lecteur » ;
  - nouvelle déconnexion → jeton supprimé, retour à la connexion.
- **Émulateur `Pixel_8_API_36`** : APK debug installé, parcours réalisés et captures ci-dessus. Les écrans M4 en mode démonstration ont été vérifiés avec le bandeau et la barre à 5 onglets.
- **Serveur mock temporaire (hors dépôt, arrêté après les captures)** : utilisé uniquement pour les captures catalogue / lecteurs (`04`–`09`), avec le format JSON attendu par `ApiService` M1. Il n'est pas livré dans le dépôt.
- **Non vérifié** :
  - appels réels aux routes M3 livres / lecteurs (elles n'existent pas dans le backend) ;
  - appels réels aux routes M4 emprunts et comportement avec `DONNEES_DE_TEST = false` ;
  - téléphone physique (configuration cleartext limitée à l'hôte local de l'émulateur) ;
  - tests instrumentés Android (`androidTest`), seuls les tests unitaires JVM ont été exécutés.

## 7. Éléments à confirmer avec M1 / M3 / M4

1. **M3** : publier les routes livres / lecteurs / catégories et confirmer leur contrat exact (méthodes, réponses, pagination éventuelle) ; ajouter `GET /api/lecteurs/{id}` si disponible, sinon confirmer que la recherche dans `GET /api/lecteurs` convient.
2. **M3 / M1** : exposer les champs manquants (`editeur`, `description`, `langue` pour `Livre` ; `adresse`, `numero_carte`, `date_inscription`, `statut` pour `Lecteur`) dans les modèles intermédiaires si le backend les fournit.
3. **M1** : fusionner `origin/fix/role-inscription` dans `main` pour forcer `role = lecteur` côté serveur ; confirmer que l'inscription mobile ne doit jamais permettre de créer un bibliothécaire.
4. **M4** : publier les routes emprunts et valider le passage de `Config.DONNEES_DE_TEST` à `false` ; en attendant, les captures M4 restent explicitement en mode démonstration.
5. **M1 / M5** : décider du nettoyage des anciens fichiers réseau M5 (`data/ApiService.kt`, `ApiClient.kt`, `ApiConfig.kt`, `ApiParser.kt`, `NetworkLibraryRepository`, `data/SessionManager.kt`, `ui/auth/AuthViewModel.kt`, `EcranTestConnexion.kt`, `ui/accueil/AccueilScreen.kt`) devenus non branchés à l'exécution mais conservés pour certains tests ; ne pas les supprimer sans accord.
6. **Commun** : valider le contrat de recherche (locale côté M5 aujourd'hui, paramètre `recherche` prévu dans `ApiService`) et la pagination éventuelle du catalogue.
7. **Commun** : prévoir un test sur téléphone physique ou une configuration d'adresse IP dédiée si l'application doit être utilisée hors émulateur.
