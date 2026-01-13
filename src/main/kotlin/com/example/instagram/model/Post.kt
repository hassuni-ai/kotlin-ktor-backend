package com.example.instagram.model

import java.time.Instant

data class Post(
    val id: String,
    val authorId: String,
    val imageUrl: String,
    val caption: String?,
    val createdAt: Instant
)
