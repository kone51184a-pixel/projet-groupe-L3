<?php

namespace Database\Seeders;

use App\Models\Bibliothecaire;
use Illuminate\Database\Seeder;

class BibliothecairesSeeder extends Seeder
{
    public function run(): void
    {
        $bibliothecaires = [
            ['nom' => 'Sophie Bernard', 'email' => 'sophie.bernard@bibliotheque.fr', 'matricule' => 'BIB-001'],
            ['nom' => 'Marc Dubois', 'email' => 'marc.dubois@bibliotheque.fr', 'matricule' => 'BIB-002'],
            ['nom' => 'Julie Fontaine', 'email' => 'julie.fontaine@bibliotheque.fr', 'matricule' => 'BIB-003'],
        ];

        foreach ($bibliothecaires as $bibliothecaire) {
            Bibliothecaire::firstOrCreate(['matricule' => $bibliothecaire['matricule']], $bibliothecaire);
        }
    }
}
