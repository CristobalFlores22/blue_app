package com.example.blue_app.models

import com.example.blue_app.Image
import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String
)

data class AuthResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String,
    val user: User? = null
)

data class User(
    val id: Int,
    val name: String,
    val email: String
)

data class ApiResponse<T>(
    val message: String? = null,
    val data: T? = null
)

// Actualizar el modelo Article para incluir user_id
data class Article(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    @SerializedName("user_id")
    val userId: Int? = null,
    val images: List<Image> = emptyList()
)

data class Image(
    val id: Int? = null,
    val url: String
)
