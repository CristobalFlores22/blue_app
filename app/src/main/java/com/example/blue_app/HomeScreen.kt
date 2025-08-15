package com.example.blue_app


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blue_app.ui.components.AddArticleDialog
import com.example.blue_app.viewmodels.ArticleViewModel

@Composable
fun HomeScreen(viewModel: ArticleViewModel = viewModel()) {
    val showDialog = remember { mutableStateOf(false) }
    val selectedItem = remember { mutableStateOf("home") }
    val context = LocalContext.current

    val items = listOf("home", "notifications", "settings", "profile")

    // NUEVO: Estado que controla si estás editando un artículo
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
            if (selectedItem.value == "home") {
                Listing(
                    viewModel = viewModel,
                    navToEditId = navToEditId,
                    onEdit = { navToEditId = it },
                    onBackFromEdit = { navToEditId = null }
                )
            } else {
                Text(
                    text = "Sección: ${selectedItem.value.replaceFirstChar { it.uppercase() }}",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        if (showDialog.value) {
            AddArticleDialog(
                onDismiss = { showDialog.value = false },
                onAdd = { name, desc, price, imageUris ->
                    viewModel.addArticleWithImages(name, desc, price, imageUris, context)
                    showDialog.value = false
                }
            )
        }
    }
}
