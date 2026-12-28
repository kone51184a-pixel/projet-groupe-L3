<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('livres', function (Blueprint $table) {
            $table->id();
            $table->string('titre', 200);
            $table->unsignedInteger('nombre_exemplaires')->default(1);
            $table->string('isbn', 20)->unique();

            // Direct foreign keys (no pivot table livre_auteur)
            $table->foreignId('auteur_id')->constrained('auteurs')->restrictOnDelete();
            $table->foreignId('categorie_id')->constrained('categories')->restrictOnDelete();

            $table->timestamps();

            $table->index(['auteur_id', 'categorie_id']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('livres');
    }
};
