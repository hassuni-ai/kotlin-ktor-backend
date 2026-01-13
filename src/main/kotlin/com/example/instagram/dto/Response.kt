package com.example.instagram.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(
    val id: String,
    val username: String,
    val email: String,
    val fullName: String,
    val createdAt: String
)

@Serializable
data class UserSummary(
    val id: String,
    val username: String,
    val avatarUrl: String? = null
)

@Serializable
data class LoginResponse(
    val accessToken: String,
    val user: UserSummary
)

@Serializable
data class PostResponse(
    val id: String,
    val imageUrl: String,
    val caption: String?,
    val author: UserSummary,
    val likesCount: Int,
    val commentsCount: Int,
    val isLiked: Boolean,
    val createdAt: String
)

@Serializable
data class PostListResponse(
    val content: List<PostResponse>,
    val page: Int,
    val totalPages: Int
)

@Serializable
data class CommentResponse(
    val id: String,
    val text: String,
    val author: UserSummary,
    val createdAt: String
)

@Serializable
data class CommentListResponse(
    val content: List<CommentResponse>,
    val page: Int,
    val totalPages: Int
)

@Serializable
data class LikeResponse(
    val postId: String,
    val likesCount: Int
)

@Serializable
data class ErrorResponse(
    val error: String,
    val message: String,
    val timestamp: String
)
