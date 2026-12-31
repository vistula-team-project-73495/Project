# Movie Collection Manager

A complete responsive web application for managing a personal movie collection. The project combines a Spring Boot REST API, persistent H2 storage, and a modern vanilla JavaScript dashboard.

## Main features

- Add, view, edit, and delete movies
- Search by title and filter by genre and watched status
- Sort by title, release year, rating, or recently added
- Track watched movies and an unwatched watchlist
- View complete movie details
- Automatically updated dashboard statistics
- Persistent file-based H2 database
- Responsive dark streaming-inspired interface

## Technology stack

- Java 17
- Spring Boot 3.2
- Maven
- Spring Web
- Spring Data JPA
- H2 Database
- Bean Validation
- JUnit 5 / Spring Boot Test / MockMvc
- HTML5, CSS3, and vanilla JavaScript

## Project architecture

The application uses a layered architecture:

- `controller` exposes REST endpoints
- `service` implements collection business logic
- `repository` provides JPA persistence
- `entity` defines the database model
- `dto` validates API input and shapes responses
- `exception` supplies consistent API error responses
- `config` seeds sample data on the first startup
- `static` contains the responsive frontend

See [architecture documentation](docs/architecture.md) and [API documentation](docs/api-documentation.md).

## Database

The application uses H2 file-based storage at `./data/moviecollection.mv.db`. Hibernate creates or updates the schema automatically. Data remains available after restarting the application. Sample movies are inserted only when the collection is empty.

## Installation

1. Install JDK 17 or newer.
2. Install Maven 3.9 or newer.
3. Clone or download this repository.
4. Open a terminal in the project directory.

## Run the application

```bash
mvn clean spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080).

## REST API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/movies` | Get all movies |
| GET | `/api/movies/{id}` | Get a movie |
| POST | `/api/movies` | Create a movie |
| PUT | `/api/movies/{id}` | Update a movie |
| DELETE | `/api/movies/{id}` | Delete a movie |
| GET | `/api/movies/search?title=matrix` | Search titles |
| GET | `/api/movies/genre/{genre}` | Filter genre |
| GET | `/api/movies/status/{status}` | Filter status |
| GET | `/api/movies/stats` | Get statistics |

Example create request:

```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{"title":"The Matrix","description":"A hacker discovers reality.","genre":"Science Fiction","releaseYear":1999,"director":"Lana Wachowski","durationMinutes":136,"personalRating":9,"status":"WATCHED"}'
```

## Tests

Run the complete test suite:

```bash
mvn clean test
```

## Screenshots

> Screenshot placeholder: Dashboard — add a screenshot after manual UI verification.
>
> Screenshot placeholder: Movie collection — add a screenshot after manual UI verification.

## Team members

- Team Member 1: [Name and contribution]
- Team Member 2: [Name and contribution]

## Repository and deployment

- GitHub repository: [Repository URL placeholder]
- Deployment URL: [Deployment URL placeholder]
