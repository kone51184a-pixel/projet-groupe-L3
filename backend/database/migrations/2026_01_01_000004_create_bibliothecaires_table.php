<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('bibliothecaires', function (Blueprint $table) {
            $table->id();
            // Attributes inherited conceptually from Personne
            $table->string('nom', 100);
            $table->string('email', 150)->unique();
            // Specific attribute of Bibliothecaire
            $table->string('matricule', 30)->unique();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('bibliothecaires');
    }
};
