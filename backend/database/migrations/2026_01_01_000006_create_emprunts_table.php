<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('emprunts', function (Blueprint $table) {
            $table->id();
            $table->date('date_emprunt');
            $table->date('date_retour_prevue');
            $table->date('date_retour')->nullable();

            $table->foreignId('lecteur_id')->constrained('lecteurs')->restrictOnDelete();
            $table->foreignId('livre_id')->constrained('livres')->restrictOnDelete();
            $table->foreignId('bibliothecaire_id')->constrained('bibliothecaires')->restrictOnDelete();

            $table->timestamps();

            // Useful indexes for overdue queries and book history
            $table->index('date_retour_prevue');
            $table->index(['livre_id', 'date_emprunt']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('emprunts');
    }
};
