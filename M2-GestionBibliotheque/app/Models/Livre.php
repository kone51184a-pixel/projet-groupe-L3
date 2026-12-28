<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Livre extends Model
{
    protected $fillable = [
        'titre',
        'nombre_exemplaires',
        'isbn',
        'auteur_id',
        'categorie_id',
    ];

    protected $casts = [
        'nombre_exemplaires' => 'integer',
    ];

    /**
     * Chaque livre possède exactement un auteur (N-1).
     */
    public function auteur(): BelongsTo
    {
        return $this->belongsTo(Auteur::class, 'auteur_id');
    }

    /**
     * Chaque livre appartient à une seule catégorie (N-1).
     */
    public function categorie(): BelongsTo
    {
        return $this->belongsTo(Categorie::class, 'categorie_id');
    }

    /**
     * Un livre peut apparaître dans plusieurs emprunts au fil du temps (1-N).
     */
    public function emprunts(): HasMany
    {
        return $this->hasMany(Emprunt::class, 'livre_id');
    }
}
