# Task Manager API

A secure REST API for personal task management, built with Java 21, Spring Boot 4.1, Spring Security, JPA, and PostgreSQL.

## Features

- Registration and login with BCrypt password hashing and signed JWT bearer tokens
- User-isolated task CRUD with title, description, status, and due date
- Pagination and sorting on task lists
- Bean validation and consistent error responses
- PostgreSQL for production and H2 for automated tests
- Health endpoint, Docker image, Compose database, and GitHub Actions CI

## Run locally

Requirements: Java 21+, Docker, and Docker Compose.

```bash
docker compose up -d postgres
export JWT_SECRET='replace-with-a-long-random-production-secret'
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`. Check it with `curl http://localhost:8080/actuator/health`.

## API

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Create an account and return a token |
| POST | `/api/auth/login` | Log in and return a token |
| GET | `/api/tasks?page=0&size=20` | List the current user's tasks |
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks/{id}` | Get a task |
| PUT | `/api/tasks/{id}` | Replace a task |
| DELETE | `/api/tasks/{id}` | Delete a task |

Example registration:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"name":"Ada","email":"ada@example.com","password":"password123"}'
```

Use the returned token as `Authorization: Bearer TOKEN`. Task statuses are `TODO`, `IN_PROGRESS`, and `COMPLETED`.

```json
{
  "title": "Ship the API",
  "description": "Run the release checklist",
  "dueDate": "2030-01-01",
  "status": "TODO"
}
```

## Configuration

| Variable | Default |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/taskmanager` |
| `DATABASE_USERNAME` | `taskmanager` |
| `DATABASE_PASSWORD` | `taskmanager` |
| `JWT_SECRET` | Development-only value; always override in production |
| `JWT_TTL_SECONDS` | `3600` |

Run tests with `./mvnw verify`.
