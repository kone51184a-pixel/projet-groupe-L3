package com.alikone.myapplication.ui.catalogue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
fun CatalogueScreen(
    viewModel: CatalogueViewModel,
    currentUser: UserSession?,
    onLivreClick: (Long) -> Unit,
    onLogout: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Catalogue",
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
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualiser le catalogue")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Se déconnecter")
                    }
                },
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = { Text("Rechercher par titre ou auteur") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = viewModel::clearQuery) {
                            Icon(Icons.Filled.Close, contentDescription = "Effacer la recherche")
                        }
                    }
                },
            )

            when (val state = uiState) {
                UiState.Loading -> LoadingState(
                    modifier = Modifier.weight(1f),
                    message = "Chargement du catalogue...",
                )

                is UiState.Error -> ErrorState(
                    message = state.message,
                    onRetry = viewModel::refresh,
                    modifier = Modifier.weight(1f),
                    title = "Catalogue indisponible",
                )

                is UiState.Success -> {
                    val livres = state.data
                    val livresFiltres = remember(livres, query) { filtrerLivres(livres, query) }
                    when {
                        livres.isEmpty() -> EmptyState(
                            title = "Aucun livre",
                            message = "Le catalogue ne contient encore aucun ouvrage.",
                            modifier = Modifier.weight(1f),
                            actionLabel = "Actualiser",
                            onAction = viewModel::refresh,
                        )

                        livresFiltres.isEmpty() -> EmptyState(
                            title = "Aucun résultat",
                            message = "Aucun livre ne correspond à « ${query.trim()} ». " +
                                "Essayez un autre titre ou auteur.",
                            modifier = Modifier.weight(1f),
                            actionLabel = "Effacer la recherche",
                            onAction = viewModel::clearQuery,
                        )

                        else -> LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 16.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item(key = "entete") {
                                Text(
                                    text = if (query.isBlank()) {
                                        "${livresFiltres.size} livre(s) dans le catalogue"
                                    } else {
                                        "${livresFiltres.size} résultat(s) pour « ${query.trim()} »"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            items(items = livresFiltres, key = { it.id }) { livre ->
                                BookCard(
                                    livre = livre,
                                    onClick = { onLivreClick(livre.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
