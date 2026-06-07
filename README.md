# Rice Finance Backend

Self-hosted backend for RiceFinance multi-device sync.

## Stack

- Java 21
- Spring Boot 3
- PostgreSQL
- Plain `schema.sql` for local-first database setup
- JWT access token + hashed refresh token

## Run Locally

Start PostgreSQL:

```bash
docker run --name rice-postgres \
  -e POSTGRES_USER=rice \
  -e POSTGRES_PASSWORD=rice123456 \
  -e POSTGRES_DB=rice_finance \
  -p 5432:5432 \
  -v rice-postgres-data:/var/lib/postgresql/data \
  -d postgres:17.10
```

Run the backend in Docker:

```bash
docker compose up --build
```

Or run the backend on your host machine with the default config in `src/main/resources/application.yml`.

The API listens on `http://localhost:8080/api/v1`.

## Main Endpoints

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `GET /api/v1/me`
- `GET /api/v1/sync/changes?since=2026-06-07T00:00:00Z`
- `POST /api/v1/sync/push`

Amounts are encoded as JSON strings to avoid floating point precision loss.
