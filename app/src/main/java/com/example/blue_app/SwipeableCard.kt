package com.example.blue_app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.blue_app.models.Article

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableCard(
    article: Article,
    canEdit: Boolean, // Nuevo parámetro para controlar permisos
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { direction ->
            // Solo permitir swipe si el usuario tiene permisos
            if (!canEdit) return@rememberSwipeToDismissBoxState false

            when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onEdit()
                    true
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    showDeleteDialog = true
                    false // No confirmar inmediatamente, mostrar diálogo primero
                }
                else -> false
            }
        },
        positionalThreshold = { it * 0.3f }
    )

    // Calcular el progreso del swipe solo si tiene permisos
    val swipeProgressEdit = if (canEdit) {
        when (dismissState.targetValue) {
            SwipeToDismissBoxValue.StartToEnd -> {
                (dismissState.progress).coerceIn(0f, 1f)
            }
            else -> 0f
        }
    } else 0f

    val swipeProgressDelete = if (canEdit) {
        when (dismissState.targetValue) {
            SwipeToDismissBoxValue.EndToStart -> {
                (dismissState.progress).coerceIn(0f, 1f)
            }
            else -> 0f
        }
    } else 0f

    // Animaciones para el ícono de editar
    val editIconAlpha by animateFloatAsState(
        targetValue = swipeProgressEdit,
        animationSpec = tween(durationMillis = 200),
        label = "editIconAlpha"
    )

    val editIconScale by animateFloatAsState(
        targetValue = if (swipeProgressEdit > 0.1f) 1f else 0.5f,
        animationSpec = tween(durationMillis = 250),
        label = "editIconScale"
    )

    // Animaciones para el ícono de eliminar
    val deleteIconAlpha by animateFloatAsState(
        targetValue = swipeProgressDelete,
        animationSpec = tween(durationMillis = 200),
        label = "deleteIconAlpha"
    )

    val deleteIconScale by animateFloatAsState(
        targetValue = if (swipeProgressDelete > 0.1f) 1f else 0.5f,
        animationSpec = tween(durationMillis = 250),
        label = "deleteIconScale"
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromEndToStart = canEdit, // Solo habilitar si tiene permisos
        enableDismissFromStartToEnd = canEdit, // Solo habilitar si tiene permisos
        backgroundContent = {
            if (canEdit) {
                // Background para usuarios con permisos
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Lado izquierdo - Editar (verde)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(
                                Color(0xFF4CAF50).copy(
                                    alpha = 0.3f + (swipeProgressEdit * 0.7f)
                                )
                            )
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar artículo",
                            tint = Color.White,
                            modifier = Modifier
                                .size((24 + (swipeProgressEdit * 8)).dp)
                                .alpha(editIconAlpha)
                                .scale(editIconScale)
                        )
                    }

                    // Lado derecho - Eliminar (rojo)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(
                                Color(0xFFF44336).copy(
                                    alpha = 0.3f + (swipeProgressDelete * 0.7f)
                                )
                            )
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar artículo",
                            tint = Color.White,
                            modifier = Modifier
                                .size((24 + (swipeProgressDelete * 8)).dp)
                                .alpha(deleteIconAlpha)
                                .scale(deleteIconScale)
                        )
                    }
                }
            } else {
                // Background para usuarios sin permisos
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Gray.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Sin permisos",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "No puedes editar este artículo",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    ) {
        content()
    }

    // Diálogo de confirmación para eliminar (solo si tiene permisos)
    if (showDeleteDialog && canEdit) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            icon = {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text("Eliminar producto")
            },
            text = {
                Text("¿Estás seguro de que deseas eliminar \"${article.name}\"? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
