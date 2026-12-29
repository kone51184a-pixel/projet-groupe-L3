<?php

namespace Tests\Feature;

use App\Models\Auteur;
use App\Models\Bibliothecaire;
use App\Models\Categorie;
use App\Models\Emprunt;
use App\Models\Lecteur;
use App\Models\Livre;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Carbon;
use Illuminate\Support\Facades\Hash;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class EmpruntApiTest extends TestCase
{
    use RefreshDatabase;

    protected function setUp(): void
    {
        parent::setUp();
        Carbon::setTestNow('2026-06-15 10:00:00');
    }

    protected function tearDown(): void
    {
        Carbon::setTestNow();
        parent::tearDown();
    }

    private function creerLivre(int $exemplaires = 2): Livre
    {
        $auteur = Auteur::create(['nom' => 'Dupont', 'prenom' => 'Jean']);
        $categorie = Categorie::create(['libelle' => 'Informatique', 'description' => 'Dev']);
        static $compteur = 0;
        $compteur++;

        return Livre::create([
            'titre' => 'Livre '.$compteur,
            'nombre_exemplaires' => $exemplaires,
            'isbn' => 'ISBN-'.$compteur,
            'auteur_id' => $auteur->id,
            'categorie_id' => $categorie->id,
        ]);
    }

    private function creerLecteur(): Lecteur
    {
        static $compteur = 0;
        $compteur++;

        return Lecteur::create([
            'nom' => 'Lecteur '.$compteur,
            'email' => 'lecteur'.$compteur.'@example.com',
            'numero_carte' => 'CARD-'.$compteur,
        ]);
    }

    private function creerBibliothecaire(): Bibliothecaire
    {
        static $compteur = 0;
        $compteur++;

        return Bibliothecaire::create([
            'nom' => 'Biblio '.$compteur,
            'email' => 'biblio'.$compteur.'@example.com',
            'matricule' => 'BIB-'.$compteur,
        ]);
    }

    private function creerUser(string $role, ?string $email = null): User
    {
        return User::factory()->create(array_filter([
            'role' => $role,
            'email' => $email,
        ]));
    }

    private function creerEmprunt(
        Livre $livre,
        Lecteur $lecteur,
        string $dateEmprunt,
        string $datePrevue,
        ?string $dateRetour = null
    ): Emprunt {
        return Emprunt::create([
            'date_emprunt' => $dateEmprunt,
            'date_retour_prevue' => $datePrevue,
            'date_retour' => $dateRetour,
            'lecteur_id' => $lecteur->id,
            'livre_id' => $livre->id,
            'bibliothecaire_id' => $this->creerBibliothecaire()->id,
        ]);
    }

    public function test_sans_jeton_renvoie_401(): void
    {
        $this->getJson('/api/emprunts')->assertStatus(401);
        $this->postJson('/api/emprunts', [])->assertStatus(401);
        $this->getJson('/api/emprunts/retards')->assertStatus(401);
        $this->getJson('/api/lecteurs/1/emprunts')->assertStatus(401);
        $this->postJson('/api/emprunts/1/retour')->assertStatus(401);
    }

    public function test_lecteur_ne_peut_pas_acceder_403(): void
    {
        Sanctum::actingAs($this->creerUser('lecteur'));

        $this->getJson('/api/emprunts')->assertStatus(403);
        $this->getJson('/api/emprunts/retards')->assertStatus(403);
        $this->postJson('/api/emprunts', [])->assertStatus(403);
        $this->postJson('/api/emprunts/1/retour')->assertStatus(403);
        $this->getJson('/api/lecteurs/1/emprunts')->assertStatus(403);
    }

    public function test_liste_des_emprunts_avec_champs_attendus_par_android(): void
    {
        Sanctum::actingAs($this->creerUser('bibliothecaire'));

        $livre = $this->creerLivre(3);
        $lecteur = $this->creerLecteur();
        $this->creerEmprunt($livre, $lecteur, '2026-06-10', '2026-06-24');

        $response = $this->getJson('/api/emprunts');

        $response->assertOk()
            ->assertJsonPath('success', true)
            ->assertJsonPath('data.0.livre.id', $livre->id)
            ->assertJsonPath('data.0.livre.auteur', 'Jean Dupont')
            ->assertJsonPath('data.0.livre.nombre_exemplaires', 3)
            ->assertJsonPath('data.0.livre.exemplaires_disponibles', 2)
            ->assertJsonPath('data.0.livre.categorie.nom', 'Informatique')
            ->assertJsonPath('data.0.lecteur.id', $lecteur->id)
            ->assertJsonPath('data.0.date_emprunt', '2026-06-10')
            ->assertJsonPath('data.0.date_retour_prevue', '2026-06-24')
            ->assertJsonPath('data.0.date_retour_effective', null)
            ->assertJsonPath('data.0.statut', 'en_cours')
            ->assertJsonPath('data.0.en_retard', false);
    }

    public function test_retards_renvoie_uniquement_les_non_rendus_dont_la_date_est_avant_aujourdhui(): void
    {
        Sanctum::actingAs($this->creerUser('bibliothecaire'));

        $livre = $this->creerLivre(5);
        $lecteur = $this->creerLecteur();

        $enRetard = $this->creerEmprunt($livre, $lecteur, '2026-05-01', '2026-06-14');
        $this->creerEmprunt($livre, $lecteur, '2026-06-01', '2026-06-15');
        $this->creerEmprunt($livre, $lecteur, '2026-05-01', '2026-06-10', '2026-06-12');
        $this->creerEmprunt($livre, $lecteur, '2026-06-10', '2026-06-25');

        $response = $this->getJson('/api/emprunts/retards');

        $response->assertOk()
            ->assertJsonCount(1, 'data')
            ->assertJsonPath('data.0.id', $enRetard->id)
            ->assertJsonPath('data.0.statut', 'en_retard')
            ->assertJsonPath('data.0.en_retard', true);
    }

    public function test_historique_d_un_lecteur(): void
    {
        Sanctum::actingAs($this->creerUser('bibliothecaire'));

        $livre = $this->creerLivre(5);
        $lecteur1 = $this->creerLecteur();
        $lecteur2 = $this->creerLecteur();

        $e1 = $this->creerEmprunt($livre, $lecteur1, '2026-05-01', '2026-05-15', '2026-05-14');
        $e2 = $this->creerEmprunt($livre, $lecteur1, '2026-06-01', '2026-06-15');
        $this->creerEmprunt($livre, $lecteur2, '2026-06-02', '2026-06-16');

        $response = $this->getJson('/api/lecteurs/'.$lecteur1->id.'/emprunts');

        $response->assertOk()
            ->assertJsonCount(2, 'data')
            ->assertJsonPath('data.0.id', $e2->id)
            ->assertJsonPath('data.1.id', $e1->id);

        $this->getJson('/api/lecteurs/99999/emprunts')->assertStatus(404);
    }

    public function test_creation_refusee_si_plus_d_exemplaire_disponible(): void
    {
        Sanctum::actingAs($this->creerUser('bibliothecaire'));

        $livre = $this->creerLivre(1);
        $this->creerEmprunt($livre, $this->creerLecteur(), '2026-06-01', '2026-06-20');
        $lecteur = $this->creerLecteur();

        $before = Emprunt::count();

        $this->postJson('/api/emprunts', [
            'livre_id' => $livre->id,
            'lecteur_id' => $lecteur->id,
        ])->assertStatus(409)->assertJsonPath('success', false);

        $this->assertSame($before, Emprunt::count());
    }

    public function test_creation_refusee_si_lecteur_en_retard(): void
    {
        Sanctum::actingAs($this->creerUser('bibliothecaire'));

        $livre = $this->creerLivre(2);
        $autreLivre = $this->creerLivre(2);
        $lecteur = $this->creerLecteur();
        $this->creerEmprunt($autreLivre, $lecteur, '2026-05-01', '2026-06-14');

        $this->postJson('/api/emprunts', [
            'livre_id' => $livre->id,
            'lecteur_id' => $lecteur->id,
        ])->assertStatus(409)->assertJsonPath('success', false);
    }

    public function test_creation_refusee_si_3_emprunts_en_cours(): void
    {
        Sanctum::actingAs($this->creerUser('bibliothecaire'));

        $lecteur = $this->creerLecteur();

        for ($i = 0; $i < 3; $i++) {
            $livre = $this->creerLivre(2);
            $this->creerEmprunt($livre, $lecteur, '2026-06-10', '2026-06-24');
        }

        $livre = $this->creerLivre(2);

        $this->postJson('/api/emprunts', [
            'livre_id' => $livre->id,
            'lecteur_id' => $lecteur->id,
        ])->assertStatus(409)->assertJsonPath('success', false);
    }

    public function test_creation_reussie_date_par_defaut_14_jours_et_date_emprunt_ignoree(): void
    {
        $bibliothecaire = $this->creerBibliothecaire();
        Sanctum::actingAs($this->creerUser('bibliothecaire', $bibliothecaire->email));

        $livre = $this->creerLivre(2);
        $lecteur = $this->creerLecteur();

        $response = $this->postJson('/api/emprunts', [
            'livre_id' => $livre->id,
            'lecteur_id' => $lecteur->id,
            'date_emprunt' => '2020-01-01',
            'bibliothecaire_id' => 999999,
        ]);

        $response->assertCreated()
            ->assertJsonPath('success', true)
            ->assertJsonPath('data.date_emprunt', '2026-06-15')
            ->assertJsonPath('data.date_retour_prevue', '2026-06-29')
            ->assertJsonPath('data.date_retour_effective', null)
            ->assertJsonPath('data.statut', 'en_cours')
            ->assertJsonPath('data.bibliothecaire_id', $bibliothecaire->id)
            ->assertJsonPath('data.livre.exemplaires_disponibles', 1);

        $emprunt = Emprunt::firstOrFail();
        $this->assertSame($livre->id, $emprunt->livre_id);
        $this->assertSame($lecteur->id, $emprunt->lecteur_id);
        $this->assertSame($bibliothecaire->id, $emprunt->bibliothecaire_id);
        $this->assertSame('2026-06-15', $emprunt->date_emprunt->toDateString());
        $this->assertSame('2026-06-29', $emprunt->date_retour_prevue->toDateString());
    }

    public function test_creation_avec_date_personnalisee_valide(): void
    {
        $bibliothecaire = $this->creerBibliothecaire();
        Sanctum::actingAs($this->creerUser('bibliothecaire', $bibliothecaire->email));

        $livre7 = $this->creerLivre(2);
        $lecteur7 = $this->creerLecteur();
        $this->postJson('/api/emprunts', [
            'livre_id' => $livre7->id,
            'lecteur_id' => $lecteur7->id,
            'date_retour_prevue' => '2026-06-22',
        ])->assertCreated()
            ->assertJsonPath('data.date_retour_prevue', '2026-06-22');

        $livre21 = $this->creerLivre(2);
        $lecteur21 = $this->creerLecteur();
        $this->postJson('/api/emprunts', [
            'livre_id' => $livre21->id,
            'lecteur_id' => $lecteur21->id,
            'date_retour_prevue' => '2026-07-06',
        ])->assertCreated()
            ->assertJsonPath('data.date_retour_prevue', '2026-07-06');

        $this->assertSame(2, Emprunt::count());
    }

    public function test_creation_refusee_si_date_retour_prevue_passee(): void
    {
        $bibliothecaire = $this->creerBibliothecaire();
        Sanctum::actingAs($this->creerUser('bibliothecaire', $bibliothecaire->email));

        $livre = $this->creerLivre(2);
        $lecteur = $this->creerLecteur();

        foreach (['2026-06-14', '2026-06-15'] as $date) {
            $this->postJson('/api/emprunts', [
                'livre_id' => $livre->id,
                'lecteur_id' => $lecteur->id,
                'date_retour_prevue' => $date,
            ])->assertStatus(422)->assertJsonValidationErrors('date_retour_prevue');
        }

        $this->assertSame(0, Emprunt::count());
    }

    public function test_creation_refusee_si_date_retour_prevue_au_dela_de_30_jours(): void
    {
        $bibliothecaire = $this->creerBibliothecaire();
        Sanctum::actingAs($this->creerUser('bibliothecaire', $bibliothecaire->email));

        $livre = $this->creerLivre(2);
        $lecteur = $this->creerLecteur();

        $this->postJson('/api/emprunts', [
            'livre_id' => $livre->id,
            'lecteur_id' => $lecteur->id,
            'date_retour_prevue' => '2026-07-16',
        ])->assertStatus(422)->assertJsonValidationErrors('date_retour_prevue');

        $this->assertSame(0, Emprunt::count());
    }

    public function test_seeder_bibliothecaire_est_idempotent(): void
    {
        $this->seed();
        $this->seed();

        $this->assertSame(1, User::where('email', 'sophie.bernard@bibliotheque.fr')->count());
        $this->assertSame(1, User::where('email', 'test@example.com')->count());
        $this->assertTrue(Bibliothecaire::where('email', 'sophie.bernard@bibliotheque.fr')->exists());

        $user = User::where('email', 'sophie.bernard@bibliotheque.fr')->firstOrFail();
        $this->assertSame('bibliothecaire', $user->role);
        $this->assertTrue(Hash::check('password123', $user->password));
    }

    public function test_authentification_du_bibliothecaire_seede(): void
    {
        $this->seed();

        $response = $this->postJson('/api/login', [
            'email' => 'sophie.bernard@bibliotheque.fr',
            'password' => 'password123',
        ]);

        $response->assertOk()
            ->assertJsonPath('success', true)
            ->assertJsonPath('data.user.role', 'bibliothecaire');

        $token = $response->json('data.token');
        $this->assertNotEmpty($token);

        $this->withHeader('Authorization', 'Bearer '.$token)
            ->getJson('/api/emprunts')
            ->assertOk();
    }

    public function test_lecteur_voit_son_propre_historique(): void
    {
        $lecteur = $this->creerLecteur();
        Sanctum::actingAs($this->creerUser('lecteur', $lecteur->email));

        $livre = $this->creerLivre(3);
        $emprunt = $this->creerEmprunt($livre, $lecteur, '2026-06-01', '2026-06-15');

        $this->getJson('/api/lecteurs/'.$lecteur->id.'/emprunts')
            ->assertOk()
            ->assertJsonPath('success', true)
            ->assertJsonCount(1, 'data')
            ->assertJsonPath('data.0.id', $emprunt->id);
    }

    public function test_lecteur_ne_voit_pas_l_historique_d_un_autre(): void
    {
        $lecteur = $this->creerLecteur();
        $autre = $this->creerLecteur();
        Sanctum::actingAs($this->creerUser('lecteur', $lecteur->email));

        $this->getJson('/api/lecteurs/'.$autre->id.'/emprunts')->assertStatus(403);
        $this->getJson('/api/lecteurs/99999/emprunts')->assertStatus(403);
    }

    public function test_creation_valide_echoue_tant_qu_aucun_lien_user_bibliothecaire_n_existe(): void
    {
        Sanctum::actingAs($this->creerUser('bibliothecaire'));

        $livre = $this->creerLivre(2);
        $lecteur = $this->creerLecteur();
        $before = Emprunt::count();

        $this->postJson('/api/emprunts', [
            'livre_id' => $livre->id,
            'lecteur_id' => $lecteur->id,
            'bibliothecaire_id' => 999999,
        ])->assertStatus(422)
            ->assertJsonPath('success', false)
            ->assertJsonPath('message', "Aucun bibliothécaire n'est associé à ce compte utilisateur.");

        $this->assertSame($before, Emprunt::count());
    }

    public function test_retour_enregistre_la_date_du_jour_et_refuse_un_second_retour(): void
    {
        Sanctum::actingAs($this->creerUser('bibliothecaire'));

        $livre = $this->creerLivre(2);
        $emprunt = $this->creerEmprunt($livre, $this->creerLecteur(), '2026-06-01', '2026-06-15');

        $this->postJson('/api/emprunts/'.$emprunt->id.'/retour')
            ->assertOk()
            ->assertJsonPath('data.date_retour_effective', '2026-06-15')
            ->assertJsonPath('data.statut', 'rendu')
            ->assertJsonPath('data.en_retard', false);

        $this->assertSame(
            '2026-06-15',
            Emprunt::findOrFail($emprunt->id)->date_retour->toDateString()
        );

        $this->postJson('/api/emprunts/'.$emprunt->id.'/retour')->assertStatus(409);
        $this->postJson('/api/emprunts/99999/retour')->assertStatus(404);
    }
}
