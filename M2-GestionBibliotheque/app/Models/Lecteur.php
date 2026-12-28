<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Lecteur extends Model
{
    protected $fillable = [
        'nom',
        'email',
        'numero_carte',
    ];

    /**
     * Un lecteur peut effectuer plusieurs emprunts (1-N).
     */
    public function emprunts(): HasMany
    {
        return $this->hasMany(Emprunt::class, 'lecteur_id');
    }
}
