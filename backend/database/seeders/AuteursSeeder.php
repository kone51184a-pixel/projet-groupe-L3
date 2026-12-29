<?php

namespace Database\Seeders;

use App\Models\Auteur;
use Illuminate\Database\Seeder;

class AuteursSeeder extends Seeder
{
    public function run(): void
    {
        $auteurs = [
            ['nom' => 'Dupont', 'prenom' => 'Jean'],
            ['nom' => 'Martin', 'prenom' => 'Claire'],
            ['nom' => 'Bernard', 'prenom' => 'Ahmed'],
            ['nom' => 'Lefèvre', 'prenom' => 'Sophie'],
            ['nom' => 'Moreau', 'prenom' => 'Luc'],
            ['nom' => 'Petit', 'prenom' => 'Marie'],
        ];

        foreach ($auteurs as $auteur) {
            Auteur::firstOrCreate(
                ['nom' => $auteur['nom'], 'prenom' => $auteur['prenom']],
                $auteur
            );
        }
    }
}
