package com.example.blue_app.api

import com.example.blue_app.models.*
import retrofit2.Response
import retrofit2.http.*

interface AuthService {

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<Any>>

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("logout")
    suspend fun logout(): Response<ApiResponse<Any>>

    @GET("user")
    suspend fun getCurrentUser(): Response<User>
}
