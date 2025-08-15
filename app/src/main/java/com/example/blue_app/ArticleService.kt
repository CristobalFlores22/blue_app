package com.example.blue_app.api

import com.example.blue_app.models.Article
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ArticleService {

    @GET("articles")
    suspend fun getArticles(): Map<String, List<Article>>

    @Multipart
    @POST("articles")
    suspend fun postArticle(
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody,
        @Part("price") price: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): Response<Void>

    @Multipart
    @POST("articles/{id}")
    suspend fun updateArticle(
        @Path("id") id: Int,
        @Part("_method") method: RequestBody, // PUT spoof
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody,
        @Part("price") price: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): Response<Void>

    // Método para actualización con manejo selectivo de imágenes
    @Multipart
    @POST("articles/{id}")
    suspend fun updateArticleWithImageManagement(
        @Path("id") id: Int,
        @Part("_method") method: RequestBody, // PUT spoof
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody,
        @Part("price") price: RequestBody,
        @Part("keep_image_ids") keepImageIds: RequestBody, // IDs de imágenes a mantener
        @Part images: List<MultipartBody.Part> // Nuevas imágenes
    ): Response<Void>

    // Método para eliminar artículos
    @DELETE("articles/{id}")
    suspend fun deleteArticle(@Path("id") id: Int): Response<Void>
}
