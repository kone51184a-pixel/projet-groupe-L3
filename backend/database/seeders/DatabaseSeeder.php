<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;

class DatabaseSeeder extends Seeder
{
    use WithoutModelEvents;

    /**
     * Seed the application's database.
     */
    public function run(): void
    {
        User::firstOrCreate(
            ['email' => 'test@example.com'],
            [
                'name' => 'Test User',
                'password' => Hash::make('password'),
                'role' => 'lecteur',
            ]
        );

        // Données M2 : gestion de bibliothèque
        $this->call([
            CategoriesSeeder::class,
            AuteursSeeder::class,
            LecteursSeeder::class,
            BibliothecairesSeeder::class,
            LivresSeeder::class,
            EmpruntsSeeder::class,
        ]);

        User::firstOrCreate(
            ['email' => 'sophie.bernard@bibliotheque.fr'],
            [
                'name' => 'Sophie Bernard',
                'password' => Hash::make('password123'),
                'role' => 'bibliothecaire',
            ]
        );
    }
}
