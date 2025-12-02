package com.example.repositories

import com.example.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

class AlbumRepository {
    fun create(req: AlbumCreateRequest): AlbumResponse = transaction {
        // Validate artist exists
        val artistExists = Artistas.select { Artistas.id eq req.artistId }.limit(1).any()
        if (!artistExists) throw NoSuchElementException("Artist not found")

        val id = Albumes.insertAndGetId { row ->
            row[Albumes.title] = req.title
            row[Albumes.releaseYear] = req.releaseYear
            row[Albumes.artistId] = req.artistId
        }.value

        Albumes.select { Albumes.id eq id }.single().let { mapAlbumRow(it, includeTracks = false) }
    }

    fun list(artistId: UUID?, year: Int?): List<AlbumResponse> = transaction {
        var query: Query = Albumes.selectAll()
        if (artistId != null) query = Albumes.select { Albumes.artistId eq artistId }
        if (year != null) query = Albumes.select { Albumes.releaseYear eq year }
        query.map { mapAlbumRow(it, includeTracks = false) }
    }

    fun findById(id: UUID, includeTracks: Boolean = true): AlbumResponse? = transaction {
        val row = Albumes.select { Albumes.id eq id }.singleOrNull() ?: return@transaction null
        mapAlbumRow(row, includeTracks)
    }

    fun update(id: UUID, req: AlbumCreateRequest): AlbumResponse? = transaction {
        // If changing artistId, validate exists
        val updated = Albumes.update({ Albumes.id eq id }) { row ->
            row[Albumes.title] = req.title
            row[Albumes.releaseYear] = req.releaseYear
            row[Albumes.artistId] = req.artistId
        }
        if (updated == 0) return@transaction null
        findById(id, includeTracks = false)
    }

    fun delete(id: UUID): Boolean = transaction {
        val hasTracks = Tracks.select { Tracks.albumId eq id }.limit(1).any()
        if (hasTracks) return@transaction false
        Albumes.deleteWhere { Albumes.id eq id } > 0
    }

    private fun mapAlbumRow(row: ResultRow, includeTracks: Boolean = false): AlbumResponse {
        val id = row[Albumes.id]
        val tracks = if (includeTracks) {
            Tracks.select { Tracks.albumId eq id }
                .map { trackRow ->
                    TrackResponse(
                        id = trackRow[Tracks.id],
                        title = trackRow[Tracks.title],
                        duration = trackRow[Tracks.duration],
                        albumId = trackRow[Tracks.albumId],
                        createdAt = trackRow[Tracks.createdAt].toInstant(),
                        updatedAt = trackRow[Tracks.updatedAt].toInstant()
                    )
                }
        } else null

        return AlbumResponse(
            id = id,
            title = row[Albumes.title],
            releaseYear = row[Albumes.releaseYear],
            artistId = row[Albumes.artistId],
            createdAt = row[Albumes.createdAt].toInstant(),
            updatedAt = row[Albumes.updatedAt].toInstant(),
            tracks = tracks
        )
    }
}