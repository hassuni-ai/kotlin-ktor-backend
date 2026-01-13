package com.example.instagram.repository

import com.example.instagram.config.Comments
import com.example.instagram.model.Comment
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.*

class CommentRepository {

    fun create(postId: String, authorId: String, text: String): Comment = transaction {
        val id = UUID.randomUUID().toString()
        val now = Instant.now()

        Comments.insert {
            it[Comments.id] = id
            it[Comments.postId] = postId
            it[Comments.authorId] = authorId
            it[Comments.text] = text
            it[Comments.createdAt] = now
        }

        Comment(id, postId, authorId, text, now)
    }

    fun findByPostId(postId: String, page: Int, size: Int): List<Comment> = transaction {
        Comments.selectAll()
            .where { Comments.postId eq postId }
            .orderBy(Comments.createdAt, SortOrder.DESC)
            .limit(size, (page * size).toLong())
            .map { it.toComment() }
    }

    fun countByPostId(postId: String): Int = transaction {
        Comments.selectAll().where { Comments.postId eq postId }.count().toInt()
    }

    fun deleteByPostId(postId: String): Int = transaction {
        Comments.deleteWhere { Comments.postId eq postId }
    }

    private fun ResultRow.toComment() = Comment(
        id = this[Comments.id],
        postId = this[Comments.postId],
        authorId = this[Comments.authorId],
        text = this[Comments.text],
        createdAt = this[Comments.createdAt]
    )
}
