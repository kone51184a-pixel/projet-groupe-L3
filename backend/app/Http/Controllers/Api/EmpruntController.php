<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Bibliothecaire;
use App\Models\Emprunt;
use App\Models\Lecteur;
use App\Models\Livre;
use App\Models\User;
use Illuminate\Database\Eloquent\Builder;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Carbon;
use Illuminate\Support\Facades\DB;

class EmpruntController extends Controller
{
    public function index(): JsonResponse
    {
        $emprunts = $this->requeteBase()
            ->orderByDesc('date_emprunt')
            ->orderByDesc('id')
            ->get();

        return response()->json([
            'success' => true,
            'message' => 'Liste des emprunts.',
            'data' => $emprunts->map(fn (Emprunt $emprunt) => $this->formater($emprunt))->all(),
        ]);
    }

    public function retards(): JsonResponse
    {
        $emprunts = $this->requeteBase()
            ->whereNull('date_retour')
            ->whereDate('date_retour_prevue', '<', Carbon::today()->toDateString())
            ->orderBy('date_retour_prevue')
            ->orderBy('id')
            ->get();

        return response()->json([
            'success' => true,
            'message' => 'Liste des emprunts en retard.',
            'data' => $emprunts->map(fn (Emprunt $emprunt) => $this->formater($emprunt))->all(),
        ]);
    }

    public function historiqueLecteur(Request $request, int $id): JsonResponse
    {
        $user = $request->user();
        $lecteur = Lecteur::find($id);

        if ($user->role !== 'bibliothecaire') {
            if (! $lecteur || strcasecmp((string) $lecteur->email, (string) $user->email) !== 0) {
                return response()->json([
                    'success' => false,
                    'message' => 'Accès à cet historique non autorisé.',
                ], 403);
            }
        } elseif (! $lecteur) {
            return response()->json([
                'success' => false,
                'message' => 'Lecteur introuvable.',
            ], 404);
        }

        $emprunts = $this->requeteBase()
            ->where('lecteur_id', $lecteur->id)
            ->orderByDesc('date_emprunt')
            ->orderByDesc('id')
            ->get();

        return response()->json([
            'success' => true,
            'message' => 'Historique des emprunts du lecteur.',
            'data' => $emprunts->map(fn (Emprunt $emprunt) => $this->formater($emprunt))->all(),
        ]);
    }

    public function store(Request $request): JsonResponse
    {
        $aujourdhui = Carbon::today();

        $data = $request->validate([
            'livre_id' => ['required', 'integer', 'exists:livres,id'],
            'lecteur_id' => ['required', 'integer', 'exists:lecteurs,id'],
            'date_retour_prevue' => [
                'nullable',
                'date_format:Y-m-d',
                'after_or_equal:'.$aujourdhui->copy()->addDay()->toDateString(),
                'before_or_equal:'.$aujourdhui->copy()->addDays(30)->toDateString(),
            ],
        ]);

        $dateRetourPrevue = isset($data['date_retour_prevue'])
            ? Carbon::parse($data['date_retour_prevue'])->toDateString()
            : $aujourdhui->copy()->addDays(14)->toDateString();

        $resultat = DB::transaction(function () use ($data, $request, $aujourdhui, $dateRetourPrevue) {
            $livre = Livre::whereKey($data['livre_id'])->lockForUpdate()->firstOrFail();
            $lecteur = Lecteur::findOrFail($data['lecteur_id']);

            $empruntsEnCours = Emprunt::where('livre_id', $livre->id)
                ->whereNull('date_retour')
                ->count();

            if ($empruntsEnCours >= $livre->nombre_exemplaires) {
                return [
                    'statut' => 409,
                    'message' => "Aucun exemplaire disponible pour ce livre.",
                ];
            }

            $lecteurEnRetard = Emprunt::where('lecteur_id', $lecteur->id)
                ->whereNull('date_retour')
                ->whereDate('date_retour_prevue', '<', $aujourdhui->toDateString())
                ->exists();

            if ($lecteurEnRetard) {
                return [
                    'statut' => 409,
                    'message' => "Ce lecteur a un emprunt en retard.",
                ];
            }

            $empruntsLecteur = Emprunt::where('lecteur_id', $lecteur->id)
                ->whereNull('date_retour')
                ->count();

            if ($empruntsLecteur >= 3) {
                return [
                    'statut' => 409,
                    'message' => "Ce lecteur a déjà 3 emprunts en cours.",
                ];
            }

            $bibliothecaire = $this->bibliothecaireDe($request->user());

            if (! $bibliothecaire) {
                return [
                    'statut' => 422,
                    'message' => "Aucun bibliothécaire n'est associé à ce compte utilisateur.",
                ];
            }

            $emprunt = Emprunt::create([
                'date_emprunt' => $aujourdhui->toDateString(),
                'date_retour_prevue' => $dateRetourPrevue,
                'date_retour' => null,
                'lecteur_id' => $lecteur->id,
                'livre_id' => $livre->id,
                'bibliothecaire_id' => $bibliothecaire->id,
            ]);

            return $emprunt;
        });

        if (is_array($resultat)) {
            return response()->json([
                'success' => false,
                'message' => $resultat['message'],
            ], $resultat['statut']);
        }

        $resultat->load(['livre.auteur', 'livre.categorie', 'lecteur']);

        return response()->json([
            'success' => true,
            'message' => "Emprunt enregistré.",
            'data' => $this->formater($resultat),
        ], 201);
    }

