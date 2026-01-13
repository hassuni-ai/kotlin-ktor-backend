package com.example.instagram.service

import com.example.instagram.dto.*
import com.example.instagram.model.Comment
import com.example.instagram.model.User
import com.example.instagram.repository.CommentRepository
import com.example.instagram.repository.PostRepository
import com.example.instagram.repository.UserRepository

sealed class CommentResult {
    data class Success<T>(val data: T) : CommentResult()
    data class Error(val code: String, val message: String) : CommentResult()
}

class CommentService(
    private val commentRepository: CommentRepository,
    private val postRepository: PostRepository,
    private val userRepository: UserRepository
) {

    fun addComment(postId: String, userId: String, request: CreateCommentRequest): CommentResult {
        val post = postRepository.findById(postId)
            ?: return CommentResult.Error("NOT_FOUND", "Post not found")

        val user = userRepository.findById(userId)
            ?: return CommentResult.Error("NOT_FOUND", "User not found")

        val comment = commentRepository.create(
            postId = postId,
            authorId = userId,
            text = request.text
        )

        return CommentResult.Success(comment.toResponse(user))
    }

    fun getComments(postId: String, page: Int, size: Int): CommentResult {
        val post = postRepository.findById(postId)
            ?: return CommentResult.Error("NOT_FOUND", "Post not found")

        val comments = commentRepository.findByPostId(postId, page, size)
        val totalCount = commentRepository.countByPostId(postId)
        val totalPages = (totalCount + size - 1) / size

        val commentResponses = comments.map { comment ->
            val author = userRepository.findById(comment.authorId)!!
            comment.toResponse(author)
        }

        return CommentResult.Success(
            CommentListResponse(
                content = commentResponses,
                page = page,
                totalPages = totalPages
            )
        )
    }

    private fun Comment.toResponse(author: User) = CommentResponse(
        id = id,
        text = text,
        author = UserSummary(author.id, author.username, author.avatarUrl),
        createdAt = createdAt.toString()
    )
}
