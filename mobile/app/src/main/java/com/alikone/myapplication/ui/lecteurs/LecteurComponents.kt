package com.alikone.myapplication.ui.lecteurs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alikone.myapplication.data.Lecteur
import com.alikone.myapplication.ui.common.InitialsAvatar
import com.alikone.myapplication.ui.common.Pill
import com.alikone.myapplication.ui.common.normaliserRecherche

@Composable
fun StatutBadge(statut: String?, modifier: Modifier = Modifier) {
    if (statut.isNullOrBlank()) return
    val normalise = normaliserRecherche(statut)
    val container = when {
        normalise == "actif" || normalise == "active" -> MaterialTheme.colorScheme.tertiaryContainer
        normalise.contains("inactif") || normalise.contains("suspend") ||
            normalise.contains("bloqu") -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val content = when {
        normalise == "actif" || normalise == "active" -> MaterialTheme.colorScheme.onTertiaryContainer
        normalise.contains("inactif") || normalise.contains("suspend") ||
            normalise.contains("bloqu") -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    Pill(
        text = statut,
        containerColor = container,
        contentColor = content,
        modifier = modifier,
    )
}

@Composable
fun LecteurCard(
    lecteur: Lecteur,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InitialsAvatar(texte = lecteur.nomComplet)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lecteur.nomComplet,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    StatutBadge(lecteur.statut)
                }
                if (!lecteur.email.isNullOrBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = lecteur.email.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val details = listOfNotNull(
                    lecteur.telephone,
                    lecteur.numeroCarte?.let { "Carte $it" },
                ).joinToString(" · ")
                if (details.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = details,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
