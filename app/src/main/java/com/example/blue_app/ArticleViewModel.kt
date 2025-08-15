package com.example.blue_app.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blue_app.api.RetrofitInstance
import com.example.blue_app.auth.AuthManager
import com.example.blue_app.models.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ArticleViewModel(private val authManager: AuthManager) : ViewModel() {

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private val _updateTrigger = MutableStateFlow(0)
    val updateTrigger: StateFlow<Int> = _updateTrigger.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _refreshing.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = RetrofitInstance.api.getArticles()["data"] ?: emptyList()
                withContext(Dispatchers.Main) {
                    _articles.value = result
                    _updateTrigger.value++
                }
            } catch (e: Exception) {
                Log.e("Retrofit", "Error al cargar artículos: ${e.localizedMessage}")
            } finally {
                withContext(Dispatchers.Main) {
                    _refreshing.value = false
                }
            }
        }
    }

    // Verificar si el usuario actual puede editar/eliminar un artículo
    fun canUserEditArticle(article: Article): Boolean {
        val currentUserId = authManager.getCurrentUserId()
        return currentUserId != null && article.userId == currentUserId
    }

    fun addArticleWithImages(
        name: String,
        description: String,
        price: Double,
        imageUris: List<Uri>,
        context: Context
    ) {
        // Verificar que el usuario esté autenticado
        if (!authManager.isAuthenticated.value) {
            Log.e("Article", "Usuario no autenticado")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val nameBody = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val descBody = description.toRequestBody("text/plain".toMediaTypeOrNull())
                val priceBody = price.toString().toRequestBody("text/plain".toMediaTypeOrNull())

                val parts = imageUris.mapIndexed { i, uri ->
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: return@mapIndexed null
                    val body = bytes.toRequestBody("image/*".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("images[]", "img$i.jpg", body)
                }.filterNotNull()

                val response = RetrofitInstance.api.postArticle(nameBody, descBody, priceBody, parts)
                if (response.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        refresh()
                    }
                } else {
                    Log.e("Article", "Error al crear artículo: ${response.code()}")
                    if (response.code() == 401) {
                        // Token expirado, cerrar sesión
                        withContext(Dispatchers.Main) {
                            authManager.logout()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("Retrofit", "Error al agregar: ${e.localizedMessage}")
            }
        }
    }

    fun updateArticleWithImages(
        id: Int,
        name: String,
        description: String,
        price: Double,
        newImageUris: List<Uri>,
        remainingImages: List<com.example.blue_app.Image>,
        context: Context
    ) {
        // Verificar autenticación y permisos
        if (!authManager.isAuthenticated.value) {
            Log.e("Article", "Usuario no autenticado")
            return
        }

        val article = _articles.value.find { it.id == id }
        if (article == null || !canUserEditArticle(article)) {
            Log.e("Article", "Usuario no tiene permisos para editar este artículo")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val nameBody = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val descBody = description.toRequestBody("text/plain".toMediaTypeOrNull())
                val priceBody = price.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val methodBody = "PUT".toRequestBody("text/plain".toMediaTypeOrNull())

                // Crear lista de IDs de imágenes que se mantienen
                val keepImageIds = remainingImages.mapNotNull { it.id }
                val keepImageIdsBody = keepImageIds.joinToString(",").toRequestBody("text/plain".toMediaTypeOrNull())

                // Crear partes para las nuevas imágenes
                val parts = newImageUris.mapIndexed { i, uri ->
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: return@mapIndexed null
                    val body = bytes.toRequestBody("image/*".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("images[]", "img$i.jpg", body)
                }.filterNotNull()

                val response = RetrofitInstance.api.updateArticleWithImageManagement(
                    id = id,
                    method = methodBody,
                    name = nameBody,
                    description = descBody,
                    price = priceBody,
                    keepImageIds = keepImageIdsBody,
                    images = parts
                )

                if (response.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        // Actualizar optimísticamente la UI
                        updateArticleInList(id, name, description, price, remainingImages)
                        refresh() // Refresh para obtener las URLs reales del servidor
                    }
                } else {
                    Log.e("Article", "Error al actualizar artículo: ${response.code()}")
                    if (response.code() == 401) {
                        // Token expirado, cerrar sesión
                        withContext(Dispatchers.Main) {
                            authManager.logout()
                        }
                    } else if (response.code() == 403) {
                        Log.e("Article", "Sin permisos para editar este artículo")
                    }
                }
            } catch (e: Exception) {
                Log.e("Retrofit", "Error al actualizar: ${e.localizedMessage}")
                withContext(Dispatchers.Main) {
                    refresh()
                }
            }
        }
    }

    fun deleteArticle(id: Int) {
        // Verificar autenticación y permisos
        if (!authManager.isAuthenticated.value) {
            Log.e("Article", "Usuario no autenticado")
            return
        }

        val article = _articles.value.find { it.id == id }
        if (article == null || !canUserEditArticle(article)) {
            Log.e("Article", "Usuario no tiene permisos para eliminar este artículo")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitInstance.api.deleteArticle(id)
                if (response.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        // Actualizar la lista eliminando el artículo optimísticamente
                        val currentArticles = _articles.value.toMutableList()
                        currentArticles.removeAll { it.id == id }
                        _articles.value = currentArticles
                        _updateTrigger.value++
                    }
                } else {
                    Log.e("Article", "Error al eliminar artículo: ${response.code()}")
                    if (response.code() == 401) {
                        // Token expirado, cerrar sesión
                        withContext(Dispatchers.Main) {
                            authManager.logout()
                        }
                    } else if (response.code() == 403) {
                        Log.e("Article", "Sin permisos para eliminar este artículo")
                    }
                    withContext(Dispatchers.Main) {
                        refresh() // Refresh en caso de error para mantener consistencia
                    }
                }
            } catch (e: Exception) {
                Log.e("Retrofit", "Error al eliminar artículo: ${e.localizedMessage}")
                withContext(Dispatchers.Main) {
                    refresh() // Refresh en caso de error para mantener consistencia
                }
            }
        }
    }

    // Update con imágenes también (optimismo visual)
    private fun updateArticleInList(
        id: Int,
        name: String,
        description: String,
        price: Double,
        images: List<com.example.blue_app.Image>
    ) {
        val currentArticles = _articles.value.toMutableList()
        val index = currentArticles.indexOfFirst { it.id == id }
        if (index != -1) {
            val updatedArticle = currentArticles[index].copy(
                name = name,
                description = description,
                price = price,
                images = images
            )
            currentArticles[index] = updatedArticle
            _articles.value = currentArticles
            _updateTrigger.value++
        }
    }
}
