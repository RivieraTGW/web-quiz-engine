# Web Quiz Engine with Java

A RESTful quiz API built with Java and Spring Boot — register users, create quizzes, solve them, and track completion history.

## Overview

Web Quiz Engine is a backend-only REST API for creating, solving, and tracking quizzes. There is no web or mobile front end, so clients talk to it directly over HTTP. It is the project from Hyperskill's 
*Web Quiz Engine with Java* course.

Users register an account once, then authenticate with HTTP Basic on every request. Authenticated users can create quizzes (a title, text, at least two options, and one or more correct answers), 
browse all quizzes a page at a time, fetch a single quiz by id, solve any quiz, and delete the quizzes they authored. Every correct solve is recorded, and each user can page through their own completion 
history, newest first.

## Features

- **Account registration** — create an account with an email and password; emails are treated case-insensitively.
- **HTTP Basic authentication** — every quiz endpoint requires valid credentials.
- **Create quizzes** — each quiz has a title, text, two or more options, and one or more correct answers.
- **Browse and read** — list all quizzes 10 per page in ascending id order, or fetch a single quiz by id.
- **Solve quizzes** — correctness is set equality, so answer order and duplicate indexes do not matter.
- **Ownership-aware deletion** — authors can delete their own quizzes; anyone else gets `403`.
- **Completion history** — each correct solve is recorded, and users can page through their own history newest-first.
- **Persistence** — users, quizzes, and history survive restarts via a local H2 file database.
- **Fail-closed responses** — correct answers and authors are never exposed in API responses.
- **Input validation** — blank titles, missing or too few options, and malformed bodies are rejected with `4xx` statuses.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 3.5.9 (Spring Web MVC) |
| Persistence | Spring Data JPA with Hibernate 6.6 |
| Database | H2 2.3 (local file, embedded) |
| Security | Spring Security (HTTP Basic, stateless sessions) |
| Build | Gradle with the Hyperskill plugin |
| Testing | Hyperskill course harness (JUnit 4) |

## Architecture & Data Model

### Architecture

The API is built in layers, so each concern lives in one place: requests flow from the controller to the service to the repository, and only DTOs ever come back out.

```text
HTTP -> Controller -> Service -> Repository -> H2
```

| Package | Responsibility |
|---|---|
| `engine.controller` | HTTP endpoints; no business logic |
| `engine.service` / `.impl` | Business rules behind interfaces |
| `engine.repository` | Spring Data JPA repositories |
| `engine.model` | JPA entities |
| `engine.dto` | Request and response records |
| `engine.config` | Security configuration |
| `engine.exception` | Domain exceptions and the global handler |

### Data Model

Three entities make up the model:

- **User** — `id`, a unique lowercase `email`, and a hashed `password` that is never serialized.
- **Quiz** — `id`, `title`, `text`, an ordered list of `options`, a list of correct `answer` indexes, and a required `author` (`User`). Neither the answers nor the author leave the API.
- **Completion** — `id`, the `user`, the solved `quiz`, and `completedAt` (an `Instant`). One row is stored per successful solve, and deleting a quiz cascades to its completions.

```mermaid
erDiagram
    USER ||--o{ QUIZ : authors
    USER ||--o{ COMPLETION : records
    QUIZ ||--o{ COMPLETION : has
```

A `User` authors many `Quiz` rows and records many `Completion` rows; each `Completion` points at one `User` and one `Quiz`.

## Authentication & Authorization

- **Registration** — `POST /api/register` is public. It accepts an email and a password of at least five characters, stores the password hashed, and rejects duplicate emails (including case variants) with
`400`. Passwords and user objects are never returned.
- **Authentication** — every quiz endpoint requires HTTP Basic credentials. Sessions are stateless and CSRF is disabled, so each request carries its own credentials.
- **Authorization** — any authenticated user may list, read, and solve any quiz. Only deletion is ownership-checked: the author gets `204`, another user gets `403`, and an unknown id gets `404`.
- **Emails** — registration, lookup, and login all lowercase the email, so accounts are case-insensitive.
- **Roles** — every account gets a single hardcoded `ROLE_USER`; there are no admins or finer-grained permissions.

