package com.alikone.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.alikone.myapplication.ui.accueil.AccueilScreen
import com.alikone.myapplication.ui.auth.AuthViewModel
import com.alikone.myapplication.ui.auth.EcranTestConnexion
import com.alikone.myapplication.ui.commun.EcranAFaire
import com.alikone.myapplication.ui.emprunts.EmpruntsScreen
import com.alikone.myapplication.ui.emprunts.HistoriqueScreen
import com.alikone.myapplication.ui.emprunts.RetardsScreen

/**
 * Plan de navigation de toute l'application.
 * Pour brancher votre ecran : remplacez EcranAFaire(...) par votre composable.
 */
@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val authVm: AuthViewModel = viewModel()
    val etat by authVm.etat.collectAsState()

    // Connecte -> Accueil ; deconnecte -> Connexion (la pile d'ecrans est videe)
    LaunchedEffect(etat.connecte) {
        val cible = if (etat.connecte) Routes.ACCUEIL else Routes.CONNEXION
        if (navController.currentDestination?.route != cible) {
            navController.navigate(cible) { popUpTo(0) { inclusive = true } }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (etat.connecte) Routes.ACCUEIL else Routes.CONNEXION
    ) {
        composable(Routes.CONNEXION) {
            // TODO M5 : remplacer par le vrai ecran de connexion
            EcranTestConnexion(authVm, onVersInscription = { navController.navigate(Routes.INSCRIPTION) })
        }
        composable(Routes.INSCRIPTION) { EcranAFaire("Inscription", "M5") }

        composable(Routes.ACCUEIL) {
            AccueilScreen(
                nom = authVm.nomUtilisateur,
                onOuvrir = { navController.navigate(it) },
                onDeconnexion = { authVm.logout() }
            )
        }

        composable(Routes.CATALOGUE) { EcranAFaire("Catalogue", "M5") }
        composable(
            Routes.DETAIL_LIVRE,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { EcranAFaire("Détail du livre", "M5") }
        composable(Routes.LECTEURS) { EcranAFaire("Lecteurs", "M5") }

        // Ecrans M1 : Emprunts en cours, Historique et Retards
        composable(Routes.EMPRUNTS) { EmpruntsScreen(onRetour = { navController.popBackStack() }) }
        composable(Routes.HISTORIQUE) { HistoriqueScreen(onRetour = { navController.popBackStack() }) }
        composable(Routes.RETARDS) { RetardsScreen(onRetour = { navController.popBackStack() }) }
    }
}
