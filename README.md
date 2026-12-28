# Spring PostgreSQL person API

A Spring Boot and PostgreSQL CRUD service with Flyway migrations and aggregate activity reporting. Changes and their activity events are written in the same transaction. Activity records contain operation names and timestamps only.

## Run locally

Install Java 25 (the current LTS release), Maven and Docker Compose.

```bash
docker compose up -d --wait
mvn test
mvn spring-boot:run
```

The Compose credentials are for local development only. Override `DATABASE_URL`, `DATABASE_USER` and `DATABASE_PASSWORD` for another PostgreSQL instance. Flyway applies migrations at startup. The API listens on port 8080.

## Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/v1/person` | Create a person using a JSON `name` |
| GET | `/api/v1/person` | List people |
| GET | `/api/v1/person/{id}` | Retrieve a person |
| PUT | `/api/v1/person/{id}` | Update the name |
| DELETE | `/api/v1/person/{id}` | Delete a person |
| GET | `/api/v1/analytics/person-activity?days=30` | Daily counts of creates, updates and deletes |

```bash
curl -X POST http://localhost:8080/api/v1/person -H 'Content-Type: application/json' -d '{"name":"Ada"}'
curl 'http://localhost:8080/api/v1/analytics/person-activity?days=7'
```

The report covers 1–365 UTC calendar days including today and fills days with no events with zeros. Events begin after migration, so earlier activity is unavailable. Names are excluded from the activity table.

## Tests and deployment

Unit tests run without a database. The PostgreSQL integration test uses Testcontainers and is skipped when Docker is unavailable. It exercises Flyway, JDBC and the HTTP endpoints. This demo has no authentication or authorization. Add access control, TLS, request limits and operational monitoring before public deployment.
