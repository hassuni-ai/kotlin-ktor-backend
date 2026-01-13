package com.example.instagram.config

import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp
import org.jetbrains.exposed.sql.transactions.transaction

object Users : Table("users") {
    val id = varchar("id", 36)
    val username = varchar("username", 50).uniqueIndex()
    val email = varchar("email", 100).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val fullName = varchar("full_name", 100)
    val avatarUrl = varchar("avatar_url", 500).nullable()
    val createdAt = timestamp("created_at")

    override val primaryKey = PrimaryKey(id)
}

object Posts : Table("posts") {
    val id = varchar("id", 36)
    val authorId = varchar("author_id", 36).references(Users.id)
    val imageUrl = varchar("image_url", 500)
    val caption = text("caption").nullable()
    val createdAt = timestamp("created_at")

    override val primaryKey = PrimaryKey(id)
}

object Likes : Table("likes") {
    val userId = varchar("user_id", 36).references(Users.id)
    val postId = varchar("post_id", 36).references(Posts.id)
    val createdAt = timestamp("created_at")

    override val primaryKey = PrimaryKey(userId, postId)
}

object Comments : Table("comments") {
    val id = varchar("id", 36)
    val postId = varchar("post_id", 36).references(Posts.id)
    val authorId = varchar("author_id", 36).references(Users.id)
    val text = text("text")
    val createdAt = timestamp("created_at")

    override val primaryKey = PrimaryKey(id)
}

fun Application.configureDatabase() {
    val config = environment.config

    val url = config.property("database.url").getString()
    val driver = config.property("database.driver").getString()

    Database.connect(url, driver)

    transaction {
        SchemaUtils.create(Users, Posts, Likes, Comments)
    }
}
