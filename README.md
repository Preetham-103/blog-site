# Blog Site — Spring Boot Microservices with an Angular Frontend

A blogging platform built as three Spring Boot microservices behind a Spring Cloud Gateway, with an Angular single-page app. Users register and log in, publish long-form articles, search by category or date, and like and comment on posts. Each service owns its own database and exposes a REST API through the gateway.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=flat&logo=springboot&logoColor=white)
![Spring Cloud Gateway](https://img.shields.io/badge/Spring_Cloud-Gateway-6DB33F?style=flat&logo=spring&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-21-DD0031?style=flat&logo=angular&logoColor=white)
![H2](https://img.shields.io/badge/H2-file_mode-1E5B9C?style=flat)

## Problem

A blog has three concerns that change at different rates: accounts, content and reader engagement (likes, comments, notifications). Putting them in one application couples their data and deployments. This project splits them into separate services with their own databases. A single gateway gives the frontend one origin to call, and validation and error handling stay consistent across every service.

## Key features

- **Accounts:** registration and login, BCrypt-hashed passwords, unique username and email, password strength rules (8+ chars with upper, lower, digit and special character).
- **Blogs:** create, view, list a user's blogs, search by category (case-insensitive, partial match) and/or creation date, and delete with an ownership check.
- **Engagement:** like/unlike with one like per user per post (DB unique constraint, 409 on duplicates), comments with author-only edit and delete, and notifications with mark-as-read.
- **Gateway:** one entry point on port 8080 with path-based routing and CORS configured in one place, so the services never add duplicate CORS headers.
- **Consistent errors:** every service has a `@RestControllerAdvice` that returns the same JSON error shape with field-level validation details.
- **Angular UI:** standalone components for home, login, register, blog list and search, blog details (likes and comments), create blog and my blogs.

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.2.1, Spring Web MVC, Spring Data JPA, Bean Validation |
| Gateway | Spring Cloud Gateway (`spring-cloud-starter-gateway-server-webflux`, Spring Cloud 2026.0.1) |
| Security | `spring-security-crypto` (`BCryptPasswordEncoder`) |
| Database | H2 in file mode, one database per service |
| Frontend | Angular 21, TypeScript, RxJS |
| Build | Maven wrapper per service, npm |

## Architecture

```mermaid
flowchart LR
    UI["Angular SPA<br/>:4200"] -->|HTTP / JSON| GW["API Gateway<br/>Spring Cloud Gateway :8080"]
    GW -->|/api/auth/**| US["user-service :8081"]
    GW -->|/api/blogs/**| BS["blog-service :8082"]
    GW -->|/api/likes/**<br/>/api/comments/**<br/>/api/notifications/**| ES["engagement-service :8083"]
    US --> UDB[(userdb)]
    BS --> BDB[(blogdb)]
    ES --> EDB[(engagementdb)]
```

The Angular app sends every request to the gateway, which routes by path prefix to the owning service. The services don't call each other: each one validates its input, applies its rules and persists to its own H2 database. Every service uses the same layering: controller → service → repository, with request/response DTOs (Java records) kept separate from JPA entities.

## Project structure

```
blog-site/
├── api-gateway/          Spring Cloud Gateway: routes + CORS (application.yml)
├── user-service/         controller · dto · entity · exception · repository · service · config (BCrypt)
├── blog-service/         controller · dto · entity · exception · repository · service
├── engagement-service/   Comment, Like and Notification controllers/services/repositories
├── blog-ui/              Angular app: components/, services/ (auth, blog, engagement), models/
└── start-all.ps1         starts all services and the UI in separate windows (Windows)
```

## API

All requests go through the gateway at `http://localhost:8080`.

**User service — `/api/auth`**

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register `{ username, email, password }` |
| POST | `/api/auth/login` | Log in `{ username, password }`, returns user details (no password) |

**Blog service — `/api/blogs`**

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/blogs` | Create `{ blogName, category, article, authorName, userId }` |
| GET | `/api/blogs/{blogId}` | Get one blog |
| GET | `/api/blogs/user/{userId}` | Blogs by a user |
| GET | `/api/blogs/search?category=&date=` | Filter by category and/or date (`yyyy-MM-dd`); no filters returns all |
| DELETE | `/api/blogs/{blogId}/user/{userId}` | Delete; 403 if the user isn't the owner |

Validation: blog name and category at least 20 characters, article at least 1,000 words; `createdAt` is set by the server.

**Engagement service**

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/likes` | Like `{ userId, postId }`; 409 if already liked |
| DELETE | `/api/likes?userId=&postId=` | Remove a like |
| GET | `/api/likes/post/{postId}?userId=` | Like count and whether this user liked it |
| POST | `/api/comments` | Add `{ content, authorId, authorName, postId }` |
| GET | `/api/comments/post/{postId}` | Comments on a post |
| PUT | `/api/comments/{commentId}?authorId=&content=` | Edit (author only) |
| DELETE | `/api/comments/{commentId}?authorId=` | Delete (author only) |
| POST | `/api/notifications` | Create `{ userId, message }` |
| GET | `/api/notifications/user/{userId}` | A user's notifications |
| PATCH | `/api/notifications/{notificationId}/read?userId=` | Mark as read |

**Error format (all services)**

```json
{
  "timestamp": "2026-12-18T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": ["blogName: Blog name must be at least 20 characters"]
}
```

Status codes: 400 validation · 401 invalid login · 403 not the owner · 404 not found · 409 duplicate.

## Data model

Each service owns its tables. Cross-service references (`userId`, `postId`) are plain IDs, not foreign keys.

```mermaid
erDiagram
    USERS {
        Long userId PK
        String username UK
        String email UK
        String password
        LocalDateTime createdAt
    }
    BLOGS {
        Long blogId PK
        String blogName
        String category
        String article
        String authorName
        Long userId
        LocalDateTime createdAt
    }
    COMMENTS {
        Long commentId PK
        String content
        Long authorId
        String authorName
        Long postId
        LocalDateTime timestamp
    }
    POST_LIKES {
        Long likeId PK
        Long userId
        Long postId
        LocalDateTime createdAt
    }
    NOTIFICATIONS {
        Long notificationId PK
        Long userId
        String message
        boolean read
        LocalDateTime timestamp
    }
```

`post_likes` has a unique constraint on (`userId`, `postId`).

## Getting started

### Prerequisites

- JDK 21 or newer
- Node.js 20.19+ / 22.12+ / 24 and npm
- No Maven install needed: each service has a Maven wrapper

### Configuration

Each service's `src/main/resources/application.yml` sets its port and H2 file location (`./data/<name>db`). No external database or secrets are needed. To use MySQL instead, add `mysql-connector-j` to that service's `pom.xml` and set `spring.datasource.url`, `username` and `password`.

### Run

Windows, everything in one step:

```powershell
.\start-all.ps1
```

Or start each part in its own terminal, services first, then the gateway, then the UI:

```bash
cd user-service        && ./mvnw spring-boot:run
cd blog-service        && ./mvnw spring-boot:run
cd engagement-service  && ./mvnw spring-boot:run
cd api-gateway         && ./mvnw spring-boot:run
cd blog-ui             && npm install && npm start
```

Open http://localhost:4200. To reset all data, stop the services and delete the `data/` folder inside each service.

## Example requests

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","email":"alice@example.com","password":"Passw0rd!"}'

# Log in
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"Passw0rd!"}'

# Search blogs by category
curl "http://localhost:8080/api/blogs/search?category=technology"

# Like a post
curl -X POST http://localhost:8080/api/likes \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"postId":1}'
```

## Testing

```bash
cd user-service && ./mvnw test      # same for each service
cd blog-ui && npx ng build
```

All four Spring Boot modules compile and the Angular app builds. Automated unit and integration tests for the service layer are the next planned addition (see below).

## Current limitations and next steps

Known design gaps, in priority order:

1. **Authentication tokens.** Login verifies credentials but doesn't issue a token, and `userId` is sent by the client, so ownership checks can't be trusted. Next: issue a JWT from user-service, validate it in the gateway, and pass the user identity downstream so services stop accepting `userId` from the request.
2. **Tests.** Add JUnit 5 + Mockito tests for each service layer and `@WebMvcTest` tests for the controllers and error handler.
3. **Cross-service checks.** Engagement service doesn't verify that the post or user exists. Next: validate through the owning service or via events.
4. **Notifications UI.** The API works; the Angular screen isn't built yet.
5. **Gateway features.** Service discovery, rate limiting and circuit breaking aren't configured; the gateway currently handles routing and CORS only.
6. **Comment edit** sends text as a query parameter; it should move to a JSON body.
