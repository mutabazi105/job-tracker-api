# Job Tracker API

A small REST API to track job applications: company, job title, location,
status, applied date, deadline, notes and contact.

This is a learning project by Bernard Turikumana, built with AI assistance.
The goal is to practise clean Java backend development and to be able to
explain every layer in an interview. All data in examples is fictional.

## Tech stack

- Java 21, Spring Boot 3.4 (Web, Data JPA, Validation)
- PostgreSQL 16
- Maven, Docker Compose
- JUnit 5, Mockito, MockMvc
- OpenAPI / Swagger UI (springdoc)

## Architecture

```
controller  ->  service  ->  repository  ->  PostgreSQL
   DTOs          business      Spring Data JPA
  validation     rules
```

- `controller` – HTTP endpoints, request validation, status codes
- `service` – business rules (for example: deadline must not be before applied date)
- `repository` – database access with Spring Data JPA
- `model` – JPA entity and status enum
- `dto` – request/response records, so the entity is never exposed directly
- `exception` – one global error format for 400 and 404 responses

## How to run

Requirements: Java 21, Maven, Docker.

```bash
docker compose up -d        # start PostgreSQL
mvn spring-boot:run         # start the API on http://localhost:8080
```

Swagger UI: http://localhost:8080/swagger-ui.html

Run tests:

```bash
mvn test
```

## API examples

Create an application:

```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{
    "company": "Example GmbH",
    "title": "Java Developer",
    "location": "Hannover",
    "status": "APPLIED",
    "appliedDate": "2026-12-21",
    "deadline": "2027-01-15",
    "notes": "Example data only",
    "contact": "recruiting@example.com"
  }'
```

List applications, optionally filtered by status
(`SAVED`, `APPLIED`, `INTERVIEW`, `OFFER`, `REJECTED`, `WITHDRAWN`)
and/or searched by company name (case-insensitive, partial match).
The list is paginated: `page` starts at 0 (default 0) and `size`
defaults to 20, maximum 100:

```bash
curl "http://localhost:8080/api/applications?status=APPLIED"
curl "http://localhost:8080/api/applications?company=example"
curl "http://localhost:8080/api/applications?status=APPLIED&company=example"
curl "http://localhost:8080/api/applications?page=0&size=20"
curl http://localhost:8080/api/applications/stats   # total + count per status
curl "http://localhost:8080/api/applications/upcoming-deadlines?days=14"
curl http://localhost:8080/api/applications/1
curl -X DELETE http://localhost:8080/api/applications/1
```

Update with `PUT /api/applications/{id}` using the same JSON body as create.

Change only the status (for example after an interview invitation):

```bash
curl -X PATCH http://localhost:8080/api/applications/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "INTERVIEW"}'
```

## Learning notes

- Why DTO records? The API contract stays stable even if the database entity changes.
- Why a service layer? Business rules belong in one place, not in the controller.
- Why `@Transactional(readOnly = true)` on reads? It tells JPA no changes will happen.
- Validation happens twice on purpose: annotations for field format,
  service checks for rules that compare two fields.
- Tests: service tests mock the repository; controller tests use MockMvc
  and mock the service, so no database is needed to run them.
- Search by company uses a Spring Data derived query
  (`findByCompanyContainingIgnoreCase...`), so no SQL string is written by hand;
  the service trims the search text and treats a blank search as no filter.
- Pagination: the repository methods take a `Pageable` and return a `Page`,
  so the database returns only one page instead of every application.
  The service validates `page`/`size` first, so a bad value is a clear
  400 error instead of a database problem.
- Statistics: `GET /api/applications/stats` counts applications per status
  with a Spring Data derived query (`countByStatus`). The service loops over
  every status value, so statuses with no applications still appear with 0.
- Upcoming deadlines: `GET /api/applications/upcoming-deadlines?days=14`
  (default 14, maximum 90) lists applications whose deadline is today or
  within the next `days` days, soonest first. Rejected and withdrawn
  applications are excluded, because their deadlines no longer need action.
  It uses one derived query (`findByDeadlineBetweenAndStatusNotIn...`),
  so the database does the filtering and sorting.

- Status update: `PATCH /api/applications/{id}/status` changes only the
  status, so the client does not have to send the whole application again
  like with `PUT`. A missing status is a 400 validation error, and an
  unknown id is a 404, the same error format as the other endpoints.

## Next steps

- Authentication with Spring Security
- Flyway database migrations instead of `ddl-auto: update`

## Continuous integration

GitHub Actions (`.github/workflows/ci.yml`) runs `mvn test` with Java 21
on every push to `main` and on pull requests.
