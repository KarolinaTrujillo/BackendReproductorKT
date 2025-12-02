package com.example.routes

import com.example.models.*
import com.example.repositories.ArtistRepository
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

fun Route.artistsRoutes() {
    val repo = ArtistRepository()

    route("/artistas") {
        post {
            try {
                val req = call.receive<ArtistCreateRequest>()
                val created = repo.create(req)
                call.respond(HttpStatusCode.Created, created)
            } catch (e: Exception) {
                call.application.environment.log.error("create artist", e)
                when (e) {
                    is IllegalArgumentException -> call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Validation", "message" to e.message))
                    else -> call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal", "message" to "Internal server error"))
                }
            }
        }

        get {
            val limit = call.request.queryParameters["limit"]?.toIntOrNull()
            val offset = call.request.queryParameters["offset"]?.toLongOrNull()
            val list = repo.list(limit, offset)
            call.respond(HttpStatusCode.OK, list)
        }

        get("{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(HttpStatusCode.BadRequest)
            val uuid = try { UUID.fromString(id) } catch (_: Exception) { return@get call.respond(HttpStatusCode.BadRequest) }
            val artist = repo.findById(uuid, includeAlbums = true)
            if (artist == null) call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to "Artista no encontrado"))
            else call.respond(HttpStatusCode.OK, artist)
        }

        put("{id}") {
            val id = call.parameters["id"] ?: return@put call.respond(HttpStatusCode.BadRequest)
            val uuid = try { UUID.fromString(id) } catch (_: Exception) { return@put call.respond(HttpStatusCode.BadRequest) }
            val req = call.receive<ArtistCreateRequest>()
            val updated = repo.update(uuid, req)
            if (updated == null) call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to "Artista no encontrado"))
            else call.respond(HttpStatusCode.OK, updated)
        }

        delete("{id}") {
            val id = call.parameters["id"] ?: return@delete call.respond(HttpStatusCode.BadRequest)
            val uuid = try { UUID.fromString(id) } catch (_: Exception) { return@delete call.respond(HttpStatusCode.BadRequest) }
            val deleted = repo.delete(uuid)
            if (!deleted) call.respond(HttpStatusCode.Conflict, mapOf("error" to "Conflict", "message" to "No se puede eliminar el artista: existen albumes asociados."))
            else call.respond(HttpStatusCode.OK, mapOf("message" to "Artista eliminado"))
        }
    }
}