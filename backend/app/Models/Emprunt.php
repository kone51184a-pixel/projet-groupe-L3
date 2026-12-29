<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Support\Carbon;

class Emprunt extends Model
{
    protected $fillable = [
        'date_emprunt',
        'date_retour_prevue',
        'date_retour',
        'lecteur_id',
        'livre_id',
        'bibliothecaire_id',
    ];

    protected $casts = [
        'date_emprunt' => 'date',
        'date_retour_prevue' => 'date',
        'date_retour' => 'date',
    ];

    /**
     * Chaque emprunt appartient à un seul lecteur (N-1).
     */
    public function lecteur(): BelongsTo
    {
        return $this->belongsTo(Lecteur::class, 'lecteur_id');
    }

    /**
     * Chaque emprunt concerne un seul livre (N-1).
     */
    public function livre(): BelongsTo
    {
        return $this->belongsTo(Livre::class, 'livre_id');
    }

    /**
     * Chaque emprunt est enregistré par un seul bibliothécaire (N-1).
     */
    public function bibliothecaire(): BelongsTo
    {
        return $this->belongsTo(Bibliothecaire::class, 'bibliothecaire_id');
    }

    /**
     * Date de référence pour le calcul du retard :
     * date de retour effectif si le livre est rendu, sinon aujourd'hui.
     */
    public function dateReference(): Carbon
    {
        return $this->date_retour?->copy()->startOfDay() ?? Carbon::today();
    }

    /**
     * Un emprunt est en retard si la date de référence dépasse la date prévue.
     * Le retard n'est pas stocké en base : il est calculé.
     */
    public function enRetard(): bool
    {
        return $this->dateReference()->greaterThan($this->date_retour_prevue->copy()->startOfDay());
    }

    /**
     * Nombre de jours de retard (0 si aucun retard).
     */
    public function joursDeRetard(): int
    {
        return max(0, $this->date_retour_prevue->copy()->startOfDay()->diffInDays($this->dateReference()));
    }
}
