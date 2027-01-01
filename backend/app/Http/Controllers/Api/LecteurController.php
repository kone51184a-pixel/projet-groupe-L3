<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Lecteur;
use Illuminate\Http\JsonResponse;

/**
 * Liste et fiche des lecteurs (reservees au bibliothecaire,
 * car elles contiennent les e-mails et numeros de carte).
 */
class LecteurController extends Controller
{
    /** GET /api/lecteurs */
    public function index(): JsonResponse
    {
        $lecteurs = Lecteur::query()->orderBy('nom')->get();

        return response()->json([
            'success' => true,
            'message' => 'Liste des lecteurs.',
            'data' => $lecteurs->map(fn (Lecteur $lecteur) => self::formater($lecteur))->all(),
        ]);
    }

    /** GET /api/lecteurs/{id} */
    public function show(int $id): JsonResponse
    {
        $lecteur = Lecteur::find($id);

        if (! $lecteur) {
            return response()->json([
                'success' => false,
                'message' => 'Lecteur introuvable.',
            ], 404);
        }

        return response()->json([
            'success' => true,
            'message' => 'Fiche du lecteur.',
            'data' => self::formater($lecteur),
        ]);
    }

    public static function formater(Lecteur $lecteur): array
    {
        return [
            'id' => $lecteur->id,
            'nom' => $lecteur->nom,
            'prenom' => null,
            'email' => $lecteur->email,
            'telephone' => null,
            'numero_carte' => $lecteur->numero_carte,
        ];
    }
}
