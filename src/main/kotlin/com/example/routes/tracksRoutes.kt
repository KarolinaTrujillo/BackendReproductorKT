package com.example.routes

import com.example.models.*
import com.example.repositories.TrackRepository
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

fun Route.tracksRoutes() {
    val repo = TrackRepository()

    route("/tracks") {
        post {
            try {
                val req = call.receive<TrackCreateRequest>()
                val created = repo.create(req)
                call.respond(HttpStatusCode.Created, created)
            } catch (e: NoSuchElementException) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to (e.message ?: "Not found")))
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Validation", "message" to (e.message ?: "Invalid")))
            } catch (e: Exception) {
                call.application.environment.log.error("create track", e)
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Internal", "message" to "Internal server error"))
            }
        }

        get {
            val albumId = call.request.queryParameters["albumId"]?.let { try { UUID.fromString(it) } catch (_: Exception) { null } }
            val list = repo.list(albumId)
            call.respond(HttpStatusCode.OK, list)
        }

        get("{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(HttpStatusCode.BadRequest)
            val uuid = try { UUID.fromString(id) } catch (_: Exception) { return@get call.respond(HttpStatusCode.BadRequest) }
            val track = repo.findById(uuid)
            if (track == null) call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to "Track no encontrado"))
            else call.respond(HttpStatusCode.OK, track)
        }

        put("{id}") {
            val id = call.parameters["id"] ?: return@put call.respond(HttpStatusCode.BadRequest)
            val uuid = try { UUID.fromString(id) } catch (_: Exception) { return@put call.respond(HttpStatusCode.BadRequest) }
            val req = call.receive<TrackCreateRequest>()
            try {
                val updated = repo.update(uuid, req)
                if (updated == null) call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to "Track no encontrado"))
                else call.respond(HttpStatusCode.OK, updated)
            } catch (e: NoSuchElementException) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to (e.message ?: "Not found")))
            } catch (e: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Validation", "message" to (e.message ?: "Invalid")))
            }
        }

        delete("{id}") {
            val id = call.parameters["id"] ?: return@delete call.respond(HttpStatusCode.BadRequest)
            val uuid = try { UUID.fromString(id) } catch (_: Exception) { return@delete call.respond(HttpStatusCode.BadRequest) }
            val deleted = repo.delete(uuid)
            if (!deleted) call.respond(HttpStatusCode.NotFound, mapOf("error" to "NotFound", "message" to "Track no encontrado"))
            else call.respond(HttpStatusCode.OK, mapOf("message" to "Track eliminado"))
        }
    }
}