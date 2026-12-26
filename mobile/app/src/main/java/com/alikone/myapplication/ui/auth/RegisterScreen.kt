package com.alikone.myapplication.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alikone.myapplication.ui.common.ErrorBanner
import com.alikone.myapplication.ui.common.PasswordField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onRegisterSuccess()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Inscription") },
                navigationIcon = {
                    IconButton(onClick = onNavigateToLogin, enabled = !state.isLoading) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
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
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AuthHeader(
                    title = "Créer un compte",
                    subtitle = "Renseignez vos informations pour rejoindre la bibliothèque.",
                )
                Spacer(Modifier.height(24.dp))

                state.errorMessage?.let { message ->
                    ErrorBanner(message = message)
                    Spacer(Modifier.height(16.dp))
                }

                OutlinedTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading,
                    singleLine = true,
                    label = { Text("Nom complet") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    isError = state.nameError != null,
                    supportingText = state.nameError?.let { message ->
                        { Text(message) }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                Spacer(Modifier.height(12.dp))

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
                    label = "Mot de passe (8 caractères minimum)",
                    error = state.passwordError,
                    enabled = !state.isLoading,
                    imeAction = ImeAction.Next,
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                )
                Spacer(Modifier.height(12.dp))

                PasswordField(
                    value = state.confirmation,
                    onValueChange = viewModel::onConfirmationChange,
                    label = "Confirmer le mot de passe",
                    error = state.confirmationError,
                    enabled = !state.isLoading,
                    imeAction = ImeAction.Done,
                    onImeAction = viewModel::submit,
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                )
                Spacer(Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Rôle",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FilterChip(
                            selected = state.role == "lecteur",
                            onClick = { viewModel.onRoleChange("lecteur") },
                            label = { Text("Lecteur") },
                            enabled = !state.isLoading,
                        )
                        FilterChip(
                            selected = state.role == "bibliothecaire",
                            onClick = { viewModel.onRoleChange("bibliothecaire") },
                            label = { Text("Bibliothécaire") },
                            enabled = !state.isLoading,
                        )
                    }
                    state.roleError?.let { message ->
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))

                AuthSubmitButton(
                    text = "S'inscrire",
                    loadingText = "Inscription...",
                    isLoading = state.isLoading,
                    onClick = viewModel::submit,
                )
                Spacer(Modifier.height(12.dp))

                TextButton(
                    onClick = onNavigateToLogin,
                    enabled = !state.isLoading,
                ) {
                    Text("Déjà un compte ? Se connecter")
                }
            }
        }
    }
}
