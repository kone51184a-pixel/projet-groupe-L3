package com.alikone.myapplication.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/**
 * ECRAN PROVISOIRE (M1) pour tester la couche reseau.
 * M5 le remplace par le vrai ecran de connexion, en gardant le meme AuthViewModel.
 */
@Composable
fun EcranTestConnexion(vm: AuthViewModel, onVersInscription: () -> Unit) {
    val etat by vm.etat.collectAsState()
    var email by remember { mutableStateOf("") }
    var motDePasse by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, androidx.compose.ui.Alignment.CenterVertically)
    ) {
        Text("Connexion (test API)", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(email, { email = it }, label = { Text("E-mail") }, singleLine = true,
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(motDePasse, { motDePasse = it }, label = { Text("Mot de passe") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        etat.erreur?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { vm.login(email, motDePasse) }, enabled = !etat.chargement,
            modifier = Modifier.fillMaxWidth()) {
            if (etat.chargement) CircularProgressIndicator(Modifier.padding(2.dp)) else Text("Se connecter")
        }
        TextButton(onClick = onVersInscription) { Text("Pas de compte ? S'inscrire") }
    }
}
