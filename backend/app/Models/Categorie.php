<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Categorie extends Model
{
    protected $fillable = [
        'libelle',
        'description',
    ];

    /**
     * Une catégorie peut contenir plusieurs livres (1-N).
     */
    public function livres(): HasMany
    {
        return $this->hasMany(Livre::class, 'categorie_id');
    }
}
