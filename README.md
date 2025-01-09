# Scala URL Shortener

A REST API for creating and managing short links. Originally built as the final project for T-Bank’s Scala course.

**Scala 3 · ZIO 2 · ZIO HTTP · Quill · PostgreSQL · Flyway**

## Quick start

Install JDK 17, sbt and Docker with the Compose plugin. From the repository root, start PostgreSQL and set a signing key before starting the API.

```bash
docker compose up -d --wait postgres
export SHORTENER_JWT_SECRET="$(openssl rand -hex 64)"
sbt run
```

In PowerShell, use these commands in the same terminal.

```powershell
docker compose up -d --wait postgres
$key = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($key)
$rng.Dispose()
$env:SHORTENER_JWT_SECRET = [Convert]::ToBase64String($key)
sbt run
```

Flyway applies migrations on startup. Open [Swagger UI](http://localhost:8080/docs) to try the API.

## Try the API

1. Send `POST /auth/register` with an email and password. Copy the `token` from the response.
2. In Swagger UI, click **Authorize**, enter the token and send `POST /links` with `{"originalUrl":"https://example.com/scala"}`.
3. Copy the `shortUrl` from the response and call `GET /short/{shortUrl}`. You’ll get the original URL as JSON. Then call `GET /links/{shortUrl}` with your token to see the updated `clicksCount`.

| Method and path | Access | Purpose |
| --- | --- | --- |
| `POST /auth/register`, `POST /auth/login` | Public | Get a JWT |
| `POST /links` | Signed-in user | Create a short link |
| `GET /links/all` | Signed-in user | List your links |
| `GET /links/{shortUrl}`, `DELETE /links/{shortUrl}` | Owner | Read or delete a link |
| `GET /short/{shortUrl}` | Public | Resolve a link and increment its counter |
| `GET /admin/users/all`, `GET /admin/users/{email}` | Admin | Inspect users |
| `POST /admin/users`, `GET /admin/links/all` | Admin | Create a user or list all links |

## Configuration

| Environment variable | Purpose |
| --- | --- |
| `SHORTENER_JWT_SECRET` | Required signing key of at least 64 bytes. JWTs expire after 24 hours |
| `SHORTENER_ADMIN_EMAIL`, `SHORTENER_ADMIN_PASSWORD` | Optional pair. Creates an administrator on first startup if the email is unused |
| `SHORTENER_DB_HOST`, `SHORTENER_DB_PORT` | PostgreSQL address. Defaults to `127.0.0.1:5432` |
| `SHORTENER_DB_NAME`, `SHORTENER_DB_USER`, `SHORTENER_DB_PASSWORD` | Database name and local credentials. Each defaults to `postgres` |

Set the admin variables before `sbt run` to try the admin endpoints. Passwords are stored as bcrypt hashes.

## Implementation

- ZIO HTTP routes parse requests and apply JWT and role checks. ZIO layers wire the HTTP, service and repository layers.
- Quill builds PostgreSQL queries. Authenticated link lookups are scoped to their owner.
- PostgreSQL increments the counter and returns the resolved link in a single `UPDATE … RETURNING` statement.
- New short IDs are generated from random UUIDs. The database enforces uniqueness, and inserts retry a bounded number of times on collisions.

## Tests

Run `sbt test` with Docker running. ZIO Test covers the utilities, and Testcontainers starts PostgreSQL for repository and API-level checks. GitHub Actions runs the test suite.
