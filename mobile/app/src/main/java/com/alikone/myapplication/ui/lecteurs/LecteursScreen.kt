package com.alikone.myapplication.ui.lecteurs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alikone.myapplication.data.UserSession
import com.alikone.myapplication.ui.common.EmptyState
import com.alikone.myapplication.ui.common.ErrorState
import com.alikone.myapplication.ui.common.LoadingState
import com.alikone.myapplication.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LecteursScreen(
    viewModel: LecteursViewModel,
    currentUser: UserSession?,
    onLecteurClick: (Long) -> Unit,
    onLogout: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Lecteurs",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        if (currentUser != null) {
                            Text(
                                text = "${currentUser.name} · ${currentUser.roleLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualiser la liste des lecteurs")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Se déconnecter")
                    }
                },
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        when (val state = uiState) {
            UiState.Loading -> LoadingState(
                modifier = Modifier.padding(innerPadding),
                message = "Chargement des lecteurs...",
            )

            is UiState.Error -> ErrorState(
                message = state.message,
                onRetry = viewModel::refresh,
                modifier = Modifier.padding(innerPadding),
                title = "Lecteurs indisponibles",
            )

            is UiState.Success -> {
                val lecteurs = state.data
                if (lecteurs.isEmpty()) {
                    EmptyState(
                        title = "Aucun lecteur",
                        message = "Aucun lecteur n'est encore enregistré.",
                        modifier = Modifier.padding(innerPadding),
                        actionLabel = "Actualiser",
                        onAction = viewModel::refresh,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(key = "entete") {
                            Text(
                                text = "${lecteurs.size} lecteur(s) enregistré(s)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        items(items = lecteurs, key = { it.id }) { lecteur ->
                            LecteurCard(
                                lecteur = lecteur,
                                onClick = { onLecteurClick(lecteur.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}