    public function retourner(Request $request, int $id): JsonResponse
    {
        $resultat = DB::transaction(function () use ($id) {
            $emprunt = Emprunt::whereKey($id)->lockForUpdate()->first();

            if (! $emprunt) {
                return [
                    'statut' => 404,
                    'message' => 'Emprunt introuvable.',
                ];
            }

            if ($emprunt->date_retour !== null) {
                return [
                    'statut' => 409,
                    'message' => 'Cet emprunt est déjà rendu.',
                ];
            }

            $emprunt->date_retour = Carbon::today()->toDateString();
            $emprunt->save();

            return $emprunt;
        });

        if (is_array($resultat)) {
            return response()->json([
                'success' => false,
                'message' => $resultat['message'],
            ], $resultat['statut']);
        }

        $resultat->load(['livre.auteur', 'livre.categorie', 'lecteur']);

        return response()->json([
            'success' => true,
            'message' => 'Retour enregistré.',
            'data' => $this->formater($resultat),
        ]);
    }

    private function bibliothecaireDe(User $user): ?Bibliothecaire
    {
        return Bibliothecaire::where('email', $user->email)->first();
    }

    private function requeteBase(): Builder
    {
        return Emprunt::query()->with([
            'livre' => fn ($query) => $query
                ->with(['auteur', 'categorie'])
                ->withCount([
                    'emprunts as emprunts_en_cours_count' => fn ($q) => $q->whereNull('date_retour'),
                ]),
            'lecteur',
        ]);
    }

    private function formater(Emprunt $emprunt): array
    {
        $emprunt->loadMissing(['livre.auteur', 'livre.categorie', 'lecteur']);

        $rendu = $emprunt->date_retour !== null;
        $enRetard = ! $rendu
            && $emprunt->date_retour_prevue !== null
            && $emprunt->date_retour_prevue->lt(Carbon::today());

        $statut = $rendu ? 'rendu' : ($enRetard ? 'en_retard' : 'en_cours');

        $livre = $emprunt->livre;
        $livreData = null;

        if ($livre) {
            $enCours = $livre->getAttribute('emprunts_en_cours_count');
            if ($enCours === null) {
                $enCours = $livre->emprunts()->whereNull('date_retour')->count();
            }

            $auteur = $livre->auteur;
            $categorie = $livre->categorie;

            $livreData = [
                'id' => $livre->id,
                'titre' => $livre->titre,
                'auteur' => $auteur
                    ? trim(($auteur->prenom ?? '').' '.($auteur->nom ?? ''))
                    : null,
                'isbn' => $livre->isbn,
                'annee_publication' => null,
                'nombre_exemplaires' => $livre->nombre_exemplaires,
                'exemplaires_disponibles' => max(0, (int) $livre->nombre_exemplaires - (int) $enCours),
                'categorie' => $categorie ? [
                    'id' => $categorie->id,
                    'nom' => $categorie->libelle,
                ] : null,
            ];
        }

        $lecteur = $emprunt->lecteur;

        return [
            'id' => $emprunt->id,
            'livre' => $livreData,
            'lecteur' => $lecteur ? [
                'id' => $lecteur->id,
                'nom' => $lecteur->nom,
                'prenom' => null,
                'email' => $lecteur->email,
                'telephone' => null,
            ] : null,
            'date_emprunt' => $emprunt->date_emprunt?->format('Y-m-d'),
            'date_retour_prevue' => $emprunt->date_retour_prevue?->format('Y-m-d'),
            'date_retour_effective' => $emprunt->date_retour?->format('Y-m-d'),
            'statut' => $statut,
            'en_retard' => $enRetard,
            'bibliothecaire_id' => $emprunt->bibliothecaire_id,
        ];
    }
}
