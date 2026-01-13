package com.example.instagram.service

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.instagram.dto.*
import com.example.instagram.model.User
import com.example.instagram.repository.UserRepository
import org.mindrot.jbcrypt.BCrypt
import java.util.*

sealed class AuthResult {
    data class Success<T>(val data: T) : AuthResult()
    data class Error(val code: String, val message: String) : AuthResult()
}

class AuthService(
    private val userRepository: UserRepository,
    private val jwtSecret: String,
    private val jwtIssuer: String,
    private val jwtAudience: String,
    private val jwtExpirationMs: Long
) {

    fun register(request: RegisterRequest): AuthResult {
        if (userRepository.existsByEmail(request.email)) {
            return AuthResult.Error("CONFLICT", "Email already exists")
        }
        if (userRepository.existsByUsername(request.username)) {
            return AuthResult.Error("CONFLICT", "Username already exists")
        }

        val passwordHash = BCrypt.hashpw(request.password, BCrypt.gensalt())
        val user = userRepository.create(
            username = request.username,
            email = request.email,
            passwordHash = passwordHash,
            fullName = request.fullName
        )

        return AuthResult.Success(user.toResponse())
    }

    fun login(request: LoginRequest): AuthResult {
        val user = userRepository.findByEmail(request.email)
            ?: return AuthResult.Error("UNAUTHORIZED", "Invalid credentials")

        if (!BCrypt.checkpw(request.password, user.passwordHash)) {
            return AuthResult.Error("UNAUTHORIZED", "Invalid credentials")
        }

        val token = generateToken(user)
        return AuthResult.Success(
            LoginResponse(
                accessToken = token,
                user = user.toSummary()
            )
        )
    }

    private fun generateToken(user: User): String {
        return JWT.create()
            .withSubject(user.id)
            .withIssuer(jwtIssuer)
            .withAudience(jwtAudience)
            .withClaim("username", user.username)
            .withExpiresAt(Date(System.currentTimeMillis() + jwtExpirationMs))
            .sign(Algorithm.HMAC256(jwtSecret))
    }

    private fun User.toResponse() = UserResponse(
        id = id,
        username = username,
        email = email,
        fullName = fullName,
        createdAt = createdAt.toString()
    )

    private fun User.toSummary() = UserSummary(
        id = id,
        username = username,
        avatarUrl = avatarUrl
    )
}
