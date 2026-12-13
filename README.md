# JwtTestProject

A minimal Spring Boot backend demonstrating **JWT authentication** with **refresh tokens**, per-device **session management**, and **Swagger UI** docs. Data is stored in MongoDB. The whole stack runs in Docker with one command.

## Features

- Register / login with BCrypt-hashed passwords
- Short-lived access tokens (default 1 hour) and long-lived refresh tokens (default 30 days)
- Refresh token rotation: every refresh issues a new refresh token and invalidates the old one
- Sessions tied to a device model + timezone; a mismatch on refresh kills the session
- Logout, list active sessions, and revoke other sessions
- Stateless security via Spring Security + custom JWT filter
- Swagger UI with an "Authorize" button for bearer tokens

## Tech stack

Java 21 · Spring Boot · Spring Security · Spring Data MongoDB · jjwt · springdoc-openapi · Gradle · Docker

## Quick start (Docker)

You only need [Docker](https://docs.docker.com/get-docker/) with Compose.

```bash
# 1. Create your .env with a random JWT secret
echo "JWT_SECRET=$(replace-this-with-your-own-random-secret-at-least-32-characters)" > .env

# 2. Build and start the app + MongoDB
docker compose up --build
```

Then open:

- API: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>

Useful commands:

```bash
docker compose up --build -d   # run in the background
docker compose logs -f app     # follow app logs
docker compose down            # stop everything (data is kept)
docker compose down -v         # stop and delete the database volume
```

After changing code, run `docker compose up --build` again to rebuild the image.

### Configuration

Set these in `.env` (see `.env.example`) or in the `environment:` section of `docker-compose.yml`.

| Variable                    | Default                  | Description                      |
|-----------------------------|--------------------------|----------------------------------|
| `JWT_SECRET`                | _(required)_             | HMAC signing key, 32+ characters |
| `MONGODB_URI`               | set to the `mongo` service in Compose | MongoDB connection string |
| `JWT_EXPIRATION_MS`         | `3600000` (1 hour)       | Access token lifetime            |
| `JWT_REFRESH_EXPIRATION_MS` | `2592000000` (30 days)   | Refresh token lifetime           |

## API

| Method | Endpoint             | Auth   | Description                                  |
|--------|----------------------|--------|----------------------------------------------|
| POST   | `/api/auth/register` | public | Create an account                            |
| POST   | `/api/auth/login`    | public | Get access + refresh tokens                  |
| POST   | `/api/auth/refresh`  | public | Rotate tokens using a refresh token          |
| POST   | `/api/auth/logout`   | bearer | End the current session                      |
| GET    | `/api/sessions`      | bearer | List active sessions                         |
| DELETE | `/api/sessions/{id}` | bearer | Revoke another session (current session must be older than 24h) |
| GET    | `/`                  | bearer | Health-style check                           |

### Example

```bash
# Register
curl -X POST localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"secret123"}'

# Login
curl -X POST localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"secret123","deviceModel":"Pixel 8","timezone":"Europe/Vienna"}'

# Refresh (deviceModel and timezone must match the login)
curl -X POST localhost:8080/api/auth/refresh \
  -H 'Content-Type: application/json' \
  -d '{"refreshToken":"<refresh token>","deviceModel":"Pixel 8","timezone":"Europe/Vienna"}'

# Authenticated request
curl localhost:8080/api/sessions -H 'Authorization: Bearer <access token>'
```

When an access token expires the API responds with `401 {"error":"TOKEN_EXPIRED"}`; call `/api/auth/refresh` and retry.

## Development without Docker for the app

If you'd rather run the app from your IDE or Gradle, start only the database in Docker and run the app locally (JDK 21 required):

```bash
docker compose up -d mongo
export JWT_SECRET=$(replace-this-with-your-own-random-secret-at-least-32-characters)
./gradlew bootRun
```

Run the tests the same way (they boot the app context, so MongoDB and `JWT_SECRET` are needed):

```bash
docker compose up -d mongo
JWT_SECRET=test-secret-that-is-at-least-32-characters ./gradlew test
```

## Project structure

```
src/main/java/com/ahmadrezagh671/JwtTestProject
├── config/        OpenAPI / Swagger setup
├── controllers/   Auth, session and root endpoints
├── models/        Mongo documents, request/response DTOs
├── repository/    Spring Data repositories
├── security/      JWT service, filter, Spring Security config
└── services/      User and session business logic
Dockerfile         Multi-stage build (JDK build, JRE runtime)
docker-compose.yml App + MongoDB
```

## Security notes

This is a demo/starter project. Before using it in production, consider adding input validation, rate limiting on login/refresh, HTTPS, and a proper secrets manager for `JWT_SECRET`.

## License

Public domain under [The Unlicense](LICENSE). Do whatever you want with it.
