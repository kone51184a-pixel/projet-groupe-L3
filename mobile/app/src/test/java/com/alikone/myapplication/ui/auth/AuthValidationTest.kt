package com.alikone.myapplication.ui.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun `login refuse un email vide et un mot de passe vide`() {
        val result = AuthValidation.validateLogin("", "")
        assertFalse(result.isValid)
        assertEquals("L'adresse e-mail est obligatoire.", result.emailError)
        assertEquals("Le mot de passe est obligatoire.", result.passwordError)
    }

    @Test
    fun `login refuse un email invalide`() {
        val result = AuthValidation.validateLogin("ali.example.com", "secret123")
        assertFalse(result.isValid)
        assertEquals("Adresse e-mail invalide.", result.emailError)
        assertNull(result.passwordError)
    }

    @Test
    fun `login accepte des identifiants valides`() {
        val result = AuthValidation.validateLogin("ali@example.com", "secret123")
        assertTrue(result.isValid)
    }

    @Test
    fun `inscription verifie longueur et confirmation du mot de passe`() {
        val court = AuthValidation.validateRegister(
            name = "Ali",
            email = "ali@example.com",
            password = "1234567",
            confirmation = "1234567",
            role = "lecteur",
        )
        assertFalse(court.isValid)
        assertEquals("Le mot de passe doit contenir au moins 8 caractères.", court.passwordError)

        val different = AuthValidation.validateRegister(
            name = "Ali",
            email = "ali@example.com",
            password = "12345678",
            confirmation = "87654321",
            role = "lecteur",
        )
        assertFalse(different.isValid)
        assertEquals("Les mots de passe ne correspondent pas.", different.confirmationError)
    }

    @Test
    fun `inscription refuse un role inconnu`() {
        val result = AuthValidation.validateRegister(
            name = "Ali",
            email = "ali@example.com",
            password = "12345678",
            confirmation = "12345678",
            role = "admin",
        )
        assertFalse(result.isValid)
        assertEquals("Rôle invalide.", result.roleError)
    }

    @Test
    fun `inscription valide avec le role bibliothecaire`() {
        val result = AuthValidation.validateRegister(
            name = "Ali Koné",
            email = "ali@example.com",
            password = "12345678",
            confirmation = "12345678",
            role = "bibliothecaire",
        )
        assertTrue(result.isValid)
    }
}
