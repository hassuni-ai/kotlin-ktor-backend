package com.example.instagram.model

import java.time.Instant

data class User(
    val id: String,
    val username: String,
    val email: String,
    val passwordHash: String,
    val fullName: String,
    val avatarUrl: String? = null,
    val createdAt: Instant
)
