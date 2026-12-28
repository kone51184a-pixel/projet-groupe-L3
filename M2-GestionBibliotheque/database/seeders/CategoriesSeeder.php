<?php

namespace Database\Seeders;

use App\Models\Categorie;
use Illuminate\Database\Seeder;

class CategoriesSeeder extends Seeder
{
    public function run(): void
    {
        $categories = [
            ['libelle' => 'Informatique', 'description' => 'Algorithmique, bases de données, réseaux et développement'],
            ['libelle' => 'Mathématiques', 'description' => 'Algèbre, analyse et statistiques appliquées à la gestion'],
            ['libelle' => 'Littérature', 'description' => 'Romans, nouvelles et œuvres classiques'],
            ['libelle' => 'Histoire', 'description' => 'Histoire contemporaine et études historiques'],
            ['libelle' => 'Sciences économiques', 'description' => 'Économie générale, comptabilité et gestion de projet'],
        ];

        foreach ($categories as $categorie) {
            Categorie::firstOrCreate(['libelle' => $categorie['libelle']], $categorie);
        }
    }
}
