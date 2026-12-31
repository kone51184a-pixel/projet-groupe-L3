package com.alikone.myapplication.ui.catalogue

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alikone.myapplication.data.Livre
import com.alikone.myapplication.ui.common.BookCoverPlaceholder
import com.alikone.myapplication.ui.common.ErrorState
import com.alikone.myapplication.ui.common.InfoRow
import com.alikone.myapplication.ui.common.LoadingState
import com.alikone.myapplication.ui.common.Pill
import com.alikone.myapplication.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    viewModel: BookDetailViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Détail du livre") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        when (val state = uiState) {
            UiState.Loading -> LoadingState(
                modifier = Modifier.padding(innerPadding),
                message = "Chargement du livre...",
            )

            is UiState.Error -> ErrorState(
                message = state.message,
                onRetry = viewModel::retry,
                modifier = Modifier.padding(innerPadding),
                title = "Livre indisponible",
            )

            is UiState.Success -> BookDetailContent(
                livre = state.data,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun BookDetailContent(
    livre: Livre,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            BookCoverPlaceholder(
                titre = livre.titre,
                modifier = Modifier.width(96.dp).height(132.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = livre.titre,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = livre.auteur,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Pill(
                    text = livre.categorie,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.height(8.dp))
                AvailabilityBadge(livre)
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Informations",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                InfoRow(label = "ISBN", value = livre.isbn)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(label = "Éditeur", value = livre.editeur)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(label = "Année de publication", value = livre.anneePublication)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(label = "Catégorie", value = livre.categorie)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(label = "Langue", value = livre.langue)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(label = "Exemplaires", value = exemplairesLabel(livre))
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Description",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            val description = livre.description?.takeIf { it.isNotBlank() }
            Text(
                text = description ?: "Aucune description disponible pour ce livre.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = if (description != null) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun exemplairesLabel(livre: Livre): String? {
    val disponibles = livre.exemplairesDisponibles
    val total = livre.nombreExemplaires
    return when {
        disponibles != null && total != null -> "$disponibles disponible(s) sur $total exemplaire(s)"
        total != null -> "$total exemplaire(s)"
        disponibles != null -> "$disponibles disponible(s)"
        else -> null
    }
}
