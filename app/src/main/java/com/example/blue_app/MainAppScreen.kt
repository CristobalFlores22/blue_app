package com.example.blue_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.blue_app.auth.AuthManager
import com.example.blue_app.ui.components.AddArticleDialog
import com.example.blue_app.viewmodels.ArticleViewModel
import com.example.blue_app.viewmodels.AuthViewModel

enum class AuthScreen {
    LOGIN, REGISTER
}

@Composable
fun MainAppScreen(
    authManager: AuthManager,
    authViewModel: AuthViewModel,
    articleViewModel: ArticleViewModel
) {
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val loginSuccess by authViewModel.loginSuccess.collectAsState()
    val registerSuccess by authViewModel.registerSuccess.collectAsState()
    var currentAuthScreen by remember { mutableStateOf(AuthScreen.LOGIN) }

    // Efectos para manejar el éxito del login/registro
    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            authViewModel.resetSuccess()
        }
    }

    LaunchedEffect(registerSuccess) {
        if (registerSuccess) {
            currentAuthScreen = AuthScreen.LOGIN
            authViewModel.resetSuccess()
        }
    }

    if (isAuthenticated) {
        AuthenticatedHomeScreen(
            authViewModel = authViewModel,
            articleViewModel = articleViewModel
        )
    } else {
        when (currentAuthScreen) {
            AuthScreen.LOGIN -> {
                LoginScreen(
                    onLogin = { email, password ->
                        authViewModel.login(email, password)
                    },
                    onNavigateToRegister = {
                        currentAuthScreen = AuthScreen.REGISTER
                    },
                    isLoading = authViewModel.isLoading.collectAsState().value,
                    errorMessage = authViewModel.errorMessage.collectAsState().value
                )
            }
            AuthScreen.REGISTER -> {
                RegisterScreen(
                    onRegister = { name, email, password, confirmPassword ->
                        authViewModel.register(name, email, password, confirmPassword)
                    },
                    onNavigateBack = {
                        currentAuthScreen = AuthScreen.LOGIN
                        authViewModel.clearError()
                    },
                    isLoading = authViewModel.isLoading.collectAsState().value,
                    errorMessage = authViewModel.errorMessage.collectAsState().value
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedHomeScreen(
    authViewModel: AuthViewModel,
    articleViewModel: ArticleViewModel
) {
    val showDialog = remember { mutableStateOf(false) }
    val selectedItem = remember { mutableStateOf("home") }
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsState()

    val items = listOf("home", "notifications", "settings", "profile")

    // Estado que controla si estás editando un artículo
    var navToEditId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        floatingActionButton = {
            if (selectedItem.value == "home" && navToEditId == null) {
                FloatingActionButton(
                    onClick = { showDialog.value = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar")
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
        bottomBar = {
            NavigationBar(tonalElevation = 4.dp) {
                items.forEach { item ->
                    NavigationBarItem(
                        icon = {
                            when (item) {
                                "home" -> Icon(Icons.Default.Home, contentDescription = null)
                                "notifications" -> Icon(Icons.Default.Notifications, contentDescription = null)
                                "settings" -> Icon(Icons.Default.Settings, contentDescription = null)
                                "profile" -> Icon(Icons.Default.Person, contentDescription = null)
                            }
                        },
                        label = { Text(item.replaceFirstChar { it.uppercase() }) },
                        selected = selectedItem.value == item,
                        onClick = { selectedItem.value = item }
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (selectedItem.value) {
                "home" -> {
                    AuthenticatedListing(
                        articleViewModel = articleViewModel,
                        navToEditId = navToEditId,
                        onEdit = { navToEditId = it },
                        onBackFromEdit = { navToEditId = null }
                    )
                }
                "profile" -> {
                    ProfileScreen(
                        currentUser = currentUser,
                        onLogout = { authViewModel.logout() }
                    )
                }
                else -> {
                    Text(
                        text = "Sección: ${selectedItem.value.replaceFirstChar { it.uppercase() }}",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        if (showDialog.value) {
            AddArticleDialog(
                onDismiss = { showDialog.value = false },
                onAdd = { name, desc, price, imageUris ->
                    articleViewModel.addArticleWithImages(name, desc, price, imageUris, context)
                    showDialog.value = false
                }
            )
        }
    }
}

@Composable
private fun ProfileScreen(
    currentUser: com.example.blue_app.models.User?,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Perfil de Usuario",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                currentUser?.let { user ->
                    Row {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(
                Icons.Default.ExitToApp,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cerrar Sesión")
        }
    }
}
