package com.example.instagram.routes

import com.example.instagram.dto.CreatePostRequest
import com.example.instagram.dto.ErrorResponse
import com.example.instagram.service.PostResult
import com.example.instagram.service.PostService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.time.Instant

fun Route.postRoutes(postService: PostService) {
    authenticate {
        route("/posts") {
            post {
                val userId = call.principal<JWTPrincipal>()!!.subject!!
                val request = call.receive<CreatePostRequest>()

                when (val result = postService.createPost(userId, request)) {
                    is PostResult.Success<*> -> call.respond(HttpStatusCode.Created, result.data!!)
                    is PostResult.Error -> call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse(result.code, result.message, Instant.now().toString())
                    )
                }
            }

            get {
                val userId = call.principal<JWTPrincipal>()!!.subject!!
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 0
                val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 10

                when (val result = postService.getFeed(userId, page, size)) {
                    is PostResult.Success<*> -> call.respond(HttpStatusCode.OK, result.data!!)
                    is PostResult.Error -> call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse(result.code, result.message, Instant.now().toString())
                    )
                }
            }

            get("/{postId}") {
                val userId = call.principal<JWTPrincipal>()!!.subject!!
                val postId = call.parameters["postId"]!!

                when (val result = postService.getPost(postId, userId)) {
                    is PostResult.Success<*> -> call.respond(HttpStatusCode.OK, result.data!!)
                    is PostResult.Error -> call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse(result.code, result.message, Instant.now().toString())
                    )
                }
            }

            delete("/{postId}") {
                val userId = call.principal<JWTPrincipal>()!!.subject!!
                val postId = call.parameters["postId"]!!

                when (val result = postService.deletePost(postId, userId)) {
                    is PostResult.Success<*> -> call.respond(HttpStatusCode.NoContent)
                    is PostResult.Error -> {
                        val status = when (result.code) {
                            "NOT_FOUND" -> HttpStatusCode.NotFound
                            "FORBIDDEN" -> HttpStatusCode.Forbidden
                            else -> HttpStatusCode.BadRequest
                        }
                        call.respond(status, ErrorResponse(result.code, result.message, Instant.now().toString()))
                    }
                }
            }

            post("/{postId}/like") {
                val userId = call.principal<JWTPrincipal>()!!.subject!!
                val postId = call.parameters["postId"]!!

                when (val result = postService.likePost(postId, userId)) {
                    is PostResult.Success<*> -> call.respond(HttpStatusCode.OK, result.data!!)
                    is PostResult.Error -> {
                        val status = when (result.code) {
                            "NOT_FOUND" -> HttpStatusCode.NotFound
                            "CONFLICT" -> HttpStatusCode.Conflict
                            else -> HttpStatusCode.BadRequest
                        }
                        call.respond(status, ErrorResponse(result.code, result.message, Instant.now().toString()))
                    }
                }
            }

            delete("/{postId}/like") {
                val userId = call.principal<JWTPrincipal>()!!.subject!!
                val postId = call.parameters["postId"]!!

                when (val result = postService.unlikePost(postId, userId)) {
                    is PostResult.Success<*> -> call.respond(HttpStatusCode.OK, result.data!!)
                    is PostResult.Error -> call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse(result.code, result.message, Instant.now().toString())
                    )
                }
            }
        }
    }
}
