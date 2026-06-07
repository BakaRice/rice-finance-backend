# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./gradlew build

# Run locally (requires PostgreSQL)
docker compose up --build

# Run tests
./gradlew test

# Build fat JAR (without running tests)
./gradlew bootJar -x test
```

## Architecture

### Stack
Java 21, Spring Boot 3.3.5, PostgreSQL, Spring Security, JPA, JWT (jjwt 0.12.6).

### Layered structure
```
com.ricefinance.backend
├── config/        # Security (stateless, JWT filter), Web (argument resolvers)
├── auth/          # Register/login/refresh/logout, JWT + hashed refresh tokens
├── user/          # User entity, DTO, repository
├── sync/          # Multi-device sync: GET /changes?since= & POST /push
├── domain/        # 5 entities: AssetAccount, LiabilityAccount, NetWorthSnapshot, SnapshotItem, Report
└── common/        # ApiException + @RestControllerAdvice handler
```

### Sync model (core feature)
All syncable entities share a common pattern:
- **`client_uid`** — client-generated immutable ID, unique per user (`unique(user_id, client_uid)`)
- **`version`** — optimistic lock, incremented on each apply()
- **`client_updated_at`** — client's last-modified timestamp
- **`deleted_at`** — soft delete (logical, not physical)

**Changes pull** (`GET /sync/changes?since=`): queries all 5 entity tables for `updatedAt > since`, returns active records + deletion markers separately so the client can prune locally.

**Changes push** (`POST /sync/push`): batch upsert with conflict detection. `isConflict()` rejects a single item if client's version/`clientUpdatedAt` is stale relative to server, but other items in the batch still succeed. Conflicts are returned in the response for the client to resolve.

### Auth
- Access token (JWT, short-lived, configurable minutes) — stateless, no server-side storage
- Refresh token (random 48 bytes, SHA-256 hashed in DB, configurable days) — rotated on each use (old token revoked)
- DB stores only the hash, never the raw refresh token value
- Emails are normalized: `trim().toLowerCase()`; default base currency is `CNY`

### Domain entities
| Entity | Key fields |
|--------|-----------|
| AssetAccount | type, platform, currency, amount, shareCount, risk, liquidity |
| LiabilityAccount | type, currency, amount, dueDate |
| NetWorthSnapshot | snapshotDate, totalAssets, totalLiabilities, netWorth |
| SnapshotItem | links to snapshot via `snapshotClientUid`, sourceName, category, isLiability |
| Report | title, reportType, markdown, summaryJson (jsonb) |

SnapshotItem has no conflict check — always overwrites. It requires the parent snapshot to exist server-side before accepting.

### Database
- All PKs are UUIDs generated server-side
- All timestamps are `timestamptz` (UTC — Hibernate configured with `time_zone: UTC`)
- `decimal(20,4)` for amounts — JSON serialized as strings to avoid floating point precision loss
- `ddl-auto: validate` — schema managed by `schema.sql` (not Hibernate auto-DDL)
- Sync-query indexes on `(user_id, updated_at, deleted_at)` per entity

### Configuration
All externalized via Spring `@ConfigurationProperties`:
- JWT: `app.jwt.secret`, `app.jwt.access-token-minutes`, `app.jwt.refresh-token-days`
- DB: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` env vars (defaults in `application.yml`)
