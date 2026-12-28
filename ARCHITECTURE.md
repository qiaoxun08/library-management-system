# Architecture

## Runtime shape

The repository contains two deployable applications:

- `library-system/` — Spring Boot API, security, persistence, and domain services.
- `vue-frontend/` — Vue 3 interface for administrators, librarians, and readers.

`sql/` contains schema migrations and synthetic fixtures. `docker-compose.yml` provides a local deployment path.

## Backend boundaries

- `config/` owns security, CORS, XSS, rate limiting, OpenAPI, and exception behavior.
- `controller/` exposes HTTP endpoints and maps DTOs.
- `service/` owns business rules and transaction boundaries.
- `mapper/` owns database access.
- `entity/` and `dto/` separate persistence records from request/response contracts.
- `annotation/` and `aspect/` implement permission checks and operation logging.
- `handler/` and `util/` contain focused cross-cutting helpers.

## Frontend boundaries

- `src/api/` centralizes API clients.
- `src/views/admin`, `views/librarian`, and `views/reader` separate role experiences.
- `src/i18n/` owns localization.
- `src/styles/` owns theme and presentation.

## Trust boundaries

- Authentication uses JWT.
- Authorization uses RBAC and fine-grained permission annotations.
- Sensitive fields use field-level encryption helpers.
- Operation logs capture administrative actions.
- Secrets come from environment variables and are not committed.

## Verification

The project combines unit tests, Testcontainers integration tests, frontend production builds, Docker deployment, and database migration scripts. Changes should keep role behavior, API contracts, and migration order intact.
