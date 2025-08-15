package com.example.blue_app

import com.google.gson.annotations.SerializedName

data class Article(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val images: List<Image> = emptyList()
)

data class Image(
    val id: Int? = null,
    val url: String
)
