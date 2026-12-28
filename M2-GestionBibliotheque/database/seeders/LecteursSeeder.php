<?php

namespace Database\Seeders;

use App\Models\Lecteur;
use Illuminate\Database\Seeder;

class LecteursSeeder extends Seeder
{
    public function run(): void
    {
        $lecteurs = [
            ['nom' => 'Alice Benali', 'email' => 'alice.benali@etudiant.fr', 'numero_carte' => 'CARD-2026-001'],
            ['nom' => 'Karim Haddad', 'email' => 'karim.haddad@etudiant.fr', 'numero_carte' => 'CARD-2026-002'],
            ['nom' => 'Sarah Durand', 'email' => 'sarah.durand@etudiant.fr', 'numero_carte' => 'CARD-2026-003'],
            ['nom' => 'Thomas Laurent', 'email' => 'thomas.laurent@etudiant.fr', 'numero_carte' => 'CARD-2026-004'],
            ['nom' => 'Nina Morel', 'email' => 'nina.morel@etudiant.fr', 'numero_carte' => 'CARD-2026-005'],
            ['nom' => 'Youssef Amrani', 'email' => 'youssef.amrani@etudiant.fr', 'numero_carte' => 'CARD-2026-006'],
        ];

        foreach ($lecteurs as $lecteur) {
            Lecteur::firstOrCreate(['numero_carte' => $lecteur['numero_carte']], $lecteur);
        }
    }
}
