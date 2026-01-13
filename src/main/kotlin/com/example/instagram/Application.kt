package com.example.instagram

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.instagram.config.configureDatabase
import com.example.instagram.dto.ErrorResponse
import com.example.instagram.repository.CommentRepository
import com.example.instagram.repository.LikeRepository
import com.example.instagram.repository.PostRepository
import com.example.instagram.repository.UserRepository
import com.example.instagram.routes.authRoutes
import com.example.instagram.routes.commentRoutes
import com.example.instagram.routes.postRoutes
import com.example.instagram.service.AuthService
import com.example.instagram.service.CommentService
import com.example.instagram.service.PostService
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.swagger.*
import kotlinx.serialization.json.Json
import java.time.Instant

fun main(args: Array<String>): Unit = EngineMain.main(args)

fun Application.module() {
    // Configure database
    configureDatabase()

    // Configure serialization
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    // Configure CORS
    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
    }

    // Configure JWT Authentication
    val jwtSecret = environment.config.property("jwt.secret").getString()
    val jwtIssuer = environment.config.property("jwt.issuer").getString()
    val jwtAudience = environment.config.property("jwt.audience").getString()
    val jwtRealm = environment.config.property("jwt.realm").getString()
    val jwtExpirationMs = environment.config.property("jwt.expirationMs").getString().toLong()

    install(Authentication) {
        jwt {
            realm = jwtRealm
            verifier(
                JWT.require(Algorithm.HMAC256(jwtSecret))
                    .withAudience(jwtAudience)
                    .withIssuer(jwtIssuer)
                    .build()
            )
            validate { credential ->
                if (credential.payload.subject != null) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorResponse("UNAUTHORIZED", "Invalid or missing token", Instant.now().toString())
                )
            }
        }
    }

    // Configure error handling
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred", Instant.now().toString())
            )
        }
    }

    // Initialize repositories
    val userRepository = UserRepository()
    val postRepository = PostRepository()
    val likeRepository = LikeRepository()
    val commentRepository = CommentRepository()

    // Initialize services
    val authService = AuthService(userRepository, jwtSecret, jwtIssuer, jwtAudience, jwtExpirationMs)
    val postService = PostService(postRepository, userRepository, likeRepository, commentRepository)
    val commentService = CommentService(commentRepository, postRepository, userRepository)

    // Configure routes
    routing {
        // Swagger UI
        swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")

        route("/api/v1") {
            authRoutes(authService)
            postRoutes(postService)
            commentRoutes(commentService)
        }

        get("/health") {
            call.respond(HttpStatusCode.OK, mapOf("status" to "ok"))
        }
    }
}
