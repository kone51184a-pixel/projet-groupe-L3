# Relations Eloquent — GestionBibliothequeM2

Tous les modèles sont dans `app/Models/`. Les noms des méthodes de relation sont en français.

**Règle pour comprendre `hasMany` et `belongsTo`** :
- `hasMany` = « possède plusieurs » : on part du côté **1** de la relation 1-N ;
- `belongsTo` = « appartient à » : on part du côté **N** (la table qui porte la clé étrangère).

## Toutes les relations

### `Categorie` (`app/Models/Categorie.php`)
| Méthode | Relation | Explication simple |
|---|---|---|
| `livres()` | `hasMany(Livre::class, 'categorie_id')` | Une catégorie contient plusieurs livres. |

### `Auteur` (`app/Models/Auteur.php`)
| Méthode | Relation | Explication simple |
|---|---|---|
| `livres()` | `hasMany(Livre::class, 'auteur_id')` | Un auteur écrit plusieurs livres. |

### `Livre` (`app/Models/Livre.php`)
| Méthode | Relation | Explication simple |
|---|---|---|
| `auteur()` | `belongsTo(Auteur::class, 'auteur_id')` | Un livre possède exactement un auteur. |
| `categorie()` | `belongsTo(Categorie::class, 'categorie_id')` | Un livre appartient à une seule catégorie. |
| `emprunts()` | `hasMany(Emprunt::class, 'livre_id')` | Un livre apparaît dans plusieurs emprunts au fil du temps. |

### `Lecteur` (`app/Models/Lecteur.php`)
| Méthode | Relation | Explication simple |
|---|---|---|
| `emprunts()` | `hasMany(Emprunt::class, 'lecteur_id')` | Un lecteur effectue plusieurs emprunts. |

### `Bibliothecaire` (`app/Models/Bibliothecaire.php`)
| Méthode | Relation | Explication simple |
|---|---|---|
| `emprunts()` | `hasMany(Emprunt::class, 'bibliothecaire_id')` | Un bibliothécaire enregistre plusieurs emprunts. |

### `Emprunt` (`app/Models/Emprunt.php`)
| Méthode | Relation | Explication simple |
|---|---|---|
| `lecteur()` | `belongsTo(Lecteur::class, 'lecteur_id')` | Chaque emprunt appartient à un seul lecteur. |
| `livre()` | `belongsTo(Livre::class, 'livre_id')` | Chaque emprunt concerne un seul livre. |
| `bibliothecaire()` | `belongsTo(Bibliothecaire::class, 'bibliothecaire_id')` | Chaque emprunt est enregistré par un seul bibliothécaire. |

## Calcul du retard (pas de colonne en base)

`Emprunt` possède trois méthodes de calcul :

- `dateReference()` : renvoie `date_retour` si le livre est rendu, sinon aujourd'hui ;
- `enRetard()` : `true` si `dateReference()` est après `date_retour_prevue` ;
- `joursDeRetard()` : nombre de jours de retard (0 si aucun retard).

Exemple d'utilisation dans `php artisan tinker` :

```php
$emprunt = App\Models\Emprunt::first();
$emprunt->enRetard();      // true ou false
$emprunt->joursDeRetard(); // ex. 25
$emprunt->livre->titre;
$emprunt->lecteur->nom;
$emprunt->bibliothecaire->matricule;
```

## Exemples de requêtes utiles

```php
// Livres d'un auteur
App\Models\Auteur::where('nom', 'Dupont')->first()->livres;

// Livres d'une catégorie
App\Models\Categorie::where('libelle', 'Informatique')->first()->livres;

// Historique des emprunts d'un lecteur (avec le titre du livre)
App\Models\Lecteur::where('numero_carte', 'CARD-2026-001')->first()
    ->emprunts()->with('livre')->get();

// Emprunts enregistrés par un bibliothécaire
App\Models\Bibliothecaire::where('matricule', 'BIB-001')->first()->emprunts;

// Tous les emprunts en retard (non retournés)
App\Models\Emprunt::whereNull('date_retour')
    ->where('date_retour_prevue', '<', Illuminate\Support\Carbon::today())
    ->with(['lecteur', 'livre'])->get();
```
