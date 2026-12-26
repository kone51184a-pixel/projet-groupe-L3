package com.alikone.myapplication.ui.commun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Affiche le bon contenu selon l'etat : chargement, erreur (avec Reessayer) ou donnees. */
@Composable
fun <T> EtatEcran(
    etat: UiState<T>,
    onReessayer: () -> Unit,
    contenu: @Composable (T) -> Unit
) {
    when (etat) {
        is UiState.Chargement -> Centre { CircularProgressIndicator() }
        is UiState.Erreur -> Centre {
            Text(etat.message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onReessayer) { Text("Réessayer") }
        }
        is UiState.Succes -> contenu(etat.donnees)
    }
}

@Composable
fun Centre(contenu: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) { contenu() }
}

/** Ecran provisoire : chaque membre remplace le sien par son vrai ecran. */
@Composable
fun EcranAFaire(titre: String, responsable: String) {
    Centre {
        Text(titre, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("Écran à faire par $responsable", style = MaterialTheme.typography.bodyMedium)
    }
}
