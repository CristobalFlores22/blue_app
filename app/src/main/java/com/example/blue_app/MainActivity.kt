package com.example.blue_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.blue_app.api.RetrofitInstance
import com.example.blue_app.auth.AuthManager
import com.example.blue_app.ui.screens.MainAppScreen
import com.example.blue_app.ui.theme.Blue_appTheme
import com.example.blue_app.viewmodels.ArticleViewModel
import com.example.blue_app.viewmodels.AuthViewModel

class MainActivity : ComponentActivity() {
    private lateinit var authManager: AuthManager
    private lateinit var authViewModel: AuthViewModel
    private lateinit var articleViewModel: ArticleViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inicializar AuthManager
        authManager = AuthManager(this)

        // Inicializar cliente autenticado de Retrofit
        RetrofitInstance.initializeAuthenticatedClient(authManager)

        // Inicializar ViewModels
        authViewModel = AuthViewModel(authManager)
        articleViewModel = ArticleViewModel(authManager)

        setContent {
            Blue_appTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppScreen(
                        authManager = authManager,
                        authViewModel = authViewModel,
                        articleViewModel = articleViewModel
                    )
                }
            }
        }
    }
}
