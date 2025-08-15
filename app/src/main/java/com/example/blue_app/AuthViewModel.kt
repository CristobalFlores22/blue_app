package com.example.blue_app.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blue_app.api.RetrofitInstance
import com.example.blue_app.auth.AuthManager
import com.example.blue_app.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthViewModel(private val authManager: AuthManager) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess.asStateFlow()

    private val _registerSuccess = MutableStateFlow(false)
    val registerSuccess: StateFlow<Boolean> = _registerSuccess.asStateFlow()

    // Exponer los flujos del AuthManager
    val isAuthenticated = authManager.isAuthenticated
    val currentUser = authManager.currentUser

    fun login(email: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val loginRequest = LoginRequest(email, password)
                val response = RetrofitInstance.authApi.login(loginRequest)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        response.body()?.let { authResponse ->
                            // Guardar token
                            authManager.saveToken(authResponse.accessToken)

                            // ✅ GUARDAR USUARIO SI VIENE EN LA RESPUESTA
                            authResponse.user?.let { user ->
                                authManager.saveUser(user)
                            } ?: run {
                                // Si no viene en la respuesta, obtenerlo por separado
                                getCurrentUser()
                            }

                            _loginSuccess.value = true
                            Log.d("Auth", "Login exitoso")
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        _errorMessage.value = when (response.code()) {
                            401 -> "Credenciales incorrectas"
                            422 -> "Datos de login inválidos"
                            else -> "Error de conexión: ${response.code()}"
                        }
                        Log.e("Auth", "Error en login: ${response.code()} - $errorBody")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _errorMessage.value = "Error de conexión: ${e.localizedMessage}"
                    Log.e("Auth", "Error en login: ${e.localizedMessage}")
                }
            } finally {
                withContext(Dispatchers.Main) {
                    _isLoading.value = false
                }
            }
        }
    }

    fun register(name: String, email: String, password: String, passwordConfirmation: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val registerRequest = RegisterRequest(name, email, password, passwordConfirmation)
                val response = RetrofitInstance.authApi.register(registerRequest)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        _registerSuccess.value = true
                        Log.d("Auth", "Registro exitoso")
                    } else {
                        val errorBody = response.errorBody()?.string()
                        _errorMessage.value = when (response.code()) {
                            422 -> "Los datos ingresados no son válidos"
                            409 -> "Ya existe una cuenta con este correo"
                            else -> "Error de registro: ${response.code()}"
                        }
                        Log.e("Auth", "Error en registro: ${response.code()} - $errorBody")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _errorMessage.value = "Error de conexión: ${e.localizedMessage}"
                    Log.e("Auth", "Error en registro: ${e.localizedMessage}")
                }
            } finally {
                withContext(Dispatchers.Main) {
                    _isLoading.value = false
                }
            }
        }
    }

    private fun getCurrentUser() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitInstance.authApi.getCurrentUser()
                if (response.isSuccessful) {
                    response.body()?.let { user ->
                        withContext(Dispatchers.Main) {
                            authManager.saveUser(user)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("Auth", "Error al obtener usuario: ${e.localizedMessage}")
            }
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Llamar al endpoint de logout en el servidor
                RetrofitInstance.authApi.logout()
            } catch (e: Exception) {
                Log.e("Auth", "Error en logout del servidor: ${e.localizedMessage}")
            } finally {
                withContext(Dispatchers.Main) {
                    // Limpiar datos locales siempre
                    authManager.logout()
                    _loginSuccess.value = false
                    _registerSuccess.value = false
                }
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun resetSuccess() {
        _loginSuccess.value = false
        _registerSuccess.value = false
    }
}
