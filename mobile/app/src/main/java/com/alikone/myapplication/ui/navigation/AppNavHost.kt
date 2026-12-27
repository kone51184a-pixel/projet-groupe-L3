package com.alikone.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.alikone.myapplication.AppContainer

/**
 * Point d'entrée de compatibilité M1.
 * La navigation unique de l'application reste [LibraryApp] dans AppNavigation.kt.
 */
@Composable
fun AppNavHost() {
    val context = LocalContext.current
    LibraryApp(container = AppContainer.get(context.applicationContext))
}
