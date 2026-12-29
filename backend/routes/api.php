<?php

use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\EmpruntController;
use App\Http\Middleware\EnsureBibliothecaire;
use Illuminate\Support\Facades\Route;

/*
| API du projet Gestion de bibliotheque (Groupe 1)
| Adresse de base : http://127.0.0.1:8000/api   (emulateur Android : http://10.0.2.2:8000/api)
*/

Route::get('/', fn () => response()->json([
    'success' => true,
    'message' => 'API Gestion de bibliothèque — Groupe 1',
]));

// ----- Authentification (M1) -----
Route::post('/register', [AuthController::class, 'register']);
Route::post('/login', [AuthController::class, 'login']);

Route::middleware('auth:sanctum')->group(function () {
    Route::get('/user', [AuthController::class, 'me']);
    Route::post('/logout', [AuthController::class, 'logout']);

    Route::middleware(EnsureBibliothecaire::class)->group(function () {
        Route::get('/emprunts', [EmpruntController::class, 'index']);
        Route::get('/emprunts/retards', [EmpruntController::class, 'retards']);
        Route::post('/emprunts', [EmpruntController::class, 'store']);
        Route::post('/emprunts/{id}/retour', [EmpruntController::class, 'retourner']);
    });

    Route::get('/lecteurs/{id}/emprunts', [EmpruntController::class, 'historiqueLecteur']);
});
