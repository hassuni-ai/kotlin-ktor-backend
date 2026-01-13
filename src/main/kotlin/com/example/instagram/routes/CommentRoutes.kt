package com.example.instagram.routes

import com.example.instagram.dto.CreateCommentRequest
import com.example.instagram.dto.ErrorResponse
import com.example.instagram.service.CommentResult
import com.example.instagram.service.CommentService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.time.Instant

fun Route.commentRoutes(commentService: CommentService) {
    authenticate {
        route("/posts/{postId}/comments") {
            post {
                val userId = call.principal<JWTPrincipal>()!!.subject!!
                val postId = call.parameters["postId"]!!
                val request = call.receive<CreateCommentRequest>()

                when (val result = commentService.addComment(postId, userId, request)) {
                    is CommentResult.Success<*> -> call.respond(HttpStatusCode.Created, result.data!!)
                    is CommentResult.Error -> call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse(result.code, result.message, Instant.now().toString())
                    )
                }
            }

            get {
                val postId = call.parameters["postId"]!!
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 0
                val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 20

                when (val result = commentService.getComments(postId, page, size)) {
                    is CommentResult.Success<*> -> call.respond(HttpStatusCode.OK, result.data!!)
                    is CommentResult.Error -> call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse(result.code, result.message, Instant.now().toString())
                    )
                }
            }
        }
    }
}
