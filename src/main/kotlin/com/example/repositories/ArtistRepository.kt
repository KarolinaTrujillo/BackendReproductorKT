package com.example.repositories

import com.example.models.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.UUID

class ArtistRepository {
    fun create(req: ArtistCreateRequest): ArtistResponse = transaction {
        val id = Artistas.insertAndGetId { row ->
            row[Artistas.name] = req.name
            row[Artistas.genre] = req.genre
        }.value

        val row = Artistas.select { Artistas.id eq id }.single()
        mapRowToArtistResponse(row, includeAlbums = false)
    }

    fun list(limit: Int?, offset: Long?): List<ArtistResponse> = transaction {
        Artistas.selectAll()
            .limit(limit ?: 100, offset ?: 0L)
            .map { mapRowToArtistResponse(it, includeAlbums = false) }
    }

    fun findById(id: UUID, includeAlbums: Boolean = true): ArtistResponse? = transaction {
        val row = Artistas.select { Artistas.id eq id }.singleOrNull() ?: return@transaction null
        val artist = mapRowToArtistResponse(row, includeAlbums = false)
        if (includeAlbums) {
            val albums = Albumes.select { Albumes.artistId eq id }
                .map { albumRow ->
                    mapAlbumRow(albumRow, includeTracks = true)
                }
            artist.copy(albums = albums)
        } else artist
    }

    fun update(id: UUID, update: ArtistCreateRequest): ArtistResponse? = transaction {
        val updated = Artistas.update({ Artistas.id eq id }) { row ->
            row[Artistas.name] = update.name
            row[Artistas.genre] = update.genre
        }
        if (updated == 0) return@transaction null
        findById(id, includeAlbums = false)
    }

    fun delete(id: UUID): Boolean = transaction {
        // Check for child albums
        val exists = Albumes.select { Albumes.artistId eq id }.limit(1).any()
        if (exists) return@transaction false
        Artistas.deleteWhere { Artistas.id eq id } > 0
    }

    private fun mapRowToArtistResponse(row: ResultRow, includeAlbums: Boolean = false): ArtistResponse {
        val id = row[Artistas.id]
        return ArtistResponse(
            id = id,
            name = row[Artistas.name],
            genre = row[Artistas.genre],
            createdAt = row[Artistas.createdAt].toInstant(),
            updatedAt = row[Artistas.updatedAt].toInstant(),
            albums = if (includeAlbums) emptyList() else null
        )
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