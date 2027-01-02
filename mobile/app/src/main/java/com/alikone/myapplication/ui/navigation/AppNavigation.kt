package com.alikone.myapplication.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.alikone.myapplication.AppContainer
import com.alikone.myapplication.ui.auth.LoginScreen
import com.alikone.myapplication.ui.auth.LoginViewModel
import com.alikone.myapplication.ui.auth.RegisterScreen
import com.alikone.myapplication.ui.auth.RegisterViewModel
import com.alikone.myapplication.ui.catalogue.BookDetailScreen
import com.alikone.myapplication.ui.catalogue.BookDetailViewModel
import com.alikone.myapplication.ui.catalogue.CatalogueScreen
import com.alikone.myapplication.ui.catalogue.CatalogueViewModel
import com.alikone.myapplication.ui.emprunts.EmpruntsScreen
import com.alikone.myapplication.ui.emprunts.HistoriqueScreen
import com.alikone.myapplication.ui.emprunts.RetardsScreen
import com.alikone.myapplication.ui.lecteurs.LecteurDetailScreen
import com.alikone.myapplication.ui.lecteurs.LecteurDetailViewModel
import com.alikone.myapplication.ui.lecteurs.LecteursScreen
import com.alikone.myapplication.ui.lecteurs.LecteursViewModel
import kotlinx.coroutines.launch

@Composable
fun LibraryApp(container: AppContainer) {
    val navController = rememberNavController()
    val startDestination = remember {
        if (container.isLoggedIn) Routes.CATALOGUE else Routes.LOGIN
    }
    val scope = rememberCoroutineScope()

    val onLogout: () -> Unit = {
        scope.launch {
            container.repository.logout()
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.CATALOGUE) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Lecture, emprunts et historique sont reserves aux bibliothecaires par l'API.
    fun roleCourant(): String = container.currentUser?.role.orEmpty()

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.LOGIN) {
            val viewModel: LoginViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { LoginViewModel(container.repository) }
                }
            )
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.CATALOGUE) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
            )
        }

        composable(Routes.REGISTER) {
            val viewModel: RegisterViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { RegisterViewModel(container.repository) }
                }
            )
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.CATALOGUE) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = { navController.popBackStack() },
            )
        }

        composable(Routes.CATALOGUE) {
            val viewModel: CatalogueViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { CatalogueViewModel(container.repository) }
                }
            )
            CatalogueScreen(
                viewModel = viewModel,
                currentUser = container.currentUser,
                onLivreClick = { id -> navController.navigate(Routes.livreDetail(id)) },
                onLogout = onLogout,
                bottomBar = {
                    LibraryBottomBar(
                        currentRoute = Routes.CATALOGUE,
                        onNavigate = navigateToTab,
                        role = roleCourant(),
                    )
                },
            )
        }

        composable(Routes.LECTEURS) {
            val viewModel: LecteursViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { LecteursViewModel(container.repository) }
                }
            )
            LecteursScreen(
                viewModel = viewModel,
                currentUser = container.currentUser,
                onLecteurClick = { id -> navController.navigate(Routes.lecteurDetail(id)) },
                onLogout = onLogout,
                bottomBar = {
                    LibraryBottomBar(
                        currentRoute = Routes.LECTEURS,
                        onNavigate = navigateToTab,
                        role = roleCourant(),
                    )
                },
            )
        }

        composable(Routes.EMPRUNTS) {
            EmpruntsScreen(
                onRetour = { navController.popBackStack() },
                bottomBar = {
                    LibraryBottomBar(
                        currentRoute = Routes.EMPRUNTS,
                        onNavigate = navigateToTab,
                        role = roleCourant(),
                    )
                },
            )
        }

        composable(Routes.HISTORIQUE) {
            HistoriqueScreen(
                onRetour = { navController.popBackStack() },
                bottomBar = {
                    LibraryBottomBar(
                        currentRoute = Routes.HISTORIQUE,
                        onNavigate = navigateToTab,
                        role = roleCourant(),
                    )
                },
            )
        }

        composable(Routes.RETARDS) {
            RetardsScreen(
                onRetour = { navController.popBackStack() },
                bottomBar = {
                    LibraryBottomBar(
                        currentRoute = Routes.RETARDS,
                        onNavigate = navigateToTab,
                        role = roleCourant(),
                    )
                },
            )
        }

        composable(
            route = Routes.LIVRE_DETAIL,
            arguments = listOf(navArgument("livreId") { type = NavType.LongType }),
        ) { entry ->
            val livreId = entry.arguments?.getLong("livreId") ?: 0L
            val viewModel: BookDetailViewModel = viewModel(
                key = "livre-$livreId",
                factory = viewModelFactory {
                    initializer { BookDetailViewModel(container.repository, livreId) }
                }
            )
            BookDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.LECTEUR_DETAIL,
            arguments = listOf(navArgument("lecteurId") { type = NavType.LongType }),
        ) { entry ->
            val lecteurId = entry.arguments?.getLong("lecteurId") ?: 0L
            val viewModel: LecteurDetailViewModel = viewModel(
                key = "lecteur-$lecteurId",
                factory = viewModelFactory {
                    initializer { LecteurDetailViewModel(container.repository, lecteurId) }
                }
            )
            LecteurDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

@Composable
fun LibraryBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    role: String,
) {
    val estBibliothecaire = role.equals("bibliothecaire", ignoreCase = true)
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == Routes.CATALOGUE,
            onClick = { onNavigate(Routes.CATALOGUE) },
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
            label = { Text("Catalogue") },
        )
        if (!estBibliothecaire) return@NavigationBar
        NavigationBarItem(
            selected = currentRoute == Routes.LECTEURS,
            onClick = { onNavigate(Routes.LECTEURS) },
            icon = { Icon(Icons.Filled.Person, contentDescription = null) },
            label = { Text("Lecteurs") },
        )
        NavigationBarItem(
            selected = currentRoute == Routes.EMPRUNTS,
            onClick = { onNavigate(Routes.EMPRUNTS) },
            icon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
            label = { Text("Emprunts") },
        )
        NavigationBarItem(
            selected = currentRoute == Routes.HISTORIQUE,
            onClick = { onNavigate(Routes.HISTORIQUE) },
            icon = { Icon(Icons.Filled.Info, contentDescription = null) },
            label = { Text("Historique") },
        )
        NavigationBarItem(
            selected = currentRoute == Routes.RETARDS,
            onClick = { onNavigate(Routes.RETARDS) },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null) },
            label = { Text("Retards") },
        )
    }
}
