package com.example.repositories

import com.example.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

class TrackRepository {
    fun create(req: TrackCreateRequest): TrackResponse = transaction {
        // Validate album exists
        val albumExists = Albumes.select { Albumes.id eq req.albumId }.limit(1).any()
        if (!albumExists) throw NoSuchElementException("Album not found")
        if (req.duration <= 0) throw IllegalArgumentException("duration must be > 0")

        val id = Tracks.insertAndGetId { row ->
            row[Tracks.title] = req.title
            row[Tracks.duration] = req.duration
            row[Tracks.albumId] = req.albumId
        }.value

        Tracks.select { Tracks.id eq id }.single().let {
            TrackResponse(
                id = it[Tracks.id],
                title = it[Tracks.title],
                duration = it[Tracks.duration],
                albumId = it[Tracks.albumId],
                createdAt = it[Tracks.createdAt].toInstant(),
                updatedAt = it[Tracks.updatedAt].toInstant()
            )
        }
    }

    fun list(albumId: UUID?): List<TrackResponse> = transaction {
        val query = if (albumId != null) Tracks.select { Tracks.albumId eq albumId } else Tracks.selectAll()
        query.map {
            TrackResponse(
                id = it[Tracks.id],
                title = it[Tracks.title],
                duration = it[Tracks.duration],
                albumId = it[Tracks.albumId],
                createdAt = it[Tracks.createdAt].toInstant(),
                updatedAt = it[Tracks.updatedAt].toInstant()
            )
        }
    }

    fun findById(id: UUID): TrackResponse? = transaction {
        val row = Tracks.select { Tracks.id eq id }.singleOrNull() ?: return@transaction null
        TrackResponse(
            id = row[Tracks.id],
            title = row[Tracks.title],
            duration = row[Tracks.duration],
            albumId = row[Tracks.albumId],
            createdAt = row[Tracks.createdAt].toInstant(),
            updatedAt = row[Tracks.updatedAt].toInstant()
        )
    }

    fun update(id: UUID, req: TrackCreateRequest): TrackResponse? = transaction {
        val updated = Tracks.update({ Tracks.id eq id }) { row ->
            row[Tracks.title] = req.title
            row[Tracks.duration] = req.duration
            row[Tracks.albumId] = req.albumId
        }
        if (updated == 0) return@transaction null
        findById(id)
    }

    fun delete(id: UUID): Boolean = transaction {
        Tracks.deleteWhere { Tracks.id eq id } > 0
    }
}