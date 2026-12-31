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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alikone.myapplication.ui.commun.Dates
import com.alikone.myapplication.ui.commun.EtatEcran

/** Suivi des retards : resume en haut, puis les emprunts en retard (le plus en retard d'abord). */
@Composable
fun RetardsScreen(
    onRetour: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    vm: EmpruntsViewModel = viewModel(),
) {
    val etat by vm.etat.collectAsState()
    val message by vm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); vm.messageVu() } }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = { BarreEcran("Retards", onRetour) },
        bottomBar = bottomBar,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            EtatEcran(etat, onReessayer = vm::charger) { tous ->
                val retards = tous.filter { it.estEnRetard }.sortedByDescending { Dates.joursDeRetard(it.dateRetourPrevue) }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { BandeauDonneesTest() }
                    item {
                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (retards.isEmpty()) MaterialTheme.colorScheme.secondaryContainer
                                                 else MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(Modifier.padding(20.dp)) {
                                Text("${retards.size}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                                Text(if (retards.size > 1) "livres en retard" else "livre en retard")
                                if (retards.isNotEmpty()) {
                                    val max = retards.maxOf { Dates.joursDeRetard(it.dateRetourPrevue) }
                                    Text("Plus long retard : $max jour(s)", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    if (retards.isEmpty()) item { ListeVide("Aucun retard, tout est à jour") }
                    items(retards, key = { it.id }) { e -> CarteEmprunt(e, onRetourLivre = { vm.retourner(e) }) }
                }
            }
        }
    }
}
