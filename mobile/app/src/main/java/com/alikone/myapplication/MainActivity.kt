package com.alikone.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.alikone.myapplication.ui.navigation.LibraryApp
import com.alikone.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = AppContainer.get(applicationContext)
        setContent {
            MyApplicationTheme {
                LibraryApp(container = container)
            }
        }
    }
}
