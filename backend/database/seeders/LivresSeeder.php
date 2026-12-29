<?php

namespace Database\Seeders;

use App\Models\Auteur;
use App\Models\Categorie;
use App\Models\Livre;
use Illuminate\Database\Seeder;

class LivresSeeder extends Seeder
{
    public function run(): void
    {
        $auteur = fn (string $nom, string $prenom) => Auteur::where('nom', $nom)->where('prenom', $prenom)->firstOrFail();
        $categorie = fn (string $libelle) => Categorie::where('libelle', $libelle)->firstOrFail();

        $livres = [
            ['titre' => 'Introduction aux algorithmes', 'nombre_exemplaires' => 4, 'isbn' => '978-2-01-234001-1', 'auteur' => ['Dupont', 'Jean'], 'categorie' => 'Informatique'],
            ['titre' => 'Bases de données relationnelles', 'nombre_exemplaires' => 3, 'isbn' => '978-2-01-234002-8', 'auteur' => ['Dupont', 'Jean'], 'categorie' => 'Informatique'],
            ['titre' => 'Programmation PHP avec Laravel', 'nombre_exemplaires' => 2, 'isbn' => '978-2-01-234003-5', 'auteur' => ['Martin', 'Claire'], 'categorie' => 'Informatique'],
            ['titre' => 'Réseaux informatiques', 'nombre_exemplaires' => 3, 'isbn' => '978-2-01-234004-2', 'auteur' => ['Bernard', 'Ahmed'], 'categorie' => 'Informatique'],
            ['titre' => 'Algèbre linéaire appliquée', 'nombre_exemplaires' => 3, 'isbn' => '978-2-01-234005-9', 'auteur' => ['Lefèvre', 'Sophie'], 'categorie' => 'Mathématiques'],
            ['titre' => 'Statistiques pour la gestion', 'nombre_exemplaires' => 2, 'isbn' => '978-2-01-234006-6', 'auteur' => ['Moreau', 'Luc'], 'categorie' => 'Mathématiques'],
            ['titre' => 'Analyse mathématique', 'nombre_exemplaires' => 2, 'isbn' => '978-2-01-234007-3', 'auteur' => ['Lefèvre', 'Sophie'], 'categorie' => 'Mathématiques'],
            ['titre' => 'Contes et récits du XXe siècle', 'nombre_exemplaires' => 4, 'isbn' => '978-2-01-234008-0', 'auteur' => ['Petit', 'Marie'], 'categorie' => 'Littérature'],
            ['titre' => 'Histoire de la France contemporaine', 'nombre_exemplaires' => 3, 'isbn' => '978-2-01-234009-7', 'auteur' => ['Moreau', 'Luc'], 'categorie' => 'Histoire'],
            ['titre' => 'Économie générale', 'nombre_exemplaires' => 3, 'isbn' => '978-2-01-234010-3', 'auteur' => ['Bernard', 'Ahmed'], 'categorie' => 'Sciences économiques'],
            ['titre' => 'Gestion de projet informatique', 'nombre_exemplaires' => 2, 'isbn' => '978-2-01-234011-0', 'auteur' => ['Martin', 'Claire'], 'categorie' => 'Informatique'],
            ['titre' => 'Comptabilité et gestion', 'nombre_exemplaires' => 2, 'isbn' => '978-2-01-234012-7', 'auteur' => ['Petit', 'Marie'], 'categorie' => 'Sciences économiques'],
        ];

        foreach ($livres as $livre) {
            Livre::firstOrCreate(
                ['isbn' => $livre['isbn']],
                [
                    'titre' => $livre['titre'],
                    'nombre_exemplaires' => $livre['nombre_exemplaires'],
                    'isbn' => $livre['isbn'],
                    'auteur_id' => $auteur($livre['auteur'][0], $livre['auteur'][1])->id,
                    'categorie_id' => $categorie($livre['categorie'])->id,
                ]
            );
        }
    }
}
