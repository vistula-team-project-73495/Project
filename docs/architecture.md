# Architecture

## Overview

Movie Collection Manager follows a conventional Spring Boot layered architecture. The browser loads a static dashboard and communicates with the backend through JSON REST requests.

## Request flow

1. The user interacts with HTML controls in `static/index.html`.
2. `static/js/app.js` performs `fetch()` calls to `/api/movies`.
3. `MovieController` validates HTTP input and delegates to `MovieService`.
4. `MovieService` applies collection rules and uses `MovieRepository`.
5. `MovieRepository` maps the `Movie` entity to H2 through Spring Data JPA.
6. JPA responses are converted to DTO records and returned as JSON.
7. The frontend renders cards, dialogs, filters, statistics, and error messages.

## Layers

- **Presentation:** HTML, CSS, JavaScript, and REST controllers
- **Application:** service methods for CRUD, search, filtering, and statistics
- **Domain:** JPA `Movie` entity and `WatchStatus`
- **Persistence:** Spring Data JPA repository
- **Cross-cutting:** Bean Validation and global exception handling

## Persistence

The H2 database is configured in file mode. Hibernate maintains the schema and records remain on disk across application restarts. Sample records are only seeded when the collection has no movies.
