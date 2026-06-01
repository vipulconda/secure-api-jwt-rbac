# secure-api-jwt-rbac

Spring Boot REST API demonstrating **JWT authentication** and **role-based access control** (`ADMIN` / `USER`) with PostgreSQL and Docker.

Patterns inspired by enterprise employee platforms (stateless auth, JPA, secured admin routes) — simplified for clarity and interviews.

## Architecture

```
Client → POST /api/auth/login → JWT
Client → Bearer JWT → SecurityFilter → @PreAuthorize endpoints
```

| Role | Access |
|------|--------|
| Public | Register, login |
| USER | Own profile, own tasks |
| ADMIN | All users, role changes, all tasks |

## Tech choices

| Choice | Why |
|--------|-----|
| Spring Boot 3.2 + Security 6 | Industry-standard Java stack |
| JWT (jjwt) | Stateless API auth |
| PostgreSQL | Relational data + JPA |
| Role enum | Clear RBAC demo without over-engineering permissions |
| Docker Compose | One-command local run |

## Quick start

```bash
docker compose up --build
```

Seeded accounts (demo only):

| Email | Password | Role |
|-------|----------|------|
| admin@demo.local | Admin123! | ADMIN |
| user@demo.local | User123! | USER |

### Example requests

```bash
# Login
curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@demo.local","password":"Admin123!"}'

# Profile (replace TOKEN)
curl -s http://localhost:8080/api/me/profile -H "Authorization: Bearer TOKEN"

# Admin list users
curl -s http://localhost:8080/api/admin/users -H "Authorization: Bearer TOKEN"

# User gets 403 on admin route
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer USER_TOKEN"
```

## API

| Method | Path | Auth |
|--------|------|------|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/me/profile` | JWT |
| GET | `/api/admin/users` | ADMIN |
| POST | `/api/admin/users/{id}/role` | ADMIN |
| CRUD | `/api/tasks` | JWT (own tasks; ADMIN sees all) |

## Tests

```bash
mvn test
```

## Local dev (without Docker)

Start PostgreSQL, then:

```bash
export JWT_SECRET=local-dev-secret-at-least-32-characters
mvn spring-boot:run
```