## API Reference

The API is served at `http://localhost:8889`, and every response is JSON. Unless marked public, requests must send HTTP Basic credentials: `Authorization: Basic base64(email:password)`.

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/register` (public) | Register a new user |
| `POST` | `/api/quizzes` | Create a quiz |
| `GET` | `/api/quizzes?page=0` | List quizzes, 10 per page |
| `GET` | `/api/quizzes/{id}` | Fetch a single quiz |
| `POST` | `/api/quizzes/{id}/solve` | Submit answers to a quiz |
| `GET` | `/api/quizzes/completed?page=0` | List your completion history |
| `DELETE` | `/api/quizzes/{id}` | Delete a quiz you authored |

### Request bodies

Register:

```json
{ "email": "user@example.com", "password": "secret" }
```

Create a quiz — `answer` holds the indexes of the correct options:

```json
{ "title": "The Java Logo", "text": "What is depicted on the Java logo?", "options": ["Robot", "Tea leaf", "Cup of coffee", "Bug"], "answer": [2] }
```

Solve a quiz:

```json
{ "answer": [2] }
```

### Responses

A quiz is always returned without its answers:

```json
{ "id": 1, "title": "The Java Logo", "text": "What is depicted on the Java logo?", "options": ["Robot", "Tea leaf", "Cup of coffee", "Bug"] }
```

A solve result:

```json
{ "success": true, "feedback": "Congratulations, you're right!" }
```

A completion entry — `id` is the quiz id, not the completion id:

```json
{ "id": 1, "completedAt": "2026-01-01T12:00:00Z" }
```

Both list endpoints return a Spring Data Page: a content array plus pagination metadata (totalPages, totalElements, number, size, and so on). The content array is the stable part — the metadata is provided 
by Spring Data and may change between versions. The page size is fixed at 10, and page defaults to 0.

### Status codes

- `200` — successful read, create, solve, or list
- `204` — successful deletion
- `400` — invalid body, duplicate email, or a negative `page`
- `401` — missing or wrong credentials
- `403` — trying to delete someone else's quiz
- `404` — unknown quiz id

## Running Locally

You need JDK 25 and nothing else — there is no external database to install, since H2 runs embedded and stores data in a local file.

From the repository root, start the app:

```bash
./gradlew :Web_Quiz_Engine_with_Java-task:bootRun
```

It listens on `http://localhost:8889` and writes its data to `Web Quiz Engine with Java/quizdb.mv.db`, so users, quizzes, and history survive restarts.

Run the course test harness:

```bash
./gradlew :Web_Quiz_Engine_with_Java-task:test
```

## Known Limitations

- **No quiz editing** — quizzes can be created, read, solved, and deleted, but not updated.
- **Answer indexes aren't validated** — `answer` holds indexes into `options`, but nothing checks that each index is within range or unique. You can create a quiz with `answer: [5]` and only three options;
since solving compares sets, a client that submits that same out-of-range index is told it's correct even though it points at no real option. Duplicate indexes are accepted and collapse under the set
comparison, and an empty `answer` makes a quiz solvable by sending `{"answer": []}`.
- **Fixed pagination** — the page size is always 10, and a page past the end returns `200` with empty `content`.
- **Inconsistent error bodies** — handled `400`/`403`/`404` responses are empty, while validation and malformed-JSON errors use Spring's default JSON error body.
- **No migrations** — the schema is managed by Hibernate's `ddl-auto=update`, so changing a mapping may require deleting the local database file.
- **Single-writer database** — H2 file mode allows only one running instance per database file, and it is not intended for production use.
- **Demo-grade security** — HTTP Basic only (no HTTPS or tokens), a single `ROLE_USER`, and no account lockout or rate limiting. All Actuator endpoints are exposed, including a public shutdown.
- **Unbounded history** — repeated solves add rows without limit, and deleting a quiz removes its completion history for every user.
- **No completion index** — the history query filters by `user_id` and sorts by `completed_at, id`, but there is no composite index on those columns. At larger scale that becomes a scan plus sort.

## License

Released under the [MIT License](LICENSE).
