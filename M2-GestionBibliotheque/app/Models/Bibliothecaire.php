<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Bibliothecaire extends Model
{
    protected $fillable = [
        'nom',
        'email',
        'matricule',
    ];

    /**
     * Un bibliothécaire peut enregistrer plusieurs emprunts (1-N).
     */
    public function emprunts(): HasMany
    {
        return $this->hasMany(Emprunt::class, 'bibliothecaire_id');
    }
}
