# Section – Application Android (M5)

## 1. Présentation générale

L'application Android du projet **Gestion de bibliothèque** est développée en Kotlin avec Jetpack Compose et Material 3. Elle consomme l'API REST JSON Laravel via Retrofit et Gson. La partie M5 regroupe les écrans d'authentification, le catalogue avec recherche, le détail d'un livre, la liste et la fiche des lecteurs, ainsi que la gestion des états de chargement, d'erreur et de liste vide. Après fusion avec `origin/main`, ces écrans cohabitent avec la couche réseau M1 et les écrans d'emprunts M4 dans une seule application et une seule navigation.

L'architecture repose sur une séparation simple en couches, avec un socle commun :

- **Couche données M1** (`data/remote`, `data/model`, `data/repository`, `data/local`) : `RetrofitClient` (OkHttp + jeton Bearer et en-têtes JSON), `ApiService` (interface Retrofit commune), modèles `Auth`, `Bibliotheque`, `ApiResponse`, repositories `AuthRepository` et `BibliothequeRepository`, `SessionManager` (jeton Sanctum et profil dans `SharedPreferences`), `Config` (`DONNEES_DE_TEST`) et `DonneesTest` pour les écrans M4.
- **Adaptateur M5** (`data/M1LibraryRepositoryAdapter.kt`) : les ViewModels M5 gardent leur contrat `LibraryRepository` (`login`, `register`, `logout`, `getLivres`, `getLivre`, `getLecteurs`, `getLecteur`) ; l'adaptateur appelle les repositories M1 et convertit les modèles M1 vers les modèles d'affichage M5. Les mappings par défaut évitent d'afficher des champs vides ou inventés.
- **Ancienne couche réseau M5** (`data/ApiService.kt`, `ApiClient.kt`, `ApiConfig.kt`, `ApiParser.kt`, `NetworkLibraryRepository`, `data/SessionManager.kt`) : conservée dans le dépôt mais **non branchée à l'exécution** ; seuls `ApiParser` et les modèles M5 servent encore aux tests existants.
- **ViewModels** (`ui/auth`, `ui/catalogue`, `ui/lecteurs`) : exposent un état immuable via `StateFlow` et exécutent les appels réseau dans `viewModelScope`.
- **Interface** : écrans Compose organisés par fonctionnalité, composants communs d'état (`LoadingState`, `ErrorState`, `EmptyState`, `ErrorBanner`, `InfoRow`, `Pill`, `InitialsAvatar`), navigation par un `NavHost` unique et barre inférieure à cinq onglets (Catalogue, Lecteurs, Emprunts, Historique, Retards).
- **Injection légère** : `AppContainer` est un singleton qui construit manuellement le `SessionManager` M1, les repositories M1 et l'adaptateur M5, sans bibliothèque d'injection supplémentaire. Le détail complet de l'intégration et des contrats est dans `M5_INTEGRATION.md`.

## 2. Écrans réalisés

### 2.1 Connexion et inscription

