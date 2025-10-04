package com.example

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.http.*
import kotlinx.serialization.Serializable

fun main() {
    embeddedServer(Netty, port = 8080, module = Application::module).start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json()
    }

    routing {
        get("/") {
            call.respond(mapOf("message" to "Ktor server is running!"))
        }

        // ==== Модель данных ====
        @Serializable
        data class User(val id: Int, val name: String)

        val users = mutableListOf(
            User(1, "Alice"),
            User(2, "Bob")
        )

        // ==== GET: получить всех пользователей ====
        get("/users") {
            call.respond(users)
        }

        // ==== GET: получить пользователя по id ====
        get("/users/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid or missing ID"))
                return@get
            }
            val user = users.find { it.id == id }
            if (user == null) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
            } else {
                call.respond(user)
            }
        }

        // ==== POST: добавить пользователя ====
        post("/users") {
            try {
                val newUser = call.receive<User>()
                if (users.any { it.id == newUser.id }) {
                    call.respond(HttpStatusCode.Conflict, mapOf("error" to "User with this ID already exists"))
                } else {
                    users.add(newUser)
                    call.respond(HttpStatusCode.Created, newUser)
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request body"))
            }
        }

        // ==== DELETE: удалить пользователя ====
        delete("/users/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid or missing ID"))
                return@delete
            }
            val removed = users.removeIf { it.id == id }
            if (removed) {
                call.respond(HttpStatusCode.OK, mapOf("message" to "User deleted"))
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
            }
        }
    }
}
