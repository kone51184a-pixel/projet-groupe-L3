<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Livre;
use Illuminate\Database\Eloquent\Builder;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

/**
 * Catalogue des livres (routes consommees par l'application Android).
 * Format de reponse identique a celui des emprunts : { success, message, data }.
 */
class LivreController extends Controller
{
    /** GET /api/livres?recherche=... : recherche sur le titre, l'auteur ou l'ISBN. */
    public function index(Request $request): JsonResponse
    {
        $recherche = trim((string) $request->query('recherche', ''));

        $livres = $this->requeteBase()
            ->when($recherche !== '', function (Builder $query) use ($recherche) {
                $motif = '%'.$recherche.'%';
                $query->where(function (Builder $q) use ($motif) {
                    $q->where('titre', 'like', $motif)
                        ->orWhere('isbn', 'like', $motif)
                        ->orWhereHas('auteur', fn (Builder $a) => $a
                            ->where('nom', 'like', $motif)
                            ->orWhere('prenom', 'like', $motif));
                });
            })
            ->orderBy('titre')
            ->get();

        return response()->json([
            'success' => true,
            'message' => 'Liste des livres.',
            'data' => $livres->map(fn (Livre $livre) => self::formater($livre))->all(),
        ]);
    }

    /** GET /api/livres/{id} */
    public function show(int $id): JsonResponse
    {
        $livre = $this->requeteBase()->find($id);

        if (! $livre) {
            return response()->json([
                'success' => false,
                'message' => 'Livre introuvable.',
            ], 404);
        }

        return response()->json([
            'success' => true,
            'message' => 'Détail du livre.',
            'data' => self::formater($livre),
        ]);
    }

    private function requeteBase(): Builder
    {
        return Livre::query()
            ->with(['auteur', 'categorie'])
            ->withCount([
                'emprunts as emprunts_en_cours_count' => fn ($q) => $q->whereNull('date_retour'),
            ]);
    }

    public static function formater(Livre $livre): array
    {
        $auteur = $livre->auteur;
        $categorie = $livre->categorie;
        $enCours = (int) ($livre->getAttribute('emprunts_en_cours_count')
            ?? $livre->emprunts()->whereNull('date_retour')->count());

        return [
            'id' => $livre->id,
            'titre' => $livre->titre,
            'auteur' => $auteur ? trim(($auteur->prenom ?? '').' '.($auteur->nom ?? '')) : null,
            'isbn' => $livre->isbn,
            'annee_publication' => null,
            'nombre_exemplaires' => $livre->nombre_exemplaires,
            'exemplaires_disponibles' => max(0, (int) $livre->nombre_exemplaires - $enCours),
            'categorie' => $categorie ? [
                'id' => $categorie->id,
                'nom' => $categorie->libelle,
            ] : null,
        ];
    }
}