L'écran de connexion utilise l'API réelle de M1 (`POST /api/login`) : adresse e-mail et mot de passe, bouton de visibilité du mot de passe, validation locale (champ obligatoire, format d'e-mail) et messages d'erreur explicites (identifiants incorrects, serveur injoignable, erreur de validation renvoyée par Laravel).

L'écran d'inscription envoie `name`, `email`, `password` et `password_confirmation` à `POST /api/register` via `AuthRepository` M1, avec validation locale du nom, de l'e-mail, du mot de passe (8 caractères minimum) et de la confirmation. **Aucun choix de rôle n'est proposé** : un texte indique « Un compte créé depuis l'application est enregistré comme lecteur. » et l'adaptateur ignore le paramètre `role` ; le modèle M1 `RegisterRequest` envoie le rôle par défaut `lecteur`. Après succès, le jeton Sanctum, l'identifiant, le nom, l'e-mail et le rôle sont conservés dans le `SessionManager` M1 ; la session est restaurée au redémarrage de l'application (écran de départ Catalogue si un jeton est présent).

> Point à confirmer avec M1 : sur `origin/main`, le backend accepte encore un champ `role` optionnel et un appel direct avec `role=bibliothecaire` est accepté. La branche distante `origin/fix/role-inscription` force `role=lecteur` côté serveur mais n'est pas encore fusionnée dans `main`. L'inscription réelle depuis l'application crée bien un lecteur (vérifié en base).

Les captures ci-dessous montrent l'interface réelle de l'application (aucune donnée simulée affichée) :

![Écran de connexion](docs/captures/01_connexion.png)

![Écran d'inscription](docs/captures/02_inscription.png)

![Validation du formulaire d'inscription](docs/captures/03_inscription_validation.png)

### 2.2 Catalogue et recherche

Le catalogue charge les livres via `GET /api/livres` (adaptateur → `BibliothequeRepository` M1) et les présente sous forme de cartes : couverture avec initiales, titre, auteur, pastille de catégorie, année de publication et badge de disponibilité (`Disponible (n)` ou `Indisponible`). La barre de recherche filtre en temps réel et localement la liste chargée par **titre ou auteur**, sans tenir compte de la casse ni des accents, avec un compteur de résultats et un bouton d'effacement. L'écran gère le chargement, l'erreur avec bouton « Réessayer », le catalogue vide (« Aucun livre »), l'absence de résultat (« Aucun résultat » avec « Effacer la recherche »), l'actualisation et la déconnexion. La recherche reste locale tant que le contrat serveur n'est pas confirmé : aucun paramètre de recherche serveur n'est inventé.

Les routes livres n'étant pas encore publiées par M3, les captures `04`–`06` ont été prises avec **des données simulées** fournies par un serveur mock local temporaire (hors dépôt), conforme au format JSON attendu par `ApiService` M1 :

![Catalogue des livres – données simulées](docs/captures/04_catalogue.png)

![Recherche par auteur – données simulées](docs/captures/05_catalogue_recherche.png)

![Recherche sans résultat – données simulées](docs/captures/06_aucun_resultat.png)

### 2.3 Détail d'un livre

La fiche d'un livre est chargée via `GET /api/livres/{id}`. Elle affiche le titre, l'auteur, la catégorie, la disponibilité, puis l'ISBN, l'éditeur, l'année de publication, la catégorie, la langue, le nombre d'exemplaires disponibles et la description. Les champs absents sont affichés comme « Non renseigné » (ou « Aucune description disponible pour ce livre. »). Le modèle M1 `Livre` ne contient pas encore `editeur`, `description` ni `langue` : ces informations restent donc « Non renseigné » tant que M1/M3 ne les expose pas, sans valeur inventée.

Capture prise avec **des données simulées** (même serveur mock local) ; le mapping des champs absents est celui de l'adaptateur réel :

![Détail d'un livre – données simulées](docs/captures/07_detail_livre.png)

### 2.4 Liste et fiche des lecteurs

L'onglet **Lecteurs** charge `GET /api/lecteurs` et affiche chaque lecteur avec ses initiales, son nom complet, son e-mail et son téléphone. Le modèle M1 `Lecteur` ne contient ni numéro de carte ni statut : ces informations ne sont pas affichées dans la liste. L'écran gère le chargement, l'erreur avec « Réessayer », la liste vide (« Aucun lecteur ») et l'actualisation.

La fiche détaillée est obtenue via l'adaptateur `getLecteur(id)` : comme `GET /api/lecteurs/{id}` n'est pas déclarée dans `ApiService` M1, l'adaptateur recharge `GET /api/lecteurs` et recherche l'identifiant dans la liste. La fiche regroupe les coordonnées (e-mail, téléphone, adresse) et les informations d'inscription (numéro de carte, date d'inscription formatée, statut). Les champs absents s'affichent « Non renseigné » et le badge de statut n'apparaît pas si le statut est nul.

Captures prises avec **des données simulées** (même serveur mock local) :

![Liste des lecteurs – données simulées](docs/captures/08_lecteurs.png)

![Fiche d'un lecteur – données simulées](docs/captures/09_fiche_lecteur.png)

### 2.5 Gestion des états

Chaque écran de données s'appuie sur un état scellé `UiState` (`Chargement`, `Succes`, `Erreur`) complété par des états vides :

- **Chargement** : indicateur circulaire et message contextuel (« Chargement du catalogue... », « Chargement du livre... », « Chargement des lecteurs... », « Chargement de la fiche... ») ;
- **Erreur** : titre contextuel (« Catalogue indisponible », « Livre indisponible », « Lecteurs indisponibles », « Lecteur indisponible »), message lisible (serveur injoignable, ressource introuvable, erreur de validation ou serveur) et bouton « Réessayer » ;
- **Liste vide** : message dédié (catalogue vide, aucun résultat de recherche, aucun lecteur) avec action adaptée (Actualiser ou Effacer la recherche) ;
- **Contenu chargé** : liste ou fiche complète.

La capture suivante est prise avec le **vrai backend Laravel** : après une inscription réelle depuis l'application, `GET /api/livres` renvoie 404 car la route M3 n'existe pas encore ; l'état d'erreur réel et son bouton « Réessayer » sont donc affichés.

![État d'erreur avec réessai – vrai backend Laravel](docs/captures/10_erreur_catalogue.png)

### 2.6 Écrans M4 raccordés (mode démonstration)

La navigation unifiée donne accès aux écrans M4 **Emprunts**, **Historique** et **Retards** via la barre inférieure à cinq onglets. Les routes API emprunts n'étant pas publiées, `Config.DONNEES_DE_TEST = true` est conservé : ces écrans utilisent les données fictives de `DonneesTest.kt` et affichent le bandeau « Mode démonstration : emprunts fictifs (API M4 non branchée). » Il ne s'agit pas de données Laravel.

![Emprunts en cours – mode démonstration M4](docs/captures/11_emprunts_demo.png)

![Historique des emprunts – mode démonstration M4](docs/captures/12_historique_demo.png)

![Retards – mode démonstration M4](docs/captures/13_retards_demo.png)

## 3. Navigation

La navigation repose sur un `NavHost` unique dans `LibraryApp` (`ui/navigation/AppNavigation.kt`) et un seul `object Routes` (`ui/navigation/Routes.kt`) :

- `login` → `register` (retour possible) ;
- après connexion ou inscription → `catalogue` (racine de l'application connectée), avec écran de départ `catalogue` si une session est déjà restaurée, sinon `login` ;
- onglets `catalogue`, `lecteurs`, `emprunts`, `historique` et `retards` via la barre inférieure, avec sauvegarde/restauration de l'état des onglets ;
- `catalogue` → `livre/{livreId}` et `lecteurs` → `lecteur/{lecteurId}` (retour par la flèche ou le bouton système) ;
- déconnexion → retour à `login` après fermeture de la session M1 et appel best-effort de `POST /api/logout` (la session locale est fermée même si l'appel échoue) ;
- `AppNavHost.kt` n'est qu'un alias de compatibilité qui appelle `LibraryApp` avec `AppContainer.get(...)` ; il ne crée pas de seconde navigation. Les anciens placeholders (`EcranAFaire`, `EcranTestConnexion`) ne sont plus affichés.

## 4. Vérifications, provenance des captures et limites

### 4.1 Compilation et tests

- Compilation Android réussie (`assembleDebug`) avec Gradle 9.8.0 en cache et JDK 21 (le wrapper Gradle 9.4.1 n'a pas pu être téléchargé dans cet environnement ; wrapper non modifié). APK debug : `mobile/app/build/outputs/apk/debug/app-debug.apk`.
- **30 tests unitaires JVM réussis, 0 échec** (`testDebugUnitTest`) :

| Suite | Tests |
|---|---|
| `ApiParserTest` (ancienne couche M5 conservée) | 8 |
| `M1LibraryRepositoryAdapterMappingTest` (mapping M1 → M5) | 7 |
| `AuthValidationTest` | 6 |
| `AuthViewModelTest` | 4 |
| `CatalogueFiltersTest` | 4 |
| `ExampleUnitTest` | 1 |
| **Total** | **30** |

### 4.2 Parcours vérifiés sur émulateur et backend réel

- Émulateur `Pixel_8_API_36` (Android 16 / API 36, 1080 × 2400), APK debug installé.
- Backend Laravel lancé localement (PHP 8.2.12, base SQLite temporaire migrée) :
  - inscription réelle depuis l'application → utilisateur créé avec `role = lecteur`, arrivée sur le catalogue ;
  - catalogue sur vrai backend → « Ressource introuvable. » (route `GET /api/livres` absente), état d'erreur et « Réessayer » ;
  - déconnexion → `POST /api/logout` réussi, jeton supprimé en base, retour à la connexion ;
  - connexion réelle avec le compte créé → `POST /api/login` réussi, nouveau jeton, arrivée sur le catalogue ;
  - fermeture forcée puis relance → session restaurée (« Moussa Diarra · Lecteur », écran Catalogue) ;
  - nouvelle déconnexion → session et jeton supprimés.
- Écrans M5 catalogue / recherche / détail livre / lecteurs / fiche lecteur : vérifiés sur l'émulateur avec le serveur mock local temporaire (hors dépôt) conforme au contrat `ApiService` M1.
- Écrans M4 : vérifiés en mode démonstration avec le bandeau et la barre à cinq onglets.

### 4.3 Provenance des captures (prises le 27/12/2026)

| Captures | Source des données |
|---|---|
| `01`–`03` | Interface réelle ; aucun appel de données (écrans d'authentification et validation locale) |
| `04`–`09` | **Données simulées** par un serveur mock local temporaire hors dépôt ; M3 n'a pas publié les routes livres / lecteurs |
| `10` | **Backend Laravel réel** : erreur 404 sur `GET /api/livres` après inscription réelle |
| `11`–`13` | **Mode démonstration M4** : `DonneesTest.kt`, bandeau affiché ; pas de données Laravel |

Les anciennes captures du 24/12/2026 ont été remplacées par ce nouveau jeu. Les captures `04`–`09` ne doivent pas être présentées comme issues du backend Laravel.

### 4.4 Limites actuelles et points à confirmer

- **M3** : les routes `GET /api/livres`, `GET /api/livres/{id}` et `GET /api/lecteurs` ne sont pas publiées dans le backend ; leur contrat exact reste à confirmer. `GET /api/lecteurs/{id}` n'existe pas dans `ApiService` M1 : la fiche lecteur cherche dans la liste.
- **Champs manquants M1** : `Livre` sans `editeur`, `description`, `langue` ; `Lecteur` sans `adresse`, `numero_carte`, `date_inscription`, `statut`. Ces champs restent « Non renseigné » ou absents.
- **Rôle à l'inscription** : l'application impose `lecteur` et le test réel le confirme ; le backend de `main` accepte encore `role=bibliothecaire` sur un appel direct. Fusionner `origin/fix/role-inscription` côté M1.
- **M4** : routes emprunts absentes ; `DONNEES_DE_TEST = false` non testé et les captures M4 restent en mode démonstration.
- **Réseau** : `10.0.2.2` n'est valable que depuis l'émulateur ; un téléphone physique nécessiterait une adresse IP et la configuration cleartext correspondante. Aucun test sur appareil physique n'a été fait.
- **Tests** : seuls les tests unitaires JVM ont été exécutés ; pas de tests instrumentés Android. La couche réseau M5 historique reste compilée mais n'est plus utilisée à l'exécution ; son nettoyage est à décider avec M1.
- **Recherche** : filtrage local du catalogue chargé, sans pagination ; le paramètre `recherche` de `ApiService` n'est pas utilisé tant que le contrat M3 n'est pas confirmé.

Le détail des adaptations d'intégration, des contrats et des points à confirmer avec M1/M3/M4 figure dans `M5_INTEGRATION.md`.
