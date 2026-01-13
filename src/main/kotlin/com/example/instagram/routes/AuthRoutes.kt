package com.example.instagram.routes

import com.example.instagram.dto.ErrorResponse
import com.example.instagram.dto.LoginRequest
import com.example.instagram.dto.RegisterRequest
import com.example.instagram.service.AuthResult
import com.example.instagram.service.AuthService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.time.Instant

fun Route.authRoutes(authService: AuthService) {
    route("/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()

            when (val result = authService.register(request)) {
                is AuthResult.Success<*> -> call.respond(HttpStatusCode.Created, result.data!!)
                is AuthResult.Error -> call.respond(
                    HttpStatusCode.Conflict,
                    ErrorResponse(result.code, result.message, Instant.now().toString())
                )
            }
        }

        post("/login") {
            val request = call.receive<LoginRequest>()

            when (val result = authService.login(request)) {
                is AuthResult.Success<*> -> call.respond(HttpStatusCode.OK, result.data!!)
                is AuthResult.Error -> call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorResponse(result.code, result.message, Instant.now().toString())
                )
            }
        }
    }
}
