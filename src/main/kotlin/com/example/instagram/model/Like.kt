package com.example.instagram.model

import java.time.Instant

data class Like(
    val userId: String,
    val postId: String,
    val createdAt: Instant
)
