# Modèle relationnel — GestionBibliothequeM2

Ce document explique, avec des mots simples, comment le système est organisé :
1. le diagramme de cas d'utilisation ;
2. le diagramme de classes ;
3. le modèle relationnel (les tables et leurs liens).

## 1. Diagramme de cas d'utilisation

```mermaid
flowchart LR
    Lecteur((Lecteur))
    Bibliothecaire((Bibliothécaire))

    subgraph Systeme[ Système de gestion de bibliothèque ]
        UC1[Consulter le catalogue des livres]
        UC2[Consulter ses emprunts]
        UC3[Emprunter un livre]
        UC4[Enregistrer un retour]
        UC5[Consulter les retards]
        UC6[Gérer les catégories, auteurs et livres]
    end

    Lecteur --> UC1
    Lecteur --> UC2
    Bibliothecaire --> UC1
    Bibliothecaire --> UC3
    Bibliothecaire --> UC4
    Bibliothecaire --> UC5
    Bibliothecaire --> UC6
    UC3 --> Lecteur
    UC4 --> Lecteur
```

> Ce projet M2 fournit le **modèle de données** (tables, relations, données de test). Les écrans et traitements sont réalisés par les autres membres du groupe.

## 2. Diagramme de classes

```mermaid
classDiagram
    class Personne {
        <<classe conceptuelle>>
        +int id
        +string nom
        +string email
    }
    class Bibliothecaire {
        +string matricule
    }
    class Lecteur {
        +string numeroCarte
    }
    class Auteur {
        +int id
        +string nom
        +string prenom
    }
    class Categorie {
        +int id
        +string libelle
        +string description
    }
    class Livre {
        +int id
        +string titre
        +int nombreExemplaires
        +string isbn
        +int auteur_id
        +int categorie_id
    }
    class Emprunt {
        +int id
        +date dateEmprunt
        +date dateRetourPrevue
        +date dateRetour
        +int lecteur_id
        +int livre_id
        +int bibliothecaire_id
        +enRetard() bool
        +joursDeRetard() int
    }

    Personne <|-- Bibliothecaire
    Personne <|-- Lecteur
    Auteur "1" --> "0..*" Livre : écrit
    Categorie "1" --> "0..*" Livre : contient
    Livre "1" --> "0..*" Emprunt : est emprunté
    Lecteur "1" --> "0..*" Emprunt : effectue
    Bibliothecaire "1" --> "0..*" Emprunt : enregistre
```

**Héritage de `Personne` (important à comprendre)** :
`Personne` est une classe **conceptuelle parente** : elle sert à dire que les lecteurs et les bibliothécaires sont tous des personnes qui ont un `nom` et un `email`.
Dans la base de données, on **ne crée pas** de table `personnes` avec une jointure compliquée. On recopie simplement les deux colonnes `nom` et `email` dans les tables `lecteurs` et `bibliothecaires` :

- `lecteurs` = `nom`, `email` (de Personne) + `numero_carte` (propre au Lecteur) ;
- `bibliothecaires` = `nom`, `email` (de Personne) + `matricule` (propre au Bibliothécaire).

C'est une organisation simple, facile à lire et adaptée à un projet universitaire. En UML on dit que `Lecteur` et `Bibliothecaire` **héritent** de `Personne`, et en base on applique le principe « chaque classe concrète a sa table ».

## 3. Modèle relationnel

Une **clé primaire** (`PK`) est l'identifiant unique d'une ligne dans une table : ici toujours `id`.
Une **clé étrangère** (`FK`) est une colonne qui contient le `id` d'une ligne d'une autre table : elle crée le lien entre les deux tables.

### Les 6 tables

| Table | Colonnes | Rôle |
|---|---|---|
| `categories` | **id** (PK), libelle, description, created_at, updated_at | Classe les livres (Informatique, Mathématiques…) |
| `auteurs` | **id** (PK), nom, prenom, created_at, updated_at | Écrit les livres |
| `lecteurs` | **id** (PK), nom, email, numero_carte, created_at, updated_at | Personne qui emprunte |
| `bibliothecaires` | **id** (PK), nom, email, matricule, created_at, updated_at | Personne qui enregistre les emprunts |
| `livres` | **id** (PK), titre, nombre_exemplaires, isbn, **auteur_id** (FK), **categorie_id** (FK), created_at, updated_at | Livre de la bibliothèque |
| `emprunts` | **id** (PK), date_emprunt, date_retour_prevue, date_retour (nullable), **lecteur_id** (FK), **livre_id** (FK), **bibliothecaire_id** (FK), created_at, updated_at | Historique des prêts |

### Toutes les clés étrangères

| Clé étrangère | Référence | Signification simple |
|---|---|---|
| `livres.auteur_id` | `auteurs.id` | Quel auteur a écrit ce livre |
| `livres.categorie_id` | `categories.id` | Dans quelle catégorie se trouve ce livre |
| `emprunts.lecteur_id` | `lecteurs.id` | Quel lecteur a emprunté |
| `emprunts.livre_id` | `livres.id` | Quel livre a été emprunté |
| `emprunts.bibliothecaire_id` | `bibliothecaires.id` | Quel bibliothécaire a enregistré le prêt |

### Cardinalités (les 10 relations demandées)

| # | Relation | Cardinalité | Comment on l'a représentée |
|---|---|---|---|
| 1 | Auteur → Livre | 1 à plusieurs | `livres.auteur_id` |
| 2 | Livre → Auteur | plusieurs à 1 | `livres.auteur_id` (un seul auteur par livre) |
| 3 | Catégorie → Livre | 1 à plusieurs | `livres.categorie_id` |
| 4 | Livre → Catégorie | plusieurs à 1 | `livres.categorie_id` (une seule catégorie par livre) |
| 5 | Lecteur → Emprunt | 1 à plusieurs | `emprunts.lecteur_id` |
| 6 | Emprunt → Lecteur | plusieurs à 1 | `emprunts.lecteur_id` |
| 7 | Bibliothécaire → Emprunt | 1 à plusieurs | `emprunts.bibliothecaire_id` |
| 8 | Emprunt → Bibliothécaire | plusieurs à 1 | `emprunts.bibliothecaire_id` |
| 9 | Emprunt → Livre | plusieurs à 1 | `emprunts.livre_id` |
| 10 | Livre → Emprunt | 1 à plusieurs | `emprunts.livre_id` (un livre peut être emprunté plusieurs fois dans le temps) |

**Attention** : il n'y a **aucune** relation plusieurs-à-plusieurs entre Auteur et Livre, donc **aucune table pivot `livre_auteur`**. Si un ouvrage a plusieurs auteurs, on peut ajouter des lignes dans `auteurs`, mais dans ce projet chaque livre a exactement un auteur.

### Le retard n'est pas stocké

On ne met pas de colonne `retard` dans `emprunts` : on peut toujours le calculer avec :
- `date_retour_prevue` ;
- `date_retour` si le livre est déjà rendu, sinon la date du jour.

Voir les méthodes `enRetard()` et `joursDeRetard()` dans `app/Models/Emprunt.php`.
