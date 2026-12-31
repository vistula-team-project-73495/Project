# REST API Documentation

Base URL: `http://localhost:8080/api/movies`

All successful responses use JSON. Errors use an `ApiError` object with `timestamp`, `status`, `error`, `message`, and `validationErrors`.

## Endpoints

### Get all movies

`GET /api/movies`

### Get a movie

`GET /api/movies/{id}`

### Create a movie

`POST /api/movies`

```json
{
  "title": "Dune",
  "description": "A noble family becomes entangled in a dangerous desert world.",
  "genre": "Science Fiction",
  "releaseYear": 2021,
  "director": "Denis Villeneuve",
  "durationMinutes": 155,
  "personalRating": 9,
  "status": "UNWATCHED"
}
```

### Update a movie

`PUT /api/movies/{id}`

Use the same JSON shape as create.

### Delete a movie

`DELETE /api/movies/{id}`

Returns `204 No Content`.

### Search titles

`GET /api/movies/search?title=dune`

### Filter by genre

`GET /api/movies/genre/Science%20Fiction`

### Filter by status

`GET /api/movies/status/WATCHED`

Accepted status values are `WATCHED` and `UNWATCHED`.

### Get statistics

`GET /api/movies/stats`

```json
{
  "totalMovies": 5,
  "watchedMovies": 3,
  "unwatchedMovies": 2,
  "averageRating": 9.0
}
```
