# Country Border Path

A Spring Boot service that calculates a **land route** between two countries from the
[mledoze countries dataset](https://github.com/mledoze/countries). Given two
[cca3](https://en.wikipedia.org/wiki/ISO_3166-1_alpha-3) country codes it returns the shortest
chain of border crossings, or HTTP 400 when no land route exists.

```
GET /routing/CZE/ITA  ->  { "route": ["CZE", "AUT", "ITA"] }
```

## How it works

1. **Import** — `POST /countries/import` downloads the latest dataset and stores the raw countries
   in PostgreSQL (`country` table).
2. **Rebuild graph** — `POST /countries/graph/rebuild` transforms the raw data into a BFS-optimized
   graph (`country_node` + undirected `country_edge` tables) using Spring Data / Hibernate. The
   persisted graph is replaced **inside a single transaction**, and the in-memory search snapshot is
   swapped **only after that transaction commits** — so a failed build never touches the live graph
   and routing never observes a half-built state.
3. **Route** — `GET /routing/{origin}/{destination}` runs **breadth-first search** over an in-memory
   adjacency map (loaded from the active graph and refreshed on every rebuild), so each request is
   O(Nodes+Edges) and never hits the database.

## Tech

- Java 25, Spring Boot 4
- Maven
- Spring Data JPA / Hibernate
- PostgreSQL
- Liquibase (schema migrations)
- Lombok
- Spotless (google-java-format)
- Docker / Docker Compose

## Endpoints

| Method | Path                                | Description                              | Errors |
|--------|-------------------------------------|------------------------------------------|--------|
| POST   | `/countries/import`                 | Download dataset into the DB             | 502 if the dataset can't be fetched |
| POST   | `/countries/graph/rebuild`          | Build graph + atomically swap it in      | |
| GET    | `/routing/{origin}/{destination}`   | Shortest land route (list of cca3 codes) | 400 no route / unknown code, 409 graph not built |
| GET    | `/actuator/health`                  | Liveness / readiness                     | |

Sample requests live in [examples.http](./examples.http).

## Prerequisites

- JDK 25
- Docker (for PostgreSQL, and for the optional all-in-container run)

## Build & run

### 1. PostgreSQL in a container + the app locally

Start the database:

- Linux/macOS: `docker compose -f ./docker-compose/docker-compose.yml up db`
- Windows PS: `docker compose -f .\docker-compose\docker-compose.yml up db`

Then run the app with the `local` profile (points at `localhost:5432`):

- Linux/macOS: `export SPRING_PROFILES_ACTIVE=local && ./mvnw spring-boot:run`
- Windows PS: `$env:SPRING_PROFILES_ACTIVE="local"; .\mvnw.cmd spring-boot:run`

Or just run it from IntelliJ IDEA with the `local` profile active.

### 2. Everything in Docker Compose

```
./mvnw clean package
docker compose -f ./docker-compose/docker-compose.yml up --build
```

### First-time usage

```
curl -X POST localhost:8080/countries/import
curl -X POST localhost:8080/countries/graph/rebuild
curl localhost:8080/routing/CZE/ITA
# {"route":["CZE","AUT","ITA"]}
```

## Tests

```
./mvnw test
```

Unit tests cover the BFS algorithm and the routing endpoint. An integration test
(`GraphRebuildIntegrationTest`) uses **Testcontainers** to spin up a real PostgreSQL and exercise the
full import → rebuild → route flow, so **Docker must be running** for `./mvnw verify`.

## Notes & possible upgrades

- The in-memory BFS over a persisted graph is far faster than recursive SQL and keeps the request
  path DB-free; the persisted graph gives durability plus the rebuild/swap workflow.
- `imported_at`, `region`, `area`, etc. are kept on the raw `country` table for future filtering
  (e.g. restrict routes to independent countries).
- In a real deployment the admin endpoints (`/countries/**`) should be secured (auth / network
  policy) and the import could be scheduled to refresh periodically.
