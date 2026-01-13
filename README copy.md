# Instagram Clone API

A RESTful API backend for an Instagram-like application built with Kotlin and Ktor.

## Tech Stack

- **Language:** Kotlin 1.9.22
- **Framework:** Ktor 2.3.7
- **Database:** SQLite with Exposed ORM 0.46.0
- **Authentication:** JWT (JSON Web Tokens)
- **Serialization:** Kotlinx Serialization
- **Build Tool:** Gradle (Kotlin DSL)
- **JDK:** 17

## Prerequisites

- JDK 17 or higher
- Gradle 8.x (or use the included wrapper)

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd kotlin-api
```

### 2. Build the project

```bash
./gradlew build
```

### 3. Run the application

```bash
./gradlew run
```

The server will start at `http://localhost:8080`

The SQLite database file (`instagram.db`) will be created automatically in the project root.

### 4. Verify it's running

```bash
curl http://localhost:8080/health
```

Response:
```json
{"status": "ok"}
```

## Configuration

The application uses environment variables for configuration with sensible defaults:

| Variable | Default | Description |
|----------|---------|-------------|
| `PORT` | `8080` | Server port |
| `DATABASE_URL` | `jdbc:sqlite:./instagram.db` | Database connection URL |
| `JWT_SECRET` | (see application.conf) | JWT signing secret (**change in production!**) |

Configuration file: `src/main/resources/application.conf`

## API Documentation

Swagger UI is available at: `http://localhost:8080/swagger`

## API Endpoints

Base URL: `http://localhost:8080/api/v1`

### Health Check
```
GET /health
```

### Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/auth/register` | Register new user | No |
| POST | `/auth/login` | Login user | No |

### Posts

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/posts` | Create new post | Yes |
| GET | `/posts` | Get feed (paginated) | Yes |
| GET | `/posts/{id}` | Get single post | Yes |
| DELETE | `/posts/{id}` | Delete post (owner only) | Yes |

### Likes

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/posts/{id}/like` | Like a post | Yes |
| DELETE | `/posts/{id}/like` | Unlike a post | Yes |

### Comments

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/posts/{id}/comments` | Add comment | Yes |
| GET | `/posts/{id}/comments` | Get comments (paginated) | Yes |

## Usage Examples

### Register a User

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "secret123",
    "fullName": "John Doe"
  }'
```

**Response:** `201 Created`
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe",
  "createdAt": "2024-01-15T10:00:00Z"
}
```

### Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "secret123"
  }'
```

**Response:** `200 OK`
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "username": "john_doe"
  }
}
```

### Create a Post

```bash
curl -X POST http://localhost:8080/api/v1/posts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "imageUrl": "https://example.com/image.jpg",
    "caption": "Beautiful sunset!"
  }'
```

**Response:** `201 Created`
```json
{
  "id": "post-001",
  "imageUrl": "https://example.com/image.jpg",
  "caption": "Beautiful sunset!",
  "author": {
    "id": "user-001",
    "username": "john_doe",
    "avatarUrl": null
  },
  "likesCount": 0,
  "commentsCount": 0,
  "isLiked": false,
  "createdAt": "2024-01-15T12:00:00Z"
}
```

### Get Feed

```bash
curl "http://localhost:8080/api/v1/posts?page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": "post-001",
      "imageUrl": "https://example.com/image.jpg",
      "caption": "Beautiful sunset!",
      "author": {
        "id": "user-001",
        "username": "john_doe",
        "avatarUrl": null
      },
      "likesCount": 42,
      "commentsCount": 5,
      "isLiked": true,
      "createdAt": "2024-01-15T12:00:00Z"
    }
  ],
  "page": 0,
  "totalPages": 5
}
```

### Like a Post

```bash
curl -X POST http://localhost:8080/api/v1/posts/POST_ID/like \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response:** `200 OK`
```json
{
  "postId": "post-001",
  "likesCount": 43
}
```

### Unlike a Post

```bash
curl -X DELETE http://localhost:8080/api/v1/posts/POST_ID/like \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response:** `200 OK`
```json
{
  "postId": "post-001",
  "likesCount": 42
}
```

### Add a Comment

```bash
curl -X POST http://localhost:8080/api/v1/posts/POST_ID/comments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "text": "Amazing photo!"
  }'
```

**Response:** `201 Created`
```json
{
  "id": "comment-001",
  "text": "Amazing photo!",
  "author": {
    "id": "user-002",
    "username": "jane_doe",
    "avatarUrl": null
  },
  "createdAt": "2024-01-15T13:00:00Z"
}
```

### Get Comments

```bash
curl "http://localhost:8080/api/v1/posts/POST_ID/comments?page=0&size=20" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": "comment-001",
      "text": "Amazing photo!",
      "author": {
        "id": "user-002",
        "username": "jane_doe",
        "avatarUrl": null
      },
      "createdAt": "2024-01-15T13:00:00Z"
    }
  ],
  "page": 0,
  "totalPages": 1
}
```

## Project Structure

```
src/main/kotlin/com/example/instagram/
├── Application.kt          # Main entry point & configuration
├── config/
│   └── DatabaseConfig.kt   # Database tables & connection
├── model/
│   ├── User.kt             # User domain model
│   ├── Post.kt             # Post domain model
│   ├── Comment.kt          # Comment domain model
│   └── Like.kt             # Like domain model
├── repository/
│   ├── UserRepository.kt   # User data access
│   ├── PostRepository.kt   # Post data access
│   ├── CommentRepository.kt # Comment data access
│   └── LikeRepository.kt   # Like data access
├── service/
│   ├── AuthService.kt      # Authentication logic
│   ├── PostService.kt      # Post business logic
│   └── CommentService.kt   # Comment business logic
├── routes/
│   ├── AuthRoutes.kt       # /auth endpoints
│   ├── PostRoutes.kt       # /posts endpoints
│   └── CommentRoutes.kt    # /posts/{id}/comments endpoints
└── dto/
    ├── Request.kt          # Request DTOs
    └── Response.kt         # Response DTOs
```

## Database Schema

```sql
CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    avatar_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE posts (
    id VARCHAR(36) PRIMARY KEY,
    author_id VARCHAR(36) REFERENCES users(id),
    image_url VARCHAR(500) NOT NULL,
    caption TEXT,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE likes (
    user_id VARCHAR(36) REFERENCES users(id),
    post_id VARCHAR(36) REFERENCES posts(id),
    created_at TIMESTAMP NOT NULL,
    PRIMARY KEY (user_id, post_id)
);

CREATE TABLE comments (
    id VARCHAR(36) PRIMARY KEY,
    post_id VARCHAR(36) REFERENCES posts(id),
    author_id VARCHAR(36) REFERENCES users(id),
    text TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL
);
```

## Error Responses

All errors return a consistent format:

```json
{
  "error": "ERROR_CODE",
  "message": "Human readable message",
  "timestamp": "2024-01-15T10:00:00Z"
}
```

| Status | Error Code | Description |
|--------|------------|-------------|
| 400 | BAD_REQUEST | Invalid input data |
| 401 | UNAUTHORIZED | Missing or invalid token |
| 403 | FORBIDDEN | Not authorized for this resource |
| 404 | NOT_FOUND | Resource not found |
| 409 | CONFLICT | Resource already exists (e.g., already liked) |
| 500 | INTERNAL_ERROR | Unexpected server error |

## Development

### Build the project

```bash
./gradlew build
```

### Run tests

```bash
./gradlew test
```

### Run with auto-reload (development)

```bash
./gradlew run -t
```

### Create a distribution

```bash
./gradlew installDist
```

### Using IntelliJ IDEA

1. Open the project in IntelliJ IDEA
2. Wait for Gradle sync to complete
3. Run `Application.kt` main function

## License

MIT
