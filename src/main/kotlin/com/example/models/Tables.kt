package com.example.models

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

object Artistas : Table("artistas") {
    val id = uuid("id").primaryKey().clientDefault { java.util.UUID.randomUUID() }
    val name = text("name")
    val genre = text("genre").nullable()
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}

object Albumes : Table("albumes") {
    val id = uuid("id").primaryKey().clientDefault { java.util.UUID.randomUUID() }
    val title = text("title")
    val releaseYear = integer("release_year").nullable()
    val artistId = uuid("artist_id").references(Artistas.id, onDelete = org.jetbrains.exposed.sql.ReferenceOption.RESTRICT, onUpdate = org.jetbrains.exposed.sql.ReferenceOption.CASCADE)
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}

object Tracks : Table("tracks") {
    val id = uuid("id").primaryKey().clientDefault { java.util.UUID.randomUUID() }
    val title = text("title")
    val duration = integer("duration")
    val albumId = uuid("album_id").references(Albumes.id, onDelete = org.jetbrains.exposed.sql.ReferenceOption.RESTRICT, onUpdate = org.jetbrains.exposed.sql.ReferenceOption.CASCADE)
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}