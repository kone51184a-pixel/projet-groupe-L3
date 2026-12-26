<?php

namespace Tests\Feature;

use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class RegisterRoleTest extends TestCase
{
    use RefreshDatabase;

    public function test_inscription_avec_role_bibliothecaire_cree_un_lecteur(): void
    {
        $response = $this->postJson('/api/register', [
            'name'                  => 'Intrus',
            'email'                 => 'intrus@example.com',
            'password'              => 'password123',
            'password_confirmation' => 'password123',
            'role'                  => 'bibliothecaire',
        ]);

        $response->assertCreated();
        $response->assertJsonPath('data.user.role', 'lecteur');

        $this->assertDatabaseHas('users', [
            'email' => 'intrus@example.com',
            'role'  => 'lecteur',
        ]);
    }
}
