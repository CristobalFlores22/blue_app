package com.example.blue_app.api

import com.example.blue_app.auth.AuthManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    private const val BASE_URL = "http://192.168.1.75:8000/api/"

    // Cliente HTTP sin autenticación (para login/register)
    private val publicClient = OkHttpClient.Builder().build()

    // Variable para cliente autenticado
    private var authenticatedClient: OkHttpClient? = null

    // Retrofit para endpoints públicos
    private val publicRetrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(publicClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Retrofit para endpoints autenticados
    private var authenticatedRetrofit: Retrofit? = null

    // Función para inicializar el cliente autenticado
    fun initializeAuthenticatedClient(authManager: AuthManager) {
        authenticatedClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(authManager))
            .build()

        authenticatedRetrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(authenticatedClient!!)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // APIs públicas
    val authApi: AuthService by lazy {
        publicRetrofit.create(AuthService::class.java)
    }

    // APIs autenticadas
    val api: ArticleService by lazy {
        authenticatedRetrofit?.create(ArticleService::class.java)
            ?: throw IllegalStateException("AuthManager no ha sido inicializado. Llama a initializeAuthenticatedClient() primero.")
    }
}
