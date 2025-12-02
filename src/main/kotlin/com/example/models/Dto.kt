package com.example.models

import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID

@Serializable
data class ArtistCreateRequest(val name: String, val genre: String? = null)

@Serializable
data class ArtistResponse(
    val id: UUID,
    val name: String,
    val genre: String? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
    val albums: List<AlbumResponse>? = null
)

@Serializable
data class AlbumCreateRequest(val title: String, val releaseYear: Int? = null, val artistId: UUID)

@Serializable
data class AlbumResponse(
    val id: UUID,
    val title: String,
    val releaseYear: Int? = null,
    val artistId: UUID,
    val createdAt: Instant,
    val updatedAt: Instant,
    val tracks: List<TrackResponse>? = null
)

@Serializable
data class TrackCreateRequest(val title: String, val duration: Int, val albumId: UUID)

@Serializable
data class TrackResponse(
    val id: UUID,
    val title: String,
    val duration: Int,
    val albumId: UUID,
    val createdAt: Instant,
    val updatedAt: Instant
)