<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $this->call([
            CategoriesSeeder::class,
            AuteursSeeder::class,
            LecteursSeeder::class,
            BibliothecairesSeeder::class,
            LivresSeeder::class,
            EmpruntsSeeder::class,
        ]);
    }
}
