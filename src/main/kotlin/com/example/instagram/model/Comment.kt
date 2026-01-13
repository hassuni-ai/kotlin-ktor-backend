package com.example.instagram.model

import java.time.Instant

data class Comment(
    val id: String,
    val postId: String,
    val authorId: String,
    val text: String,
    val createdAt: Instant
)
