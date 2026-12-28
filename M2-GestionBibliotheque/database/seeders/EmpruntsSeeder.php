<?php

namespace Database\Seeders;

use App\Models\Bibliothecaire;
use App\Models\Emprunt;
use App\Models\Lecteur;
use App\Models\Livre;
use Illuminate\Database\Seeder;
use Illuminate\Support\Carbon;

class EmpruntsSeeder extends Seeder
{
    public function run(): void
    {
        if (Emprunt::exists()) {
            return;
        }

        $lecteur = fn (string $carte) => Lecteur::where('numero_carte', $carte)->firstOrFail();
        $bibliothecaire = fn (string $matricule) => Bibliothecaire::where('matricule', $matricule)->firstOrFail();
        $livre = fn (string $isbn) => Livre::where('isbn', $isbn)->firstOrFail();

        $aujourdhui = Carbon::today();

        // Each row: reader card, book ISBN, librarian matricule,
        // loan date offset, due date offset, return date offset (null = not returned yet).
        $emprunts = [
            // En retard (non retournés, date prévue dépassée)
            ['CARD-2026-001', '978-2-01-234001-1', 'BIB-001', -40, -25, null],
            ['CARD-2026-002', '978-2-01-234003-5', 'BIB-002', -30, -10, null],
            ['CARD-2026-003', '978-2-01-234008-0', 'BIB-001', -50, -20, null],
            ['CARD-2026-004', '978-2-01-234010-3', 'BIB-003', -35, -5, null],

            // En cours (non retournés, dans les délais)
            ['CARD-2026-001', '978-2-01-234002-8', 'BIB-001', -5, 15, null],
            ['CARD-2026-002', '978-2-01-234005-9', 'BIB-002', -3, 17, null],
            ['CARD-2026-005', '978-2-01-234004-2', 'BIB-001', -10, 10, null],
            ['CARD-2026-006', '978-2-01-234006-6', 'BIB-003', -2, 12, null],
            ['CARD-2026-003', '978-2-01-234012-7', 'BIB-002', -1, 20, null],

            // Déjà retournés (à temps ou avec retard à l'époque)
            ['CARD-2026-004', '978-2-01-234007-3', 'BIB-001', -60, -30, -32],
            ['CARD-2026-005', '978-2-01-234009-7', 'BIB-002', -55, -25, -25],
            ['CARD-2026-006', '978-2-01-234011-0', 'BIB-003', -45, -20, -12],
            ['CARD-2026-001', '978-2-01-234003-5', 'BIB-001', -25, -10, -8],
            ['CARD-2026-002', '978-2-01-234001-1', 'BIB-002', -70, -45, -40],
        ];

        foreach ($emprunts as [$carte, $isbn, $matricule, $debut, $prevue, $retour]) {
            Emprunt::create([
                'date_emprunt' => $aujourdhui->copy()->addDays($debut),
                'date_retour_prevue' => $aujourdhui->copy()->addDays($prevue),
                'date_retour' => $retour === null ? null : $aujourdhui->copy()->addDays($retour),
                'lecteur_id' => $lecteur($carte)->id,
                'livre_id' => $livre($isbn)->id,
                'bibliothecaire_id' => $bibliothecaire($matricule)->id,
            ]);
        }
    }
}
