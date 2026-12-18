# Blog Site — Angular + Spring Boot Microservices

A blog application split into three Spring Boot microservices behind a Spring Cloud Gateway,
with an Angular frontend.

```
Angular (localhost:4200)
        |  HTTP
        v
API Gateway / Spring Cloud Gateway (localhost:8080)
        |               |                  |
        v               v                  v
  User Service     Blog Service     Engagement Service
     :8081            :8082              :8083
```

| Part               | Port | Folder               | Responsibility                                  |
|--------------------|------|----------------------|-------------------------------------------------|
| User Service       | 8081 | `user-service`       | Registration and login (BCrypt passwords)       |
| Blog Service       | 8082 | `blog-service`       | Create, retrieve, search and delete blogs       |
| Engagement Service | 8083 | `engagement-service` | Likes, comments and notifications               |
| API Gateway        | 8080 | `api-gateway`        | Single entry point, path-based routing, CORS    |
| Angular UI         | 4200 | `blog-ui`            | User interface                                  |

## Tech stack

- Java 21+ (tested with JDK 27), Spring Boot 4.2.1, Spring Data JPA, Bean Validation
- Spring Cloud 2026.0.1 — `spring-cloud-starter-gateway-server-webflux`
- `spring-security-crypto` for `BCryptPasswordEncoder` (no full Spring Security filter chain)
- H2 database in **file mode** (`./data/*.mv.db` in each service folder) — data survives restarts, nothing to install
- Angular 21 (standalone components, zone.js change detection), TypeScript, RxJS

## Prerequisites

- JDK 21 or newer on `PATH` (`java -version`)
- Node.js + npm (Angular 21 supports Node 20.19+, 22.12+ or 24; Node 25 works but prints a warning)
- No Maven install needed — every service has a Maven wrapper (`mvnw.cmd`)

## Running

### One click (Windows)

```powershell
.\start-all.ps1
```

Opens one window per service, in the right order. When all are up, open http://localhost:4200.

### Manually (startup order: services → gateway → Angular)

```powershell
cd user-service;       .\mvnw.cmd spring-boot:run
cd blog-service;       .\mvnw.cmd spring-boot:run
cd engagement-service; .\mvnw.cmd spring-boot:run
cd api-gateway;        .\mvnw.cmd spring-boot:run
cd blog-ui;            npm install; npm start
```

(each in its own terminal). To build runnable jars instead: `.\mvnw.cmd package`, then
`java -jar target\<name>-1.0.0.jar`.

## API reference (call everything through the gateway: `http://localhost:8080`)

### User Service — `/api/auth`

| Method | Path                 | Body                                   |
|--------|----------------------|----------------------------------------|
| POST   | `/api/auth/register` | `{ "username", "email", "password" }`  |
| POST   | `/api/auth/login`    | `{ "username", "password" }`           |

Rules: all fields required, valid email format, password ≥ 8 chars with upper, lower, digit and
special character. Email **and** username must be unique (login is by username). Responses never
include the password.

### Blog Service — `/api/blogs`

| Method | Path                                | Purpose                                         |
|--------|-------------------------------------|-------------------------------------------------|
| POST   | `/api/blogs`                        | Create — `{ blogName, category, article, authorName, userId }` |
| GET    | `/api/blogs/user/{userId}`          | Blogs of one user                               |
| GET    | `/api/blogs/search?category=&date=` | Optional filters; date is `yyyy-MM-dd`; none = all blogs |
| GET    | `/api/blogs/{blogId}`               | Single blog (used by the Blog Details page)     |
| DELETE | `/api/blogs/{blogId}/user/{userId}` | Delete after ownership check (403 if not owner) |

Rules: blog name ≥ 20 characters, category ≥ 20 characters, article ≥ 1,000 words,
`createdAt` generated automatically. Category search is case-insensitive and matches partial text.

### Engagement Service

| Method | Path                                                | Purpose                     |
|--------|-----------------------------------------------------|-----------------------------|
| POST   | `/api/likes`                                        | Like — `{ userId, postId }` (409 if already liked) |
| DELETE | `/api/likes?userId=&postId=`                        | Remove like                 |
| GET    | `/api/likes/post/{postId}?userId=`                  | Like count + whether user liked |
| POST   | `/api/comments`                                     | Add — `{ content, authorId, authorName, postId }` |
| GET    | `/api/comments/post/{postId}`                       | Comments of a post          |
| PUT    | `/api/comments/{commentId}?authorId=&content=`      | Edit (author only)          |
| DELETE | `/api/comments/{commentId}?authorId=`               | Delete (author only)        |
| POST   | `/api/notifications`                                | Send — `{ userId, message }`|
| GET    | `/api/notifications/user/{userId}`                  | A user's notifications      |
| PATCH  | `/api/notifications/{notificationId}/read?userId=`  | Mark as read                |

### Errors

Every service has a `@RestControllerAdvice` `GlobalExceptionHandler` returning:

```json
{ "timestamp": "...", "status": 400, "error": "Bad Request", "message": "Validation failed",
  "details": ["blogName: Blog name must be at least 20 characters"] }
```

400 validation / bad input · 401 bad login · 403 not the owner · 404 not found · 409 duplicate.

## Angular app

Routes: `''` Home · `login` · `register` · `blogs` (list + search) · `blogs/:id` (details, likes,
comments) · `create-blog` · `my-blogs` · `**` → Home.

Services (`src/app/services`): `Auth`, `Blog`, `Engagement` — all calls go to the gateway
(`api.config.ts`). After login the user (`userId`, `username`, `email`) is kept in `localStorage`.

## Test data and resetting

The databases were seeded during testing with three accounts — `alice`, `bob`, `carol`
(password `Passw0rd!` for all) — and one blog by alice. To start empty, stop the services and delete
the `data` folder inside each service folder.

H2 database files: `user-service/data/userdb`, `blog-service/data/blogdb`,
`engagement-service/data/engagementdb`. To switch to MySQL, add `mysql-connector-j` to the pom
and change `spring.datasource.url/username/password` in that service's `application.yml`.

## Known limitations (be honest about these in the panel)

- **No JWT/session authentication.** Login checks credentials but issues no token.
- **`userId` comes from the client** (`localStorage`, request params), so ownership checks on
  delete/edit are not real authorization — a caller can send another user's ID.
- **No Admin role.** Any logged-in user can create blogs.
- **No cross-service ID validation.** Engagement Service does not check that the user/post exists.
- **Notifications have no UI yet** — the APIs work (test with Postman); the Angular screen is pending.
- Comment edit sends the text as a query parameter (as specified); a JSON body would be better for long text.
- Gateway does routing + CORS only — no auth, service discovery, load balancing, rate limiting or circuit breaking.
