package com.example.instagram.repository

import com.example.instagram.config.Posts
import com.example.instagram.model.Post
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.*

class PostRepository {

    fun create(authorId: String, imageUrl: String, caption: String?): Post = transaction {
        val id = UUID.randomUUID().toString()
        val now = Instant.now()

        Posts.insert {
            it[Posts.id] = id
            it[Posts.authorId] = authorId
            it[Posts.imageUrl] = imageUrl
            it[Posts.caption] = caption
            it[Posts.createdAt] = now
        }

        Post(id, authorId, imageUrl, caption, now)
    }

    fun findById(id: String): Post? = transaction {
        Posts.selectAll().where { Posts.id eq id }
            .map { it.toPost() }
            .singleOrNull()
    }

    fun findAll(page: Int, size: Int): List<Post> = transaction {
        Posts.selectAll()
            .orderBy(Posts.createdAt, SortOrder.DESC)
            .limit(size, (page * size).toLong())
            .map { it.toPost() }
    }

    fun countAll(): Long = transaction {
        Posts.selectAll().count()
    }

    fun delete(id: String): Boolean = transaction {
        Posts.deleteWhere { Posts.id eq id } > 0
    }

    private fun ResultRow.toPost() = Post(
        id = this[Posts.id],
        authorId = this[Posts.authorId],
        imageUrl = this[Posts.imageUrl],
        caption = this[Posts.caption],
        createdAt = this[Posts.createdAt]
    )
}
