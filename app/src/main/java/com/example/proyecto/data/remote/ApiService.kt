package com.example.proyecto.data.remote


import com.example.proyecto.model.Post
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("posts")
    suspend fun obtenerPublicaciones(): List<Post>

    @POST("posts")
    suspend fun crearPublicacion(@Body post: Post): Post
}