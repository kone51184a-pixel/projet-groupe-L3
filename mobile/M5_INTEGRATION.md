# M5 – Écrans Android : intégration avec M1, M3 et M4

## 1. État de l'intégration au 02/01/2027

- Contrôle distant effectué le 02/01/2027 (`git fetch origin --prune`) :
  - `origin/main` = `52a8078` (« Merge pull request #8 from kone51184a-pixel/feature/integration-finale »), qui contient déjà la fusion de la PR #5 (`0117010`, M5), la PR #4 (`8cadfc7`, rôle forcé à l'inscription), la PR #7 (`bf891a9`, API emprunts M4) et l'intégration finale (`1e66809`, routes livres/lecteurs et application branchée sur la vraie API).
  - La PR #5 `Intègre les écrans Android M5` a été **fusionnée le 31/12/2026** (`0117010`) ; elle est donc fermée et ne peut plus afficher de nouveaux commits. Le travail de finalisation est ajouté sur `feature/ecrans-m5` après mise à niveau de la branche sur `origin/main`.
- La branche `feature/ecrans-m5` a été avancée en fast-forward jusqu'à `52a8078` (aucun commit réécrit, aucun force push), puis complétée par les corrections M5 décrites ci-dessous.
- Routes réellement exposées par `backend/routes/api.php` sur `origin/main` :
  - public : `GET /api`, `POST /api/register`, `POST /api/login` ;
  - authentifié (`auth:sanctum`) : `GET /api/user`, `POST /api/logout`, `GET /api/livres`, `GET /api/livres/{id}` ;
  - réservé aux bibliothécaires (`EnsureBibliothecaire`) : `GET /api/lecteurs`, `GET /api/lecteurs/{id}`, `GET /api/emprunts`, `GET /api/emprunts/retards`, `POST /api/emprunts`, `POST /api/emprunts/{id}/retour` ;
  - authentifié : `GET /api/lecteurs/{id}/emprunts` (historique du lecteur, accès à son propre historique ou bibliothécaire).
- L'application Android ne déclare ni n'appelle aucune route inventée : `ApiService` reprend exactement les routes ci-dessus utilisées par les écrans.

## 2. Architecture après intégration

```
mobile/app/src/main/java/com/alikone/myapplication/
├── MainActivity.kt                      # crée/obtient AppContainer puis affiche LibraryApp(container)
├── AppContainer.kt                      # conteneur unique : session M1 + repositories M1 + adaptateur M5
├── data/
│   ├── local/SessionManager.kt          # M1 : source de vérité unique de la session (jeton, id, nom, e-mail, rôle)
│   ├── remote/                          # M1 : RetrofitClient, ApiService, Config (DONNEES_DE_TEST = false)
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
    ├── emprunts/                        # M4 : EmpruntsScreen, HistoriqueScreen, RetardsScreen, ViewModel
    ├── accueil/                         # M1 : AccueilScreen (conservé, hors navigation unifiée)
    ├── common/                          # M5 : UiState, StateViews, composants, formats
    ├── commun/                          # M1/M4 : UiState, Composants, Dates
    ├── navigation/
    │   ├── Routes.kt                    # objet Routes unique
    │   ├── AppNavigation.kt             # navigation unique LibraryApp + barre inférieure adaptée au rôle
    │   └── AppNavHost.kt                # simple alias de compatibilité vers LibraryApp
    └── theme/
```

- **Un seul conteneur** : `AppContainer.get(context)` (singleton) expose `session`, `auth`, `bibliotheque` et `repository` (adaptateur M5).
- **Une seule session** : `AppContainer.session` (`data.local.SessionManager` de M1) est la seule utilisée à l'exécution. L'ancien `data.SessionManager` M5 n'est plus branché dans `AppContainer` ni dans l'adaptateur.
- **Écrans M5 branchés sur M1** : les ViewModels M5 conservent leur contrat `LibraryRepository` ; `M1LibraryRepositoryAdapter` appelle `AuthRepository` et `BibliothequeRepository` de M1, convertit les modèles et les résultats, et ne parle jamais directement à Retrofit.
- **Navigation unique** : `LibraryApp(container)` dans `ui/navigation/AppNavigation.kt` ; un seul `object Routes` dans `Routes.kt`. Un seul `NavHost`.
- **Placeholders remplacés** : les routes M5 de l'ancien `AppNavHost` (`EcranAFaire`, `EcranTestConnexion`) ne sont plus utilisées par la navigation ; les vrais écrans M5 et M4 sont affichés.
- **Pas de navigation en double** : `AppNavHost()` ne crée pas de second `NavHost`, il appelle simplement `LibraryApp` avec le conteneur existant.

## 3. Inscription, session et rôles

- `POST /api/register` est appelé via `AuthRepository` de M1 avec `name`, `email`, `password`, `password_confirmation` et le rôle par défaut `lecteur` du modèle `RegisterRequest` M1.
- `M1LibraryRepositoryAdapter.register(...)` **ignore le paramètre `role`** : l'écran d'inscription ne propose plus de choix « Bibliothécaire » et affiche « Un compte créé depuis l'application est enregistré comme lecteur. ».
- Le backend `origin/main` (après fusion de `fix/role-inscription`) **force `role = 'lecteur'`** dans `AuthController::register` : le champ `role` n'est plus validé ni utilisé, même si un appel direct envoie `role=bibliothecaire`. Vérifié par `RegisterRoleTest` et par un appel réel `POST /api/register` avec `role=bibliothecaire` → utilisateur créé avec `role=lecteur`.
- `POST /api/login`, `GET /api/user`, `POST /api/logout` restent ceux de M1 ; `AuthRepository` enregistre le jeton Sanctum, l'identifiant, le nom, l'e-mail et le rôle dans `SessionManager` M1. La déconnexion ferme la session locale même en cas d'échec réseau.
- **Navigation adaptée au rôle** (`AppNavigation.kt`, `LibraryBottomBar`) : les onglets **Lecteurs**, **Emprunts**, **Historique** et **Retards** ne sont affichés que pour un utilisateur dont le rôle est `bibliothecaire`, car l'API réserve ces routes aux bibliothécaires. Un lecteur voit uniquement l'onglet **Catalogue** (les routes protégées restent de toute façon protégées côté serveur par `EnsureBibliothecaire`). Les écrans M4 ne sont pas modifiés.
- **Adaptations d'intégration mobile** :
  - `data/local/SessionManager.kt` (M1) conserve `utilisateurId` et `email`, nécessaires au profil `UserSession` M5 (`AppContainer.currentUser`).
  - `AuthRepository.enregistrer(...)` enregistre ces champs après login/register.
  - `AppContainer.currentUser` mappe `id = session.utilisateurId?.toLong()`, `email = session.email.orEmpty()`, `role = session.role.orEmpty().ifBlank { "lecteur" }`.
  - Dans `M1LibraryRepositoryAdapter`, les fonctions de mapping sont extraites en fonctions `internal` de premier niveau (`AuthData.toM5Payload()`, `Livre.toM5Livre()`, `Lecteur.toM5Lecteur()`) pour être testées unitairement.

## 4. Contrat API réel, raccordements et limites

### Authentification (M1, réelle)

| Requête | Corps | Réponse succès |
|---|---|---|
| `POST /api/register` | `name`, `email`, `password`, `password_confirmation` (`role` par défaut `lecteur` dans le modèle M1, ignoré côté serveur et à l'adaptateur) | 201 `data.user` (`role=lecteur` forcé), `data.token` |
| `POST /api/login` | `email`, `password` | 200 `data.user`, `data.token` ; 401 `message` |
| `GET /api/user` | en-tête Bearer | 200 `data` utilisateur |
| `POST /api/logout` | en-tête Bearer | 200 ; la session locale est fermée dans tous les cas |

### Livres et lecteurs (M3, API réelle disponible sur `origin/main`)

| Requête | Accès | Usage M5 et contrat réel |
|---|---|---|
| `GET /api/livres` | authentifié | catalogue complet ; réponse `{ success, message, data: [Livre] }`. La recherche M5 reste locale (titre/auteur, casse/accents ignorés). Le backend accepte aussi `?recherche=` (titre, ISBN, auteur) mais l'adaptateur appelle `livres()` sans filtre serveur. |
| `GET /api/livres/{id}` | authentifié | fiche détail d'un livre ; 404 « Livre introuvable. » si absent. |
| `GET /api/lecteurs` | bibliothécaire | liste des lecteurs ; 403 « Accès réservé aux bibliothécaires. » pour un lecteur. |
| `GET /api/lecteurs/{id}` | bibliothécaire | fiche d'un lecteur ; **raccordée dans cette finalisation** via `ApiService.lecteur(id)` → `BibliothequeRepository.lecteur(id)` → `M1LibraryRepositoryAdapter.getLecteur(id)` (auparavant l'adaptateur recherchait dans la liste). 404 « Lecteur introuvable. » si absent. |

Champs réellement renvoyés par les contrôleurs Laravel et exploitation mobile :

- `Livre` (liste et détail) : `id`, `titre`, `auteur` (chaîne `prenom nom` ou `null`), `isbn`, `annee_publication` (toujours `null` dans `LivreController::formater`), `nombre_exemplaires`, `exemplaires_disponibles`, `categorie` (`{ id, nom }` ou `null`).
  - Le modèle M1 `Livre` et l'adaptateur exploitent tous ces champs. `annee_publication` nul s'affiche « Non renseigné ».
  - Le backend ne fournit **ni `editeur`, ni `description`, ni `langue`** : ces champs restent `null` dans le modèle M5 et s'affichent « Non renseigné » / « Aucune description disponible pour ce livre. ». L'adaptateur ne les invente pas.
- `Lecteur` (liste et détail) : `id`, `nom`, `prenom` (`null`), `email`, `telephone` (`null`), `numero_carte`.
  - `numero_carte` est conservé par le modèle M1 (`@SerializedName("numero_carte")`) et affiché dans la liste (« Carte CARD-… ») et la fiche lecteur (section Inscription).
  - Le backend ne fournit **ni `adresse`, ni `date_inscription`, ni `statut`**, et renvoie `prenom`/`telephone` à `null` : ces champs restent « Non renseigné » et aucun badge de statut n'est affiché.
- Mappings par défaut ajoutés : `auteur` vide → `Auteur non renseigné` ; `categorie` absente ou vide → `Non classé` ; `nomComplet` vide → `Lecteur` ; rôle vide → `lecteur`.

### Emprunts (M4, API réelle disponible et activée)

- `Config.DONNEES_DE_TEST = false` (choix de l'intégration finale) : les écrans Emprunts, Historique et Retards appellent désormais la vraie API Laravel via `BibliothequeRepository`. `DonneesTest.kt` et le bandeau « Mode démonstration » restent dans le code mais ne sont plus affichés.
- Routes M4 utilisées par le backend : `GET /api/emprunts`, `GET /api/emprunts/retards`, `POST /api/emprunts`, `POST /api/emprunts/{id}/retour`, toutes réservées aux bibliothécaires. `GET /api/lecteurs/{id}/emprunts` existe côté backend mais n'est pas consommée par l'interface M4 actuelle.
- Contrat vérifié : chaque emprunt contient `id`, `livre` (même format que ci-dessus), `lecteur` (`id`, `nom`, `prenom`, `email`, `telephone`), `date_emprunt`, `date_retour_prevue`, `date_retour_effective`, `statut` (`en_cours`, `en_retard`, `rendu`), `en_retard`, `bibliothecaire_id`.
- Vérifié sur émulateur avec le backend réel en compte bibliothécaire : liste des 14 emprunts, historique filtrable, 4 retards ; création d'un nouvel emprunt (Algèbre linéaire appliquée / Nina Morel, retour prévu à 14 jours) puis retour du livre : les deux opérations ont réussi et la liste a été mise à jour.
- **Limite restante** : un lecteur ne voit pas d'historique personnel dans l'application. La route `GET /api/lecteurs/{id}/emprunts` autorise un lecteur à consulter son propre historique, mais elle suppose un enregistrement `lecteurs` dont l'e-mail correspond au compte `users` ; l'inscription mobile crée un compte `users` sans créer de ligne `lecteurs`. En outre l'écran M4 actuel ne cible que le bibliothécaire. Les onglets M4 sont donc masqués pour un lecteur ; ce point est à traiter avec M1/M4 si l'historique personnel doit être affiché côté lecteur.

### Configuration réseau et manifeste

- `compileSdk` 37, `targetSdk` 36, `minSdk` 24.
- Dépendances unifiées : Retrofit 3.0.0, converter-gson, OkHttp 4.12.0, Navigation Compose 2.9.8, Lifecycle Compose 2.11.1, material-icons-core, kotlinx-coroutines-test.
- Manifeste : permission `INTERNET` ; `usesCleartextTraffic` remplacé par `networkSecurityConfig` limité à `10.0.2.2`, `localhost` et `127.0.0.1`.
- `RetrofitClient.BASE_URL = "http://10.0.2.2:8000/api/"` : adresse de la machine hôte vue depuis l'émulateur Android. Un téléphone physique nécessiterait une autre adresse IP et une mise à jour de `network_security_config`.

## 5. Captures d'écran et provenance des données

Captures refaites le **02/01/2027** sur l'émulateur `Pixel_8_API_36` (Android 16 / API 36, 1080 × 2400), avec l'APK debug construit après les modifications finales (`app-debug.apk`) et le **backend Laravel réel** (PHP 8.2.12, Laravel 12.78.0, base SQLite temporaire migrée et seedée). Les 14 fichiers sont dans `mobile/docs/captures/`. **Aucune capture de cette série n'utilise de données simulées ou de serveur mock.**

| Fichier | Écran | Source des données affichées |
|---|---|---|
| `01_connexion.png` | Connexion | Interface réelle, aucun appel de données |
| `02_inscription.png` | Inscription (sans choix de rôle, mention « lecteur ») | Interface réelle, aucun appel de données |
| `03_inscription_validation.png` | Validation locale du formulaire d'inscription | Interface réelle, validation locale |
| `04_catalogue.png` | Catalogue (12 livres) | **API réelle** : `GET /api/livres` avec le compte bibliothécaire seedé `sophie.bernard@bibliotheque.fr` |
| `05_catalogue_recherche.png` | Recherche « dupont » (2 résultats) | **API réelle** ; filtrage local réel de l'application sur les livres chargés |
| `06_aucun_resultat.png` | Recherche « victor hugo » (aucun résultat) | **API réelle** ; filtrage local réel |
| `07_detail_livre.png` | Détail de « Algèbre linéaire appliquée » | **API réelle** : `GET /api/livres/5` ; les champs absents du backend sont affichés « Non renseigné » |
| `08_lecteurs.png` | Liste de 6 lecteurs | **API réelle** : `GET /api/lecteurs` (compte bibliothécaire) ; numéros de carte affichés |
| `09_fiche_lecteur.png` | Fiche d'Alice Benali | **API réelle** : `GET /api/lecteurs/1` ; carte `CARD-2026-001`, champs absents « Non renseigné » |
| `10_erreur_catalogue.png` | Erreur catalogue + « Réessayer » | **Backend Laravel réel arrêté** : actualisation du catalogue → « Impossible de joindre le serveur. Vérifiez que Laravel tourne (php artisan serve). » |
| `11_emprunts.png` | Emprunts en cours + barre 5 onglets | **API réelle** : `GET /api/emprunts` (compte bibliothécaire), sans bandeau de démonstration ; capture prise avant le test de création/retour |
| `12_historique.png` | Historique des emprunts (14 emprunts) | **API réelle** : `GET /api/emprunts`, filtres locaux de l'écran M4 |
| `13_retards.png` | Retards (4 livres en retard) | **API réelle** : `GET /api/emprunts`, calcul local du retard de l'écran M4 |
| `14_lecteur_catalogue.png` | Catalogue après inscription réelle d'un lecteur | **API réelle** : compte `test.final@example.com` créé depuis l'application, `role=lecteur` vérifié en base ; seul l'onglet Catalogue est affiché |

## 6. Vérifications réellement effectuées

- **Compilation Android** : `assembleDebug` réussie avec Gradle 9.8.0 en cache et JDK 21 (le wrapper Gradle 9.4.1 n'a pas pu être téléchargé dans cet environnement ; wrapper non modifié). Le dossier `mobile/app/build` hérité de l'ancien checkout a dû être nettoyé avant compilation (verrous de suppression Windows/OneDrive). APK debug généré dans `mobile/app/build/outputs/apk/debug/app-debug.apk`.
- **Tests unitaires Android** : `testDebugUnitTest` réussi — **31 tests, 0 échec** :
  - `ApiParserTest` : 8 tests (ancienne couche M5 conservée) ;
  - `M1LibraryRepositoryAdapterMappingTest` : 8 tests (dont conservation du `numero_carte` fourni par l'API) ;
  - `AuthValidationTest` : 6 tests ;
  - `AuthViewModelTest` : 4 tests ;
  - `CatalogueFiltersTest` : 4 tests ;
  - `ExampleUnitTest` : 1 test.
- **Tests backend Laravel** : `php artisan test` réussi — **26 tests passés, 126 assertions** (`CatalogueApiTest`, `EmpruntApiTest`, `RegisterRoleTest`, `ExampleTest`, `ExampleUnitTest`).
- **Backend réellement lancé localement** (PHP 8.2.12, Laravel 12.78.0, base SQLite temporaire `m5_final.sqlite` migrée et seedée, `.env` local ignoré par Git) :
  - `php artisan route:list --path=api` confirme les 14 routes listées au §1 ;
  - appels réels : login bibliothécaire, 12 livres, détail livre 1, 6 lecteurs, fiche lecteur 1 (`numero_carte=CARD-2026-001`), 14 emprunts, 4 retards ;
  - `POST /api/register` avec `role=bibliothecaire` → `role=lecteur` en réponse et en base ;
  - un lecteur obtient 403 sur `GET /api/lecteurs`, `GET /api/emprunts` et sur l'historique d'un autre lecteur.
- **Émulateur `Pixel_8_API_36`** : APK debug final installé après effacement des données de l'application ; parcours réalisés et captures ci-dessus :
  - connexion réelle avec le compte bibliothécaire seedé → catalogue réel (12 livres), 5 onglets visibles ;
  - recherche réelle « dupont » → 2 résultats, recherche « victor hugo » → aucun résultat ;
  - détail réel d'un livre, liste réelle des lecteurs avec numéro de carte, fiche réelle d'Alice Benali via `GET /api/lecteurs/1` ;
  - onglets M4 réels : Emprunts (14), Historique (14), Retards (4), sans bandeau de démonstration ;
  - création réelle d'un emprunt (Algèbre linéaire appliquée / Nina Morel) puis retour du livre → les deux appels réussissent et la liste se met à jour ;
  - arrêt du serveur Laravel puis actualisation du catalogue → état d'erreur réel et bouton « Réessayer » ;
  - inscription réelle depuis l'application (`Test Final`, `test.final@example.com`) → arrivée sur le catalogue réel, seul l'onglet Catalogue est affiché, rôle `lecteur` vérifié en base.
- **Non vérifié** :
  - téléphone physique (configuration cleartext limitée à l'hôte local de l'émulateur) ;
  - tests instrumentés Android (`androidTest`), seuls les tests unitaires JVM ont été exécutés ;
  - historique personnel d'un lecteur dans l'interface (limite décrite au §4).

## 7. Éléments à confirmer avec M1 / M3 / M4

1. **M3 / M1** : exposer les champs actuellement absents du contrat backend si l'application doit les afficher : `editeur`, `description`, `langue`, `annee_publication` pour `Livre` ; `prenom`, `telephone`, `adresse`, `date_inscription`, `statut` pour `Lecteur`.
2. **M4 / M1** : décider si un lecteur doit voir son historique personnel dans l'application ; cela nécessite de relier le compte `users` à un enregistrement `lecteurs` et d'ajouter un écran dédié consommant `GET /api/lecteurs/{id}/emprunts` (ou une route adaptée au compte connecté).
3. **M1 / M5** : décider du nettoyage des anciens fichiers réseau M5 (`data/ApiService.kt`, `ApiClient.kt`, `ApiConfig.kt`, `ApiParser.kt`, `NetworkLibraryRepository`, `data/SessionManager.kt`, `ui/auth/AuthViewModel.kt`, `EcranTestConnexion.kt`, `ui/accueil/AccueilScreen.kt`) devenus non branchés à l'exécution mais conservés pour certains tests ; ne pas les supprimer sans accord.
4. **Commun** : valider le passage éventuel de la recherche locale M5 à la recherche serveur (`GET /api/livres?recherche=`) et la pagination éventuelle du catalogue ; aujourd'hui le backend renvoie tous les livres et l'application filtre localement.
5. **Commun** : prévoir un test sur téléphone physique ou une configuration d'adresse IP dédiée si l'application doit être utilisée hors émulateur.
6. **Suivi Git** : la PR #5 étant déjà fusionnée dans `main`, ouvrir une nouvelle PR depuis `feature/ecrans-m5` si les commits de finalisation doivent être relus avant une nouvelle fusion ; ne pas pousser directement sur `main`.
