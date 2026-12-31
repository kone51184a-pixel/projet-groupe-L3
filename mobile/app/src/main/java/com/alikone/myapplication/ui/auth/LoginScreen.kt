package com.alikone.myapplication.ui.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alikone.myapplication.ui.common.ErrorBanner
import com.alikone.myapplication.ui.common.PasswordField

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onLoginSuccess()
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AuthHeader(
                    title = "Bibliothèque",
                    subtitle = "Connectez-vous pour accéder au catalogue et aux lecteurs.",
                )
                Spacer(Modifier.height(28.dp))

                state.errorMessage?.let { message ->
                    ErrorBanner(message = message)
                    Spacer(Modifier.height(16.dp))
                }

                OutlinedTextField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading,
                    singleLine = true,
                    label = { Text("Adresse e-mail") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    isError = state.emailError != null,
                    supportingText = state.emailError?.let { message ->
                        { Text(message) }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )
                Spacer(Modifier.height(12.dp))

                PasswordField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = "Mot de passe",
                    error = state.passwordError,
                    enabled = !state.isLoading,
                    imeAction = ImeAction.Done,
                    onImeAction = viewModel::submit,
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                )
                Spacer(Modifier.height(24.dp))

                AuthSubmitButton(
                    text = "Se connecter",
                    loadingText = "Connexion...",
                    isLoading = state.isLoading,
                    onClick = viewModel::submit,
                )
                Spacer(Modifier.height(12.dp))

                TextButton(
                    onClick = onNavigateToRegister,
                    enabled = !state.isLoading,
                ) {
                    Text("Pas encore de compte ? Créer un compte")
                }
            }
        }
    }
}
