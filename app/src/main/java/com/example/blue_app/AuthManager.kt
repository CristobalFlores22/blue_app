package com.example.blue_app.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import com.example.blue_app.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    init {
        // Verificar si hay un token guardado al inicializar
        val savedToken = getToken()
        if (!savedToken.isNullOrEmpty()) {
            _token.value = savedToken
            _isAuthenticated.value = true
            // Aquí podrías hacer una llamada para obtener los datos del usuario
        }
    }

    fun saveToken(token: String) {
        sharedPreferences.edit().putString("auth_token", token).apply()
        _token.value = token
        _isAuthenticated.value = true
    }

    fun getToken(): String? {
        return sharedPreferences.getString("auth_token", null)
    }

    fun saveUser(user: User) {
        _currentUser.value = user
        // Opcionalmente guardar datos del usuario en SharedPreferences
        sharedPreferences.edit().apply {
            putInt("user_id", user.id)
            putString("user_name", user.name)
            putString("user_email", user.email)
            apply()
        }
    }

    fun getCurrentUserId(): Int? {
        return _currentUser.value?.id ?: sharedPreferences.getInt("user_id", -1).takeIf { it != -1 }
    }

    fun logout() {
        sharedPreferences.edit().clear().apply()
        _token.value = null
        _currentUser.value = null
        _isAuthenticated.value = false
    }

    fun getBearerToken(): String? {
        return getToken()?.let { "Bearer $it" }
    }
}
