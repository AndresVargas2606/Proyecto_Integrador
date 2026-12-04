package com.example.proyecto.model


/** DTO de JSONPlaceholder. `id` es nulo al enviar un reporte nuevo (el servidor lo asigna). */
data class Post(
    val userId: Int,
    val id: Int? = null,
    val title: String,
    val body: String
)