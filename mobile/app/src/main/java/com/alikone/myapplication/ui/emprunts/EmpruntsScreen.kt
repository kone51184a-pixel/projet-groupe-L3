package com.alikone.myapplication.ui.emprunts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alikone.myapplication.data.model.Lecteur
import com.alikone.myapplication.data.model.Livre
import com.alikone.myapplication.ui.commun.EtatEcran

/** Ecran "Emprunts en cours" : liste, recherche, retour d'un livre et nouvel emprunt. */
@Composable
fun EmpruntsScreen(
    onRetour: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    vm: EmpruntsViewModel = viewModel(),
) {
    val etat by vm.etat.collectAsState()
    val message by vm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var recherche by remember { mutableStateOf("") }
    var afficherNouveau by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        message?.let { snackbar.showSnackbar(it); vm.messageVu() }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = { BarreEcran("Emprunts en cours", onRetour) },
        bottomBar = bottomBar,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { vm.chargerChoix(); afficherNouveau = true }) { Text("+  Nouvel emprunt") }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            EtatEcran(etat, onReessayer = vm::charger) { tous ->
                val enCours = tous.filter { !it.estRendu }.filter {
                    recherche.isBlank() ||
                        (it.livre?.titre ?: "").contains(recherche, ignoreCase = true) ||
                        listOfNotNull(it.lecteur?.nom, it.lecteur?.prenom).joinToString(" ").contains(recherche, ignoreCase = true)
                }
                Column {
                    BandeauDonneesTest()
                    OutlinedTextField(
                        value = recherche, onValueChange = { recherche = it },
                        label = { Text("Rechercher un livre ou un lecteur") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    if (enCours.isEmpty()) ListeVide("Aucun emprunt en cours")
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(enCours, key = { it.id }) { e -> CarteEmprunt(e, onRetourLivre = { vm.retourner(e) }) }
                    }
                }
            }
        }
    }

    if (afficherNouveau) {
        val livres by vm.livres.collectAsState()
        val lecteurs by vm.lecteurs.collectAsState()
        FenetreNouvelEmprunt(
            livres = livres.filter { (it.exemplairesDisponibles ?: 1) > 0 },
            lecteurs = lecteurs,
            onAnnuler = { afficherNouveau = false },
            onValider = { livre, lecteur, jours -> vm.nouvelEmprunt(livre, lecteur, jours); afficherNouveau = false }
        )
    }
}

/** Fenetre pour enregistrer un emprunt : choix du livre, du lecteur et de la duree. */
@Composable
private fun FenetreNouvelEmprunt(
    livres: List<Livre>,
    lecteurs: List<Lecteur>,
    onAnnuler: () -> Unit,
    onValider: (Livre, Lecteur, Int) -> Unit
) {
    var livre by remember { mutableStateOf<Livre?>(null) }
    var lecteur by remember { mutableStateOf<Lecteur?>(null) }
    var jours by remember { mutableStateOf(14) }

    AlertDialog(
        onDismissRequest = onAnnuler,
        title = { Text("Nouvel emprunt") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Choix("Livre (disponibles)", livre?.titre, livres.map { it.titre }) { livre = livres[it] }
                Choix("Lecteur", lecteur?.let { "${it.prenom ?: ""} ${it.nom}".trim() },
                    lecteurs.map { "${it.prenom ?: ""} ${it.nom}".trim() }) { lecteur = lecteurs[it] }
                Choix("Durée", "$jours jours", listOf("7 jours", "14 jours", "21 jours")) { jours = listOf(7, 14, 21)[it] }
            }
        },
        confirmButton = {
            TextButton(onClick = { onValider(livre!!, lecteur!!, jours) }, enabled = livre != null && lecteur != null) {
                Text("Enregistrer")
            }
        },
        dismissButton = { TextButton(onClick = onAnnuler) { Text("Annuler") } }
    )
}

/** Bouton qui ouvre une petite liste deroulante. */
@Composable
private fun Choix(titre: String, valeur: String?, options: List<String>, onChoix: (Int) -> Unit) {
    var ouvert by remember { mutableStateOf(false) }
    Column {
        Text(titre, style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(onClick = { ouvert = true }, modifier = Modifier.fillMaxWidth()) {
                Text(valeur ?: "Choisir…")
            }
            DropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }) {
                if (options.isEmpty()) DropdownMenuItem(text = { Text("Chargement…") }, onClick = { ouvert = false })
                options.forEachIndexed { i, o ->
                    DropdownMenuItem(text = { Text(o) }, onClick = { onChoix(i); ouvert = false })
                }
            }
        }
    }
}
