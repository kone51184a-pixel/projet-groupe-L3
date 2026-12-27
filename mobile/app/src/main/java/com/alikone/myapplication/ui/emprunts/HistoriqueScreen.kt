package com.alikone.myapplication.ui.emprunts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alikone.myapplication.ui.commun.EtatEcran

private enum class Filtre(val libelle: String) { TOUS("Tous"), EN_COURS("En cours"), RENDUS("Rendus") }

/** Historique de tous les emprunts, avec un filtre. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoriqueScreen(
    onRetour: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    vm: EmpruntsViewModel = viewModel(),
) {
    val etat by vm.etat.collectAsState()
    var filtre by remember { mutableStateOf(Filtre.TOUS) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = { BarreEcran("Historique des emprunts", onRetour) },
        bottomBar = bottomBar
    ) { padding ->
        Box(Modifier.padding(padding)) {
            EtatEcran(etat, onReessayer = vm::charger) { tous ->
                val liste = when (filtre) {
                    Filtre.TOUS -> tous
                    Filtre.EN_COURS -> tous.filter { !it.estRendu }
                    Filtre.RENDUS -> tous.filter { it.estRendu }
                }
                Column {
                    BandeauDonneesTest()
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Filtre.entries.forEach { f ->
                            FilterChip(selected = filtre == f, onClick = { filtre = f }, label = { Text(f.libelle) })
                        }
                    }
                    Text("${liste.size} emprunt(s)", Modifier.padding(horizontal = 16.dp))
                    if (liste.isEmpty()) ListeVide("Aucun emprunt")
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(liste, key = { it.id }) { e -> CarteEmprunt(e) }
                    }
                }
            }
        }
    }
}
