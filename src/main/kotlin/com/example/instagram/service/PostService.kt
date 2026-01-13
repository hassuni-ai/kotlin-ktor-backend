package com.example.instagram.service

import com.example.instagram.dto.*
import com.example.instagram.model.Post
import com.example.instagram.model.User
import com.example.instagram.repository.CommentRepository
import com.example.instagram.repository.LikeRepository
import com.example.instagram.repository.PostRepository
import com.example.instagram.repository.UserRepository

sealed class PostResult {
    data class Success<T>(val data: T) : PostResult()
    data class Error(val code: String, val message: String) : PostResult()
}

class PostService(
    private val postRepository: PostRepository,
    private val userRepository: UserRepository,
    private val likeRepository: LikeRepository,
    private val commentRepository: CommentRepository
) {

    fun createPost(userId: String, request: CreatePostRequest): PostResult {
        val user = userRepository.findById(userId)
            ?: return PostResult.Error("NOT_FOUND", "User not found")

        val post = postRepository.create(
            authorId = userId,
            imageUrl = request.imageUrl,
            caption = request.caption
        )

        return PostResult.Success(post.toResponse(user, 0, 0, false))
    }

    fun getPost(postId: String, userId: String): PostResult {
        val post = postRepository.findById(postId)
            ?: return PostResult.Error("NOT_FOUND", "Post not found")

        val author = userRepository.findById(post.authorId)
            ?: return PostResult.Error("NOT_FOUND", "Author not found")

        val likesCount = likeRepository.countByPostId(postId)
        val commentsCount = commentRepository.countByPostId(postId)
        val isLiked = likeRepository.exists(userId, postId)

        return PostResult.Success(post.toResponse(author, likesCount, commentsCount, isLiked))
    }

    fun getFeed(userId: String, page: Int, size: Int): PostResult {
        val posts = postRepository.findAll(page, size)
        val totalCount = postRepository.countAll()
        val totalPages = ((totalCount + size - 1) / size).toInt()

        val postResponses = posts.map { post ->
            val author = userRepository.findById(post.authorId)!!
            val likesCount = likeRepository.countByPostId(post.id)
            val commentsCount = commentRepository.countByPostId(post.id)
            val isLiked = likeRepository.exists(userId, post.id)
            post.toResponse(author, likesCount, commentsCount, isLiked)
        }

        return PostResult.Success(
            PostListResponse(
                content = postResponses,
                page = page,
                totalPages = totalPages
            )
        )
    }

    fun deletePost(postId: String, userId: String): PostResult {
        val post = postRepository.findById(postId)
            ?: return PostResult.Error("NOT_FOUND", "Post not found")

        if (post.authorId != userId) {
            return PostResult.Error("FORBIDDEN", "Not authorized to delete this post")
        }

        commentRepository.deleteByPostId(postId)
        postRepository.delete(postId)

        return PostResult.Success(Unit)
    }

    fun likePost(postId: String, userId: String): PostResult {
        val post = postRepository.findById(postId)
            ?: return PostResult.Error("NOT_FOUND", "Post not found")

        if (likeRepository.exists(userId, postId)) {
            return PostResult.Error("CONFLICT", "Already liked")
        }

        likeRepository.create(userId, postId)
        val likesCount = likeRepository.countByPostId(postId)

        return PostResult.Success(LikeResponse(postId, likesCount))
    }

    fun unlikePost(postId: String, userId: String): PostResult {
        val post = postRepository.findById(postId)
            ?: return PostResult.Error("NOT_FOUND", "Post not found")

        if (!likeRepository.exists(userId, postId)) {
            return PostResult.Error("NOT_FOUND", "Like not found")
        }

        likeRepository.delete(userId, postId)
        val likesCount = likeRepository.countByPostId(postId)

        return PostResult.Success(LikeResponse(postId, likesCount))
    }

    private fun Post.toResponse(author: User, likesCount: Int, commentsCount: Int, isLiked: Boolean) =
        PostResponse(
            id = id,
            imageUrl = imageUrl,
            caption = caption,
            author = UserSummary(author.id, author.username, author.avatarUrl),
            likesCount = likesCount,
            commentsCount = commentsCount,
            isLiked = isLiked,
            createdAt = createdAt.toString()
        )
}
