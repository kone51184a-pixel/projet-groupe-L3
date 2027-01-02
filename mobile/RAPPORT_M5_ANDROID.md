# Section – Application Android (M5)

## 1. Présentation générale

L'application Android du projet **Gestion de bibliothèque** est développée en Kotlin avec Jetpack Compose et Material 3. Elle consomme l'API REST JSON Laravel via Retrofit et Gson. La partie M5 regroupe les écrans d'authentification, le catalogue avec recherche, le détail d'un livre, la liste et la fiche des lecteurs, ainsi que la gestion des états de chargement, d'erreur et de liste vide. Après mise à niveau sur `origin/main` (`52a8078`), ces écrans cohabitent avec la couche réseau M1, l'API réelle livres/lecteurs et les écrans d'emprunts M4 dans une seule application et une seule navigation.

L'architecture repose sur une séparation simple en couches, avec un socle commun :

- **Couche données M1** (`data/remote`, `data/model`, `data/repository`, `data/local`) : `RetrofitClient` (OkHttp + jeton Bearer et en-têtes JSON), `ApiService` (interface Retrofit commune), modèles `Auth`, `Bibliotheque`, `ApiResponse`, repositories `AuthRepository` et `BibliothequeRepository`, `SessionManager` (jeton Sanctum et profil dans `SharedPreferences`), `Config` (`DONNEES_DE_TEST = false`) et `DonneesTest` conservé comme repli.
- **Adaptateur M5** (`data/M1LibraryRepositoryAdapter.kt`) : les ViewModels M5 gardent leur contrat `LibraryRepository` (`login`, `register`, `logout`, `getLivres`, `getLivre`, `getLecteurs`, `getLecteur`) ; l'adaptateur appelle les repositories M1 et convertit les modèles M1 vers les modèles d'affichage M5. Les mappings par défaut évitent d'afficher des champs vides ou inventés.
- **Ancienne couche réseau M5** (`data/ApiService.kt`, `ApiClient.kt`, `ApiConfig.kt`, `ApiParser.kt`, `NetworkLibraryRepository`, `data/SessionManager.kt`) : conservée dans le dépôt mais **non branchée à l'exécution** ; seuls `ApiParser` et les modèles M5 servent encore aux tests existants.
- **ViewModels** (`ui/auth`, `ui/catalogue`, `ui/lecteurs`) : exposent un état immuable via `StateFlow` et exécutent les appels réseau dans `viewModelScope`.
- **Interface** : écrans Compose organisés par fonctionnalité, composants communs d'état (`LoadingState`, `ErrorState`, `EmptyState`, `ErrorBanner`, `InfoRow`, `Pill`, `InitialsAvatar`), navigation par un `NavHost` unique et barre inférieure adaptée au rôle (Catalogue seul pour un lecteur ; Catalogue, Lecteurs, Emprunts, Historique et Retards pour un bibliothécaire).
- **Injection légère** : `AppContainer` est un singleton qui construit manuellement le `SessionManager` M1, les repositories M1 et l'adaptateur M5, sans bibliothèque d'injection supplémentaire. Le détail complet de l'intégration et des contrats est dans `M5_INTEGRATION.md`.

## 2. Écrans réalisés

### 2.1 Connexion et inscription

L'écran de connexion utilise l'API réelle de M1 (`POST /api/login`) : adresse e-mail et mot de passe, bouton de visibilité du mot de passe, validation locale (champ obligatoire, format d'e-mail) et messages d'erreur explicites (identifiants incorrects, serveur injoignable, erreur de validation renvoyée par Laravel).

L'écran d'inscription envoie `name`, `email`, `password` et `password_confirmation` à `POST /api/register` via `AuthRepository` M1, avec validation locale du nom, de l'e-mail, du mot de passe (8 caractères minimum) et de la confirmation. **Aucun choix de rôle n'est proposé** : un texte indique « Un compte créé depuis l'application est enregistré comme lecteur. » et l'adaptateur ignore le paramètre `role`. Le backend fusionné dans `main` force désormais `role = 'lecteur'` dans `AuthController::register`, y compris si un appel direct envoie `role=bibliothecaire`. L'inscription réelle depuis l'application (`test.final@example.com`) a été vérifiée : rôle `lecteur` en base, arrivée sur le catalogue. Le jeton Sanctum, l'identifiant, le nom, l'e-mail et le rôle sont conservés dans le `SessionManager` M1 ; la session est restaurée au redémarrage de l'application (écran de départ Catalogue si un jeton est présent).

Les captures ci-dessous montrent l'interface réelle de l'application (aucun appel de données pour ces trois écrans) :

![Écran de connexion](docs/captures/01_connexion.png)

![Écran d'inscription](docs/captures/02_inscription.png)

![Validation du formulaire d'inscription](docs/captures/03_inscription_validation.png)

### 2.2 Catalogue et recherche

Le catalogue charge les livres via `GET /api/livres` (adaptateur → `BibliothequeRepository` M1) et les présente sous forme de cartes : couverture avec initiales, titre, auteur, pastille de catégorie, année de publication et badge de disponibilité (`Disponible (n)` ou `Indisponible`). La barre de recherche filtre en temps réel et localement la liste chargée par **titre ou auteur**, sans tenir compte de la casse ni des accents, avec un compteur de résultats et un bouton d'effacement. L'écran gère le chargement, l'erreur avec bouton « Réessayer », le catalogue vide (« Aucun livre »), l'absence de résultat (« Aucun résultat » avec « Effacer la recherche »), l'actualisation et la déconnexion. Le backend accepte aussi un paramètre `recherche`, mais l'application conserve son filtrage local (aucune pagination côté API).

Les captures `04`–`06` sont prises avec le **vrai backend Laravel** (12 livres seedés) et le compte bibliothécaire `sophie.bernard@bibliotheque.fr` :

![Catalogue des livres – API réelle](docs/captures/04_catalogue.png)

![Recherche par auteur – API réelle](docs/captures/05_catalogue_recherche.png)

![Recherche sans résultat – API réelle](docs/captures/06_aucun_resultat.png)

### 2.3 Détail d'un livre

La fiche d'un livre est chargée via `GET /api/livres/{id}`. Elle affiche le titre, l'auteur, la catégorie, la disponibilité, puis l'ISBN, l'éditeur, l'année de publication, la catégorie, la langue, le nombre d'exemplaires disponibles et la description. Les champs absents sont affichés comme « Non renseigné » (ou « Aucune description disponible pour ce livre. »). Le contrat réel du backend renvoie `id`, `titre`, `auteur`, `isbn`, `annee_publication` (`null`), `nombre_exemplaires`, `exemplaires_disponibles` et `categorie` ; il ne fournit pas `editeur`, `description` ni `langue` : ces informations restent donc « Non renseigné », sans valeur inventée.

Capture prise avec le **vrai backend Laravel** (`GET /api/livres/5`) :

![Détail d'un livre – API réelle](docs/captures/07_detail_livre.png)

### 2.4 Liste et fiche des lecteurs

L'onglet **Lecteurs** charge `GET /api/lecteurs` et affiche chaque lecteur avec ses initiales, son nom complet, son e-mail et son numéro de carte (`Carte CARD-2026-001`). Le backend réserve cette route aux bibliothécaires : un lecteur ne voit pas cet onglet dans la barre inférieure. L'écran gère le chargement, l'erreur avec « Réessayer », la liste vide (« Aucun lecteur ») et l'actualisation.

La fiche détaillée appelle désormais directement `GET /api/lecteurs/{id}` (route publiée par le backend et raccordée dans `ApiService` → `BibliothequeRepository` → `M1LibraryRepositoryAdapter`). Elle regroupe les coordonnées (e-mail, téléphone, adresse) et les informations d'inscription (numéro de carte, date d'inscription formatée, statut). Le backend fournissant `id`, `nom`, `prenom` (`null`), `email`, `telephone` (`null`) et `numero_carte`, les champs absents (`adresse`, `date_inscription`, `statut`, `telephone`) s'affichent « Non renseigné » et le badge de statut n'apparaît pas.

Captures prises avec le **vrai backend Laravel** (compte bibliothécaire, `GET /api/lecteurs` puis `GET /api/lecteurs/1`) :

![Liste des lecteurs – API réelle](docs/captures/08_lecteurs.png)

![Fiche d'un lecteur – API réelle](docs/captures/09_fiche_lecteur.png)

### 2.5 Gestion des états

Chaque écran de données s'appuie sur un état scellé `UiState` (`Chargement`, `Succes`, `Erreur`) complété par des états vides :

- **Chargement** : indicateur circulaire et message contextuel (« Chargement du catalogue... », « Chargement du livre... », « Chargement des lecteurs... », « Chargement de la fiche... ») ;
- **Erreur** : titre contextuel (« Catalogue indisponible », « Livre indisponible », « Lecteurs indisponibles », « Lecteur indisponible »), message lisible (serveur injoignable, ressource introuvable, erreur de validation ou serveur) et bouton « Réessayer » ;
- **Liste vide** : message dédié (catalogue vide, aucun résultat de recherche, aucun lecteur) avec action adaptée (Actualiser ou Effacer la recherche) ;
- **Contenu chargé** : liste ou fiche complète.

La capture suivante est prise avec le **vrai backend Laravel arrêté** : après actualisation du catalogue, l'application affiche l'état d'erreur réseau réel et son bouton « Réessayer ».

![État d'erreur avec réessai – vrai backend Laravel](docs/captures/10_erreur_catalogue.png)

### 2.6 Écrans M4 raccordés sur l'API réelle

La navigation unifiée donne accès aux écrans M4 **Emprunts**, **Historique** et **Retards** via la barre inférieure à cinq onglets pour un compte bibliothécaire. `Config.DONNEES_DE_TEST = false` (intégration finale) : ces écrans appellent désormais les routes réelles `GET /api/emprunts`, `POST /api/emprunts` et `POST /api/emprunts/{id}/retour`. Le bandeau de démonstration et `DonneesTest.kt` ne sont plus affichés à l'exécution. Les captures `11`–`13` sont prises avec le **vrai backend Laravel** (14 emprunts seedés, dont 4 en retard), avant le test de création/retour.

![Emprunts en cours – API réelle](docs/captures/11_emprunts.png)

![Historique des emprunts – API réelle](docs/captures/12_historique.png)

![Retards – API réelle](docs/captures/13_retards.png)

La capture suivante montre le catalogue après une **inscription réelle** depuis l'application (`Test Final`, `test.final@example.com`, rôle `lecteur` en base). La barre inférieure n'affiche que l'onglet **Catalogue**, les onglets Lecteurs/Emprunts/Historique/Retards étant réservés aux bibliothécaires par l'API.

![Catalogue d'un lecteur après inscription réelle](docs/captures/14_lecteur_catalogue.png)

## 3. Navigation

La navigation repose sur un `NavHost` unique dans `LibraryApp` (`ui/navigation/AppNavigation.kt`) et un seul `object Routes` (`ui/navigation/Routes.kt`) :

- `login` → `register` (retour possible) ;
- après connexion ou inscription → `catalogue` (racine de l'application connectée), avec écran de départ `catalogue` si une session est déjà restaurée, sinon `login` ;
- barre inférieure : **Catalogue** pour tous ; **Lecteurs**, **Emprunts**, **Historique** et **Retards** uniquement si le rôle de la session est `bibliothecaire`, avec sauvegarde/restauration de l'état des onglets ;
- `catalogue` → `livre/{livreId}` et `lecteurs` → `lecteur/{lecteurId}` (retour par la flèche ou le bouton système) ;
- déconnexion → retour à `login` après fermeture de la session M1 et appel best-effort de `POST /api/logout` (la session locale est fermée même si l'appel échoue) ;
- `AppNavHost.kt` n'est qu'un alias de compatibilité qui appelle `LibraryApp` avec `AppContainer.get(...)` ; il ne crée pas de seconde navigation. Les anciens placeholders (`EcranAFaire`, `EcranTestConnexion`) ne sont plus affichés.

## 4. Vérifications, provenance des captures et limites

### 4.1 Compilation et tests

- Compilation Android réussie (`assembleDebug`) avec Gradle 9.8.0 en cache et JDK 21 (le wrapper Gradle 9.4.1 n'a pas pu être téléchargé dans cet environnement ; wrapper non modifié). Le dossier `mobile/app/build` hérité de l'ancien checkout a été nettoyé avant compilation (verrous de suppression Windows/OneDrive). APK debug : `mobile/app/build/outputs/apk/debug/app-debug.apk`.
- **31 tests unitaires JVM réussis, 0 échec** (`testDebugUnitTest`) :

| Suite | Tests |
|---|---|
| `ApiParserTest` (ancienne couche M5 conservée) | 8 |
| `M1LibraryRepositoryAdapterMappingTest` (mapping M1 → M5, dont `numero_carte`) | 8 |
| `AuthValidationTest` | 6 |
| `AuthViewModelTest` | 4 |
| `CatalogueFiltersTest` | 4 |
| `ExampleUnitTest` | 1 |
| **Total** | **31** |

- **Backend Laravel** : `php artisan test` réussi — **26 tests passés, 126 assertions** (catalogue, emprunts, rôle d'inscription, exemples).

### 4.2 Parcours vérifiés sur émulateur et backend réel

- Émulateur `Pixel_8_API_36` (Android 16 / API 36, 1080 × 2400), APK debug final installé après effacement des données de l'application.
- Backend Laravel lancé localement (PHP 8.2.12, Laravel 12.78.0, base SQLite temporaire `m5_final.sqlite` migrée et seedée) :
  - connexion réelle avec le compte bibliothécaire seedé `sophie.bernard@bibliotheque.fr` → catalogue réel (12 livres), 5 onglets visibles ;
  - recherche réelle « dupont » → 2 résultats ; recherche « victor hugo » → aucun résultat ;
  - détail réel d'un livre (`GET /api/livres/5`), liste réelle des 6 lecteurs avec numéro de carte, fiche réelle d'Alice Benali (`GET /api/lecteurs/1`) ;
  - emprunts réels : 14 emprunts en cours/historique, 4 retards ; création réelle d'un emprunt (Algèbre linéaire appliquée / Nina Morel, retour prévu à 14 jours) puis retour du livre → succès et mise à jour de la liste ;
  - arrêt du backend puis actualisation du catalogue → état d'erreur réel « Impossible de joindre le serveur… » avec « Réessayer » ;
  - inscription réelle depuis l'application (`Test Final`, `test.final@example.com`) → rôle `lecteur` en base, catalogue réel affiché, seul l'onglet Catalogue présent ;
  - contrôle API direct : `POST /api/register` avec `role=bibliothecaire` crée bien un `lecteur` ; un lecteur reçoit 403 sur `GET /api/lecteurs`, `GET /api/emprunts` et l'historique d'un autre lecteur.

### 4.3 Provenance des captures (prises le 02/01/2027)

| Captures | Source des données |
|---|---|
| `01`–`03` | Interface réelle ; écrans d'authentification et validation locale (aucun appel de données) |
| `04`–`09` | **API Laravel réelle** sur émulateur : catalogue, recherche locale, détail livre, lecteurs, fiche lecteur |
| `10` | **Backend Laravel réel arrêté** : erreur réseau affichée après actualisation du catalogue |
| `11`–`13` | **API Laravel réelle** : emprunts, historique et retards en compte bibliothécaire, sans bandeau de démonstration |
| `14` | **API Laravel réelle** après inscription réelle d'un lecteur : onglets réservés masqués |

Aucune capture de cette série n'utilise de données simulées ou de serveur mock. Les anciennes captures de démonstration M4 (`*_demo.png`) ont été supprimées du dépôt.

### 4.4 Limites actuelles et points à confirmer

- **Champs absents du backend** : `Livre` sans `editeur`, `description`, `langue` et avec `annee_publication` toujours `null` ; `Lecteur` avec `prenom` et `telephone` à `null` et sans `adresse`, `date_inscription`, `statut`. Ces champs restent « Non renseigné » ou absents ; `numero_carte` est lui bien fourni et affiché.
- **Rôle et navigation** : l'inscription crée toujours un lecteur (forcé côté serveur). Les écrans Lecteurs et M4 sont réservés aux bibliothécaires et masqués pour un lecteur ; les routes restent protégées côté API.
- **Historique personnel du lecteur** : non affiché dans l'application. La route `GET /api/lecteurs/{id}/emprunts` existe, mais un compte `users` créé depuis l'application n'est pas relié à un enregistrement `lecteurs` et aucun écran M4 ne cible le lecteur.
- **M4** : les écrans sont désormais branchés sur l'API réelle (`DONNEES_DE_TEST = false`) et ont été vérifiés pour la liste, la création d'emprunt et le retour ; les règles métier détaillées restent couvertes par les tests backend.
- **Réseau** : `10.0.2.2` n'est valable que depuis l'émulateur ; un téléphone physique nécessiterait une adresse IP et la configuration cleartext correspondante. Aucun test sur appareil physique n'a été fait.
- **Tests** : seuls les tests unitaires JVM ont été exécutés ; pas de tests instrumentés Android. La couche réseau M5 historique reste compilée mais n'est plus utilisée à l'exécution ; son nettoyage est à décider avec M1.
- **Recherche** : filtrage local du catalogue chargé, sans pagination ; le paramètre `recherche` du backend n'est pas utilisé.
- **Suivi Git** : la PR #5 a été fusionnée dans `main` le 31/12/2026 (`0117010`). Les commits de finalisation sont poussés sur `feature/ecrans-m5` ; une nouvelle PR est nécessaire si M1 doit les relire avant fusion.

Le détail des adaptations d'intégration, des contrats et des points à confirmer avec M1/M3/M4 figure dans `M5_INTEGRATION.md`.
