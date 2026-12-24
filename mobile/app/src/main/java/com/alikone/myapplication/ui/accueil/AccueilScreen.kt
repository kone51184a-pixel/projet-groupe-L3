package com.alikone.myapplication.ui.accueil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alikone.myapplication.ui.navigation.Routes

/** Accueil apres connexion : acces aux differentes parties de l'application. */
@Composable
fun AccueilScreen(nom: String?, onOuvrir: (String) -> Unit, onDeconnexion: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Bonjour ${nom ?: ""}", style = MaterialTheme.typography.headlineSmall)
        Text("Que voulez-vous faire ?", style = MaterialTheme.typography.bodyLarge)
        listOf(
            "Catalogue des livres" to Routes.CATALOGUE,
            "Lecteurs" to Routes.LECTEURS,
            "Emprunts" to Routes.EMPRUNTS,
            "Historique" to Routes.HISTORIQUE,
            "Retards" to Routes.RETARDS
        ).forEach { (titre, route) ->
            Button(onClick = { onOuvrir(route) }, modifier = Modifier.fillMaxWidth()) { Text(titre) }
        }
        OutlinedButton(onClick = onDeconnexion, modifier = Modifier.fillMaxWidth()) { Text("Se déconnecter") }
    }
}
