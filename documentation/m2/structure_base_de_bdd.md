# Structure de la base de données — GestionBibliothequeM2

Base MySQL (XAMPP / MariaDB 10.4) : `gestion_bibliotheque_m2`, charset `utf8mb4`, collation `utf8mb4_unicode_ci`.

## Ordre des migrations

Les fichiers sont dans `database/migrations/` et portent un numéro pour être exécutés dans le bon ordre (les tables parents avant les tables qui ont des clés étrangères) :

1. `2026_01_01_000001_create_categories_table.php` → `categories`
2. `2026_01_01_000002_create_auteurs_table.php` → `auteurs`
3. `2026_01_01_000003_create_lecteurs_table.php` → `lecteurs`
4. `2026_01_01_000004_create_bibliothecaires_table.php` → `bibliothecaires`
5. `2026_01_01_000005_create_livres_table.php` → `livres`
6. `2026_01_01_000006_create_emprunts_table.php` → `emprunts`

## Détail colonne par colonne

### `categories`
| Colonne | Type | Explication |
|---|---|---|
| `id` | bigint auto-incrémenté | Clé primaire, identifiant unique de la catégorie |
| `libelle` | varchar(100) | Nom court, ex. « Informatique » |
| `description` | varchar(255) | Petite explication de la catégorie |
| `created_at`, `updated_at` | timestamp | Gérés automatiquement par Laravel (`timestamps()`) |

### `auteurs`
| Colonne | Type | Explication |
|---|---|---|
| `id` | bigint | Clé primaire |
| `nom` | varchar(100) | Nom de l'auteur |
| `prenom` | varchar(100) | Prénom de l'auteur |
| `created_at`, `updated_at` | timestamp | Dates de création / modification |

### `lecteurs`
| Colonne | Type | Explication |
|---|---|---|
| `id` | bigint | Clé primaire |
| `nom` | varchar(100) | Attribut commun hérité de `Personne` |
| `email` | varchar(150), **UNIQUE** | Attribut commun hérité de `Personne` ; deux lecteurs ne peuvent pas avoir le même email |
| `numero_carte` | varchar(30), **UNIQUE** | Numéro de carte du lecteur, propre à cette classe |
| `created_at`, `updated_at` | timestamp | Dates Laravel |

### `bibliothecaires`
| Colonne | Type | Explication |
|---|---|---|
| `id` | bigint | Clé primaire |
| `nom` | varchar(100) | Attribut commun hérité de `Personne` |
| `email` | varchar(150), **UNIQUE** | Attribut commun hérité de `Personne` |
| `matricule` | varchar(30), **UNIQUE** | Identifiant professionnel du bibliothécaire |
| `created_at`, `updated_at` | timestamp | Dates Laravel |

### `livres`
| Colonne | Type | Explication |
|---|---|---|
| `id` | bigint | Clé primaire |
| `titre` | varchar(200) | Titre du livre |
| `nombre_exemplaires` | int non négatif (défaut 1) | Nombre d'exemplaires possédés par la bibliothèque |
| `isbn` | varchar(20), **UNIQUE** | Identifiant international du livre |
| `auteur_id` | bigint, **FK → `auteurs.id`** | Un seul auteur par livre |
| `categorie_id` | bigint, **FK → `categories.id`** | Une seule catégorie par livre |
| `created_at`, `updated_at` | timestamp | Dates Laravel |

### `emprunts`
| Colonne | Type | Explication |
|---|---|---|
| `id` | bigint | Clé primaire |
| `date_emprunt` | date | Date du prêt |
| `date_retour_prevue` | date | Date limite de retour |
| `date_retour` | date, **nullable** | Vide tant que le livre n'est pas rendu |
| `lecteur_id` | bigint, **FK → `lecteurs.id`** | Lecteur qui emprunte |
| `livre_id` | bigint, **FK → `livres.id`** | Livre emprunté |
| `bibliothecaire_id` | bigint, **FK → `bibliothecaires.id`** | Bibliothécaire qui enregistre l'emprunt |
| `created_at`, `updated_at` | timestamp | Dates Laravel |

## Index et règles de suppression

**Index utiles** :
- `UNIQUE` sur `lecteurs.email`, `lecteurs.numero_carte`, `bibliothecaires.email`, `bibliothecaires.matricule`, `livres.isbn` : évite les doublons ;
- un index automatique sur chaque clé étrangère : accélère les jointures ;
- `livres(auteur_id, categorie_id)` : recherche rapide par auteur et catégorie ;
- `emprunts(date_retour_prevue)` : recherche rapide des retards ;
- `emprunts(livre_id, date_emprunt)` : historique rapide d'un livre.

**Règles de suppression (`restrictOnDelete`)** : on interdit de supprimer un auteur, une catégorie, un lecteur, un livre ou un bibliothécaire tant qu'il est référencé par d'autres lignes. Cela protège l'historique des emprunts : on ne perd jamais la trace d'un prêt.

## Données de test (`database/seeders/`)

| Table | Quantité | Détail |
|---|---|---|
| `categories` | 5 | Informatique, Mathématiques, Littérature, Histoire, Sciences économiques |
| `auteurs` | 6 | Dupont, Martin, Bernard, Lefèvre, Moreau, Petit |
| `lecteurs` | 6 | Cartes `CARD-2026-001` à `CARD-2026-006` |
| `bibliothecaires` | 3 | Matricules `BIB-001` à `BIB-003` |
| `livres` | 12 | `nombre_exemplaires` entre 2 et 4, ISBN uniques |
| `emprunts` | 14 | 5 en cours, 4 en retard, 5 déjà retournés |

Les dates des emprunts sont calculées par rapport à la date du jour (`Carbon::today()`), donc les statuts « en cours » et « en retard » restent vrais à chaque réinstallation. Pour chaque livre, le nombre d'emprunts non retournés est toujours inférieur ou égal à `nombre_exemplaires`.
