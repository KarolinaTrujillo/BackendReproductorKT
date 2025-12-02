# Ktor Music Catalog

Proyecto minimalista (Ktor + Exposed) para un catálogo musical (Artistas → Álbumes → Tracks). Entrega lista en zip.

## Estructura
Se mantiene la estructura solicitada en el enunciado.

## Migración
Crear la BD y ejecutar la migración:
```bash
createdb ku_db
psql $DATABASE_URL -f db/migrations/init.sql
```
`DATABASE_URL` ejemplo: `postgresql://postgres:postgres@localhost:5432/ku_db`

## Configuración
Editar `src/main/resources/application.conf` para ajustar `database.url`, `user`, `password` o sobreescribir con variables de entorno según tu preferencia.

## Ejecutar
```bash
./gradlew run
```

## Mapping camelCase <-> snake_case
La API acepta y devuelve JSON en **camelCase** (ej: `artistId`, `releaseYear`, `createdAt`). Las columnas en la BD están en **snake_case** (`artist_id`, `release_year`, `created_at`). El mapping se realiza manualmente en los repositorios. Ejemplo SQL para seleccionar con alias:

```sql
SELECT id, name, genre, created_at AS \"createdAt\", updated_at AS \"updatedAt\" FROM artistas LIMIT 1;
```

## Postman
Importar `postman_collection.json`. Configurar `{{base_url}}` y ejecutar las 4 peticiones claves. Se espera que las respuestas `201` contengan `id` en el body.

## Ejemplos de payloads y respuestas
Request `POST /api/artistas`:
```json
{ "name": "Artista Test Evaluador", "genre": "Rock Académico" }
```
Response 201:
```json
{
  "id": "uuid",
  "name": "Artista Test Evaluador",
  "genre": "Rock Académico",
  "createdAt": "2025-11-30T...Z",
  "updatedAt": "2025-11-30T...Z"
}
```

Request `POST /api/albumes`:
```json
{ "title": "Album de Prueba", "releaseYear": 2024, "artistId": "uuid-del-artista" }
```
Response 201 similar (con `id`, `artistId`).

Request `POST /api/tracks`:
```json
{ "title": "Track Final de Calificación", "duration": 240, "albumId": "uuid-del-album" }
```
Response 201 similar (con `duration`, `albumId`).

GET `/api/artistas/:id` devuelve artista con `albums` array; cada album incluye `tracks`.