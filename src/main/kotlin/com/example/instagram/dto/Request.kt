package com.example.instagram.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val fullName: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class CreatePostRequest(
    val imageUrl: String,
    val caption: String? = null
)

@Serializable
data class CreateCommentRequest(
    val text: String
)
