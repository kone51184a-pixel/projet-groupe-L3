# Commandes utilisées (Windows PowerShell)

Toutes les commandes ci-dessous sont à lancer dans **PowerShell**, depuis le dossier du projet :

```powershell
cd "C:\Users\PRO SY\GestionBibliothequeM2"
```

## 1. Démarrer MySQL / XAMPP

Le service MySQL de XAMPP écoute ici sur le **port 3307** (config `C:\xampp\mysql\bin\my.ini`), avec l'utilisateur `root` et un mot de passe vide.
Dans XAMPP Control Panel, cliquer sur **Start** à côté de **MySQL**. Si vous le lancez en ligne de commande :

```powershell
Start-Process "C:\xampp\mysql\bin\mysqld.exe" -ArgumentList "--defaults-file=C:\xampp\mysql\bin\my.ini"
```

Création de la base (une seule fois) :

```powershell
& "C:\xampp\mysql\bin\mysql.exe" -u root -P 3307 -e "CREATE DATABASE IF NOT EXISTS gestion_bibliotheque_m2 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

Configuration dans `.env` :

```env
DB_CONNECTION=mysql
DB_HOST=127.0.0.1
DB_PORT=3307
DB_DATABASE=gestion_bibliotheque_m2
DB_USERNAME=root
DB_PASSWORD=
```

> Remarque : `config/database.php` utilise `utf8mb4_unicode_ci` au lieu de `utf8mb4_0900_ai_ci` pour rester compatible avec MariaDB 10.4 fourni par XAMPP.

## 2. Création du projet

```powershell
cd "C:\Users\PRO SY"
composer create-project laravel/laravel:^12.0 "GestionBibliothequeM2"
cd "C:\Users\PRO SY\GestionBibliothequeM2"
php artisan key:generate
```

Laravel **12.78.0** a été retenu car il est compatible avec **PHP 8.2.12** installé dans XAMPP.

## 3. Migrations et seeders

```powershell
php artisan migrate
php artisan db:seed
```

Pour repartir de zéro (supprime et recrée les tables, puis réinsère les données de test) :

```powershell
php artisan migrate:fresh --seed
```

Pour voir l'état des migrations :

```powershell
php artisan migrate:status
```

## 4. Vérifications

```powershell
php artisan tinker
```

Puis dans Tinker :

```php
App\Models\Categorie::count();
App\Models\Auteur::count();
App\Models\Livre::count();
App\Models\Lecteur::count();
App\Models\Bibliothecaire::count();
App\Models\Emprunt::count();

App\Models\Auteur::where('nom', 'Dupont')->first()->livres;
App\Models\Categorie::where('libelle', 'Informatique')->first()->livres;
App\Models\Lecteur::where('numero_carte', 'CARD-2026-001')->first()->emprunts;
App\Models\Bibliothecaire::where('matricule', 'BIB-001')->first()->emprunts;

$emprunt = App\Models\Emprunt::whereNull('date_retour')->first();
$emprunt->enRetard();
$emprunt->joursDeRetard();
```

## 5. Erreurs rencontrées et solutions

| Erreur | Cause | Solution appliquée |
|---|---|---|
| Composer bloque `laravel/framework ^11.0` (avis de sécurité `PKSA-...`) | Composer 2.11 refuse les versions comportant des vulnérabilités connues | Passage à Laravel `^12.0` (compatible PHP 8.2) + `nunomaduro/collision ^8.6` et `phpunit/phpunit ^11.5` |
| `SQLSTATE[HY000] [2002] ... refusée` sur le port 3307 | Le mysqld XAMPP n'était pas démarré | Démarrage de `C:\xampp\mysql\bin\mysqld.exe` avec `--defaults-file=C:\xampp\mysql\bin\my.ini` |
| `Unknown collation: 'utf8mb4_0900_ai_ci'` | Laravel 12 utilise par défaut une collation MySQL 8, absente de MariaDB 10.4 (XAMPP) | `config/database.php` : `'collation' => env('DB_COLLATION', 'utf8mb4_unicode_ci')` |
| `Plugin caching_sha2_password could not be loaded` avec le client `mysql.exe` | Un autre serveur MySQL 8 écoute sur le port 3306 ; le client XAMPP n'a pas ce plugin | Utilisation du serveur XAMPP sur le port **3307** (et du PDO PHP pour la création de la base) |

Toutes les vérifications finales ont été exécutées avec succès : 34 contrôles OK (volumes, clés étrangères, relations Eloquent dans les deux sens, cohérence des exemplaires, calcul des retards).
