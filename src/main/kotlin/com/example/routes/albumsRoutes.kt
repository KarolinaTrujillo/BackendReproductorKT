package com.example.routes

import com.example.models.*
import com.example.repositories.AlbumRepository
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

fun Route.albumsRoutes() {
    val repo = AlbumRepository()

    route("/albumes") {
        post {
            try {
                val req = call.receive<AlbumCreateRequest>()
                val created = repo.create(req)
                call.respond(HttpStatusCode.Created, created)
            } catch (e: NoSuchElementException) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to (e.message ?: "Not found")))
            } catch (e: Exception) {
                call.application.environment.log.error("create album", e)
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal", "message" to "Internal server error"))
            }
        }

        get {
            val artistId = call.request.queryParameters["artistId"]?.let { try { UUID.fromString(it) } catch (_: Exception) { null } }
            val year = call.request.queryParameters["year"]?.toIntOrNull()
            val list = repo.list(artistId, year)
            call.respond(HttpStatusCode.OK, list)
        }

        get("{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(HttpStatusCode.BadRequest)
            val uuid = try { UUID.fromString(id) } catch (_: Exception) { return@get call.respond(HttpStatusCode.BadRequest) }
            val album = repo.findById(uuid, includeTracks = true)
            if (album == null) call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to "Album no encontrado"))
            else call.respond(HttpStatusCode.OK, album)
        }

        put("{id}") {
            val id = call.parameters["id"] ?: return@put call.respond(HttpStatusCode.BadRequest)
            val uuid = try { UUID.fromString(id) } catch (_: Exception) { return@put call.respond(HttpStatusCode.BadRequest) }
            val req = call.receive<AlbumCreateRequest>()
            try {
                val updated = repo.update(uuid, req)
                if (updated == null) call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to "Album no encontrado"))
                else call.respond(HttpStatusCode.OK, updated)
            } catch (e: NoSuchElementException) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to (e.message ?: "Not found")))
            }
        }

        delete("{id}") {
            val id = call.parameters["id"] ?: return@delete call.respond(HttpStatusCode.BadRequest)
            val uuid = try { UUID.fromString(id) } catch (_: Exception) { return@delete call.respond(HttpStatusCode.BadRequest) }
            val deleted = repo.delete(uuid)
            if (!deleted) call.respond(HttpStatusCode.Conflict, mapOf("error" to "Conflict", "message" to "No se puede eliminar el album: existen tracks asociados."))
            else call.respond(HttpStatusCode.OK, mapOf("message" to "Album eliminado"))
        }
    }
}