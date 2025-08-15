package com.example.blue_app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.blue_app.models.Article

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditArticleScreen(
    article: Article,
    onBack: () -> Unit,
    onUpdate: (String, String, Double, List<Uri>, List<Image>) -> Unit
) {
    var name by remember { mutableStateOf(article.name) }
    var description by remember { mutableStateOf(article.description) }
    var price by remember { mutableStateOf(article.price.toString()) }

    val context = LocalContext.current
    val newImageUris = remember { mutableStateListOf<Uri>() }
    val remainingImages = remember { mutableStateListOf<Image>().apply { addAll(article.images) } }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        val availableSlots = 4 - newImageUris.size - remainingImages.size
        newImageUris.addAll(uris.take(availableSlots))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Artículo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val parsedPrice = price.toDoubleOrNull()
                        if (parsedPrice != null) {
                            onUpdate(name, description, parsedPrice, newImageUris, remainingImages)
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Guardar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Precio") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            val totalImages = newImageUris.size + remainingImages.size
            Text(
                text = "Imágenes: $totalImages/4",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (totalImages < 4) {
                Button(
                    onClick = { launcher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar imágenes")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (remainingImages.isNotEmpty()) {
                Text(
                    text = "Imágenes actuales:",
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(remainingImages.size) { index ->
                        Box(contentAlignment = Alignment.TopEnd) {
                            Card(
                                modifier = Modifier.size(60.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(remainingImages[index].url)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Imagen actual",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            IconButton(
                                onClick = { remainingImages.removeAt(index) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .padding(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (newImageUris.isNotEmpty()) {
                Text(
                    text = "Nuevas imágenes:",
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(newImageUris.size) { index ->
                        Box(contentAlignment = Alignment.TopEnd) {
                            Card(
                                modifier = Modifier.size(65.dp), // ✅ Misma medida
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    AsyncImage(
                                        model = newImageUris[index],
                                        contentDescription = "Nueva imagen",
                                        modifier = Modifier.fillMaxSize(), // ✅ Igual a la anterior
                                        contentScale = ContentScale.Crop // ✅ Igual a la anterior
                                    )
                                }
                            }
                            IconButton(
                                onClick = { newImageUris.removeAt(index) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .padding(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
