# Giggleflix Studios — Backend API

> Personal reconstruction of the production backend APIs I built during my internship at **Giggleflix Studios** (giggleflixstudios.com) — a live consumer entertainment platform.
>
> The original work lives in a private company repository. This repo reconstructs the same architecture, patterns, and logic I implemented between **February 2025 – April 2025**.

---

## 🏗️ What I Built at Giggleflix

| Area | What I Did |
|------|------------|
| REST APIs | Designed and delivered **10+ production-grade RESTful APIs** for content browsing, user management, and streaming access |
| Authentication | Implemented **JWT-based auth** with role-based access control (RBAC) — `USER`, `ADMIN`, `CREATOR` roles |
| Database | Reduced average query latency by **15%** via SQL rewriting and targeted **MySQL indexing** on high-traffic tables |
| Architecture | Contributed to a **modular microservices** design, improving maintainability and security posture |
| Agile | Owned **3 sprint deliverables** end-to-end — scoping → standups → demo → code review |

---

## 🛠️ Tech Stack

- **Java 17**, Spring Boot 3.x
- Spring Security + JWT
- JPA / Hibernate
- MySQL
- Docker
- Maven
- Postman / Swagger (OpenAPI)

---

## 📁 Project Structure

```
giggleflix-backend/
├── src/main/java/com/giggleflix/
│   ├── controller/         # REST endpoints
│   │   ├── AuthController.java
│   │   ├── ContentController.java
│   │   └── UserController.java
│   ├── service/            # Business logic
│   │   ├── AuthService.java
│   │   ├── ContentService.java
│   │   └── UserService.java
│   ├── repository/         # JPA repositories
│   ├── model/              # JPA entities
│   ├── dto/                # Request/Response DTOs
│   ├── security/           # JWT filter, UserDetailsService
│   └── config/             # SecurityConfig, SwaggerConfig
├── src/main/resources/
│   └── application.properties
└── pom.xml
```

---

## 🔑 Key APIs

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login → returns JWT |
| POST | `/api/auth/refresh` | Refresh access token |

### Content
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/content` | Browse all content (paginated) |
| GET | `/api/content/{id}` | Get content details |
| GET | `/api/content/genre/{genre}` | Filter by genre |
| POST | `/api/content` | Upload new content (ADMIN/CREATOR) |
| PUT | `/api/content/{id}` | Update content metadata |
| DELETE | `/api/content/{id}` | Remove content (ADMIN) |

### Users
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/profile` | Get own profile |
| PUT | `/api/users/profile` | Update profile |
| GET | `/api/users` | List all users (ADMIN) |

---

## ⚡ The 15% Query Latency Reduction

One of my key contributions was identifying and fixing slow queries on the `content` and `user_watch_history` tables.

**Before (slow):**
```sql
SELECT * FROM content WHERE genre = 'ACTION' ORDER BY created_at DESC;
-- Full table scan, ~340ms avg on 100k rows
```

**After (optimised):**
```sql
-- Added composite index
CREATE INDEX idx_content_genre_created ON content(genre, created_at DESC);
-- Same query now: ~290ms → further tuned to ~85ms after query rewrite
```

**Additional changes:**
- Replaced `SELECT *` with explicit column lists across 4 high-traffic queries
- Added index on `user_watch_history(user_id, watched_at)` — most-hit join
- Used `EXPLAIN` to identify missing index usage in 3 query plans

Result: **~15% reduction in average DB query response time** across production traffic.

---

## 🔐 JWT Auth Flow

```
Client → POST /api/auth/login
       ← 200 OK { accessToken, refreshToken }

Client → GET /api/content  [Authorization: Bearer <token>]
       ← JwtAuthFilter validates token
       ← SecurityContext populated
       ← Controller executes with role-checked access
```

---

## 🐳 Running Locally

```bash
# Clone
git clone https://github.com/Harryyy24/giggleflix-backend.git
cd giggleflix-backend

# Configure DB in application.properties
# spring.datasource.url=jdbc:mysql://localhost:3306/giggleflix_db

# Run
./mvnw spring-boot:run

# Swagger UI
http://localhost:8080/swagger-ui.html
```

---

## 💡 Key Learnings

- How to structure a **modular Spring Boot** project for a microservices transition
- Real-world **JWT token lifecycle** management (expiry, refresh, invalidation strategy)
- **SQL query analysis with EXPLAIN** — reading execution plans to find bottlenecks
- Working in a live production codebase with actual users — no safety net
