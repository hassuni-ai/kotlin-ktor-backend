package com.example.instagram.repository

import com.example.instagram.config.Users
import com.example.instagram.model.User
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.*

class UserRepository {

    fun create(username: String, email: String, passwordHash: String, fullName: String): User = transaction {
        val id = UUID.randomUUID().toString()
        val now = Instant.now()

        Users.insert {
            it[Users.id] = id
            it[Users.username] = username
            it[Users.email] = email
            it[Users.passwordHash] = passwordHash
            it[Users.fullName] = fullName
            it[Users.createdAt] = now
        }

        User(id, username, email, passwordHash, fullName, null, now)
    }

    fun findById(id: String): User? = transaction {
        Users.selectAll().where { Users.id eq id }
            .map { it.toUser() }
            .singleOrNull()
    }

    fun findByEmail(email: String): User? = transaction {
        Users.selectAll().where { Users.email eq email }
            .map { it.toUser() }
            .singleOrNull()
    }

    fun findByUsername(username: String): User? = transaction {
        Users.selectAll().where { Users.username eq username }
            .map { it.toUser() }
            .singleOrNull()
    }

    fun existsByEmail(email: String): Boolean = transaction {
        Users.selectAll().where { Users.email eq email }.count() > 0
    }

    fun existsByUsername(username: String): Boolean = transaction {
        Users.selectAll().where { Users.username eq username }.count() > 0
    }

    private fun ResultRow.toUser() = User(
        id = this[Users.id],
        username = this[Users.username],
        email = this[Users.email],
        passwordHash = this[Users.passwordHash],
        fullName = this[Users.fullName],
        avatarUrl = this[Users.avatarUrl],
        createdAt = this[Users.createdAt]
    )
}
