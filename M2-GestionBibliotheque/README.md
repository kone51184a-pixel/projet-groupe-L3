# GestionBibliothequeM2 — Projet universitaire (partie M2)

Projet Laravel **12.78.0** (PHP 8.2 / MySQL XAMPP) contenant uniquement la partie **M2 : modèle de données** d'une application de gestion de bibliothèque :

- diagrammes UML (cas d'utilisation et classes) en Mermaid ;
- modèle relationnel (6 tables) ;
- 6 migrations dans l'ordre des dépendances ;
- 6 modèles Eloquent avec toutes les relations en français ;
- seeders avec données de test cohérentes ;
- calcul du retard sans colonne stockée.

Aucun contrôleur, API, interface ou authentification n'a été ajouté : ces parties appartiennent aux autres membres du groupe.

## Démarrage rapide (Windows PowerShell)

```powershell
cd "C:\Users\PRO SY\GestionBibliothequeM2"
composer install
cp .env.example .env
php artisan key:generate
```

Dans `.env` : base `gestion_bibliotheque_m2`, `DB_PORT=3307`, `DB_USERNAME=root`, `DB_PASSWORD=` (MySQL XAMPP). Créer la base si nécessaire :

```powershell
& "C:\xampp\mysql\bin\mysql.exe" -u root -P 3307 -e "CREATE DATABASE IF NOT EXISTS gestion_bibliotheque_m2 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

Puis :

```powershell
php artisan migrate:fresh --seed
```

> `config/database.php` force la collation `utf8mb4_unicode_ci` pour la compatibilité avec MariaDB 10.4 (XAMPP).

## Documentation

Tout est expliqué dans le dossier [`documentation_m2`](documentation_m2) :

- [`modele_relationnel.md`](documentation_m2/modele_relationnel.md) — diagrammes, tables, clés primaires/étrangères, cardinalités, héritage de `Personne` ;
- [`structure_base_de_bdd.md`](documentation_m2/structure_base_de_bdd.md) — détail des colonnes, index, règles de suppression, données de test ;
- [`relations_eloquent.md`](documentation_m2/relations_eloquent.md) — toutes les relations et exemples de requêtes ;
- [`commandes_utilisees.md`](documentation_m2/commandes_utilisees.md) — commandes PowerShell et erreurs rencontrées.
