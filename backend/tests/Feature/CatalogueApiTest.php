<?php

namespace Tests\Feature;

use App\Models\Auteur;
use App\Models\Categorie;
use App\Models\Emprunt;
use App\Models\Bibliothecaire;
use App\Models\Lecteur;
use App\Models\Livre;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class CatalogueApiTest extends TestCase
{
    use RefreshDatabase;

    private function donnees(): array
    {
        $auteur = Auteur::create(['nom' => 'Ba', 'prenom' => 'Mariama']);
        $categorie = Categorie::create(['libelle' => 'Littérature', 'description' => 'Romans']);
        $livre = Livre::create([
            'titre' => 'Une si longue lettre', 'nombre_exemplaires' => 2,
            'isbn' => '978-0001', 'auteur_id' => $auteur->id, 'categorie_id' => $categorie->id,
        ]);
        Livre::create([
            'titre' => 'Bases de données', 'nombre_exemplaires' => 1,
            'isbn' => '978-0002', 'auteur_id' => $auteur->id, 'categorie_id' => $categorie->id,
        ]);
        $lecteur = Lecteur::create(['nom' => 'Aminata Traoré', 'email' => 'aminata@example.com', 'numero_carte' => 'CARD-1']);
        $biblio = Bibliothecaire::create(['nom' => 'Biblio', 'email' => 'biblio@example.com', 'matricule' => 'BIB-1']);
        Emprunt::create([
            'date_emprunt' => now()->toDateString(), 'date_retour_prevue' => now()->addDays(14)->toDateString(),
            'lecteur_id' => $lecteur->id, 'livre_id' => $livre->id, 'bibliothecaire_id' => $biblio->id,
        ]);

        return compact('livre', 'lecteur');
    }

    public function test_les_routes_exigent_une_connexion(): void
    {
        $this->getJson('/api/livres')->assertUnauthorized();
        $this->getJson('/api/lecteurs')->assertUnauthorized();
    }

    public function test_un_lecteur_connecte_voit_le_catalogue_avec_les_disponibilites(): void
    {
        $d = $this->donnees();
        Sanctum::actingAs(User::factory()->create(['role' => 'lecteur']));

        $this->getJson('/api/livres')
            ->assertOk()
            ->assertJsonPath('success', true)
            ->assertJsonCount(2, 'data');

        $this->getJson('/api/livres/'.$d['livre']->id)
            ->assertOk()
            ->assertJsonPath('data.titre', 'Une si longue lettre')
            ->assertJsonPath('data.auteur', 'Mariama Ba')
            ->assertJsonPath('data.categorie.nom', 'Littérature')
            ->assertJsonPath('data.exemplaires_disponibles', 1);
    }

    public function test_la_recherche_filtre_par_titre_ou_auteur(): void
    {
        $this->donnees();
        Sanctum::actingAs(User::factory()->create(['role' => 'lecteur']));

        $this->getJson('/api/livres?recherche=lettre')->assertOk()->assertJsonCount(1, 'data');
        $this->getJson('/api/livres?recherche=mariama')->assertOk()->assertJsonCount(2, 'data');
        $this->getJson('/api/livres?recherche=hugo')->assertOk()->assertJsonCount(0, 'data');
    }

    public function test_livre_inexistant_renvoie_404(): void
    {
        Sanctum::actingAs(User::factory()->create(['role' => 'lecteur']));
        $this->getJson('/api/livres/999')->assertNotFound()->assertJsonPath('success', false);
    }

    public function test_la_liste_des_lecteurs_est_reservee_au_bibliothecaire(): void
    {
        $d = $this->donnees();

        Sanctum::actingAs(User::factory()->create(['role' => 'lecteur']));
        $this->getJson('/api/lecteurs')->assertForbidden();

        Sanctum::actingAs(User::factory()->create(['role' => 'bibliothecaire']));
        $this->getJson('/api/lecteurs')
            ->assertOk()
            ->assertJsonCount(1, 'data')
            ->assertJsonPath('data.0.numero_carte', 'CARD-1');
        $this->getJson('/api/lecteurs/'.$d['lecteur']->id)->assertOk()->assertJsonPath('data.nom', 'Aminata Traoré');
        $this->getJson('/api/lecteurs/999')->assertNotFound();
    }
}
