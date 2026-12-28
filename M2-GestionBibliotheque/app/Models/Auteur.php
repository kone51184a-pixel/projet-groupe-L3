<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Auteur extends Model
{
    protected $fillable = [
        'nom',
        'prenom',
    ];

    /**
     * Un auteur peut écrire plusieurs livres (1-N).
     */
    public function livres(): HasMany
    {
        return $this->hasMany(Livre::class, 'auteur_id');
    }
}
