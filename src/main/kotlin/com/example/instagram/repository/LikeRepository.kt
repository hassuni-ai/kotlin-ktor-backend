package com.example.instagram.repository

import com.example.instagram.config.Likes
import com.example.instagram.model.Like
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant

class LikeRepository {

    fun create(userId: String, postId: String): Like = transaction {
        val now = Instant.now()

        Likes.insert {
            it[Likes.userId] = userId
            it[Likes.postId] = postId
            it[Likes.createdAt] = now
        }

        Like(userId, postId, now)
    }

    fun delete(userId: String, postId: String): Boolean = transaction {
        Likes.deleteWhere { (Likes.userId eq userId) and (Likes.postId eq postId) } > 0
    }

    fun exists(userId: String, postId: String): Boolean = transaction {
        Likes.selectAll()
            .where { (Likes.userId eq userId) and (Likes.postId eq postId) }
            .count() > 0
    }

    fun countByPostId(postId: String): Int = transaction {
        Likes.selectAll().where { Likes.postId eq postId }.count().toInt()
    }
}
