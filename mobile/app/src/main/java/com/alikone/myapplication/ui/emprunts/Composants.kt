package com.alikone.myapplication.ui.emprunts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alikone.myapplication.data.model.Emprunt
import com.alikone.myapplication.data.remote.Config
import com.alikone.myapplication.ui.commun.Dates

private val Vert = Color(0xFF2E7D32)
private val Orange = Color(0xFFB26A00)

/** Bandeau affiche uniquement quand les emprunts utilisent les donnees de test. */
@Composable
fun BandeauDonneesTest(modifier: Modifier = Modifier) {
    if (!Config.DONNEES_DE_TEST) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Text(
            text = "Mode démonstration : emprunts fictifs (API M4 non branchée).",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

/** Barre du haut avec un bouton retour (sans dependance d'icones). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarreEcran(titre: String, onRetour: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text(titre, fontWeight = FontWeight.SemiBold) },
        navigationIcon = { TextButton(onClick = onRetour) { Text("←", style = MaterialTheme.typography.titleLarge) } }
    )
}

/** Petite etiquette d'etat : En cours / En retard / Rendu. */
@Composable
fun EtiquetteStatut(e: Emprunt) {
    val (texte, couleur) = when {
        e.estRendu -> "Rendu" to Vert
        e.estEnRetard -> "En retard" to MaterialTheme.colorScheme.error
        else -> "En cours" to Orange
    }
    AssistChip(
        onClick = {},
        label = { Text(texte) },
        colors = AssistChipDefaults.assistChipColors(labelColor = couleur)
    )
}

/** Carte d'un emprunt, avec le bouton "Retour du livre" si on le demande. */
@Composable
fun CarteEmprunt(e: Emprunt, onRetourLivre: (() -> Unit)? = null) {
    val retard = Dates.joursDeRetard(e.dateRetourPrevue)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = if (e.estEnRetard) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                 else CardDefaults.cardColors()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(e.livre?.titre ?: "Livre inconnu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(e.livre?.auteur ?: "", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.width(8.dp))
                EtiquetteStatut(e)
            }
            Text("Lecteur : ${listOfNotNull(e.lecteur?.prenom, e.lecteur?.nom).joinToString(" ").ifBlank { "—" }}")
            Text("Emprunté le ${Dates.lisible(e.dateEmprunt)} · retour prévu le ${Dates.lisible(e.dateRetourPrevue)}",
                style = MaterialTheme.typography.bodySmall)
            if (e.estRendu) {
                Text("Rendu le ${Dates.lisible(e.dateRetourEffective)}", style = MaterialTheme.typography.bodySmall, color = Vert)
            } else if (retard > 0) {
                Text("$retard jour(s) de retard", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }
            if (onRetourLivre != null && !e.estRendu) {
                OutlinedButton(onClick = onRetourLivre, modifier = Modifier.padding(top = 4.dp)) { Text("Retour du livre") }
            }
        }
    }
}

/** Message centre quand une liste est vide. */
@Composable
fun ListeVide(texte: String) {
    Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(texte, style = MaterialTheme.typography.bodyLarge)
    }
}
