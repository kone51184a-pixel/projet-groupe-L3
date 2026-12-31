package com.alikone.myapplication.ui.auth

import com.alikone.myapplication.data.ApiResult
import com.alikone.myapplication.data.AuthPayload
import com.alikone.myapplication.data.Lecteur
import com.alikone.myapplication.data.LibraryRepository
import com.alikone.myapplication.data.Livre
import com.alikone.myapplication.data.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login invalide ne sollicite pas le repository`() = runTest(dispatcher) {
        val repository = FakeRepository()
        val viewModel = LoginViewModel(repository)

        viewModel.onEmailChange("pas-un-email")
        viewModel.onPasswordChange("")
        viewModel.submit()
        advanceUntilIdle()

        assertEquals(0, repository.loginCalls)
        assertFalse(viewModel.uiState.value.isSuccess)
        assertEquals("Adresse e-mail invalide.", viewModel.uiState.value.emailError)
    }

    @Test
    fun `login reussi passe en etat de succes`() = runTest(dispatcher) {
        val repository = FakeRepository()
        val viewModel = LoginViewModel(repository)

        viewModel.onEmailChange("ali@example.com")
        viewModel.onPasswordChange("secret123")
        viewModel.submit()
        advanceUntilIdle()

        assertEquals(1, repository.loginCalls)
        assertTrue(viewModel.uiState.value.isSuccess)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `login en erreur affiche le message du serveur`() = runTest(dispatcher) {
        val repository = FakeRepository(
            loginResult = ApiResult.Error("Email ou mot de passe incorrect"),
        )
        val viewModel = LoginViewModel(repository)

        viewModel.onEmailChange("ali@example.com")
        viewModel.onPasswordChange("mauvais")
        viewModel.submit()
        advanceUntilIdle()

        assertEquals("Email ou mot de passe incorrect", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun `inscription envoie les donnees et passe en succes`() = runTest(dispatcher) {
        val repository = FakeRepository()
        val viewModel = RegisterViewModel(repository)

        viewModel.onNameChange("Ali Koné")
        viewModel.onEmailChange("ali@example.com")
        viewModel.onPasswordChange("12345678")
        viewModel.onConfirmationChange("12345678")
        viewModel.onRoleChange("bibliothecaire")
        viewModel.submit()
        advanceUntilIdle()

        assertEquals(1, repository.registerCalls)
        assertEquals("bibliothecaire", repository.lastRole)
        assertTrue(viewModel.uiState.value.isSuccess)
    }

    private class FakeRepository(
        private val loginResult: ApiResult<AuthPayload> = ApiResult.Success(
            AuthPayload(
                user = UserSession(1, "Ali", "ali@example.com", "lecteur"),
                token = "token",
            )
        ),
    ) : LibraryRepository {
        var loginCalls = 0
        var registerCalls = 0
        var lastRole: String? = null

        override suspend fun login(email: String, password: String): ApiResult<AuthPayload> {
            loginCalls++
            return loginResult
        }

        override suspend fun register(
            name: String,
            email: String,
            password: String,
            passwordConfirmation: String,
            role: String,
        ): ApiResult<AuthPayload> {
            registerCalls++
            lastRole = role
            return loginResult
        }

        override suspend fun logout() = Unit
        override suspend fun getLivres(): ApiResult<List<Livre>> = ApiResult.Error("non utilise")
        override suspend fun getLivre(id: Long): ApiResult<Livre> = ApiResult.Error("non utilise")
        override suspend fun getLecteurs(): ApiResult<List<Lecteur>> = ApiResult.Error("non utilise")
        override suspend fun getLecteur(id: Long): ApiResult<Lecteur> = ApiResult.Error("non utilise")
    }
}
