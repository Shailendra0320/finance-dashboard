# Finance Dashboard Backend

This is my submission for the Finance Data Processing and Access Control Backend assignment. I built it using Java Spring Boot with MySQL as the database. The idea was to create a backend that lets different types of users interact with financial records depending on their role.

---

## What I used

- Java 17
- Spring Boot 3.3.2
- Spring Security with JWT for authentication
- MySQL 8
- Spring Data JPA / Hibernate
- Maven
- Lombok (to reduce boilerplate)
- Postman, JUnit 5 for testing

---

## How to run it

You'll need Java 17, Maven, and MySQL installed.

**Step 1** — Create the database:

```sql
CREATE DATABASE finance_db;
```

**Step 2** — Open `src/main/resources/application.properties` and update the password:

```properties
server.port=9000
spring.datasource.url=jdbc:mysql://localhost:3306/finance_db?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
spring.jpa.hibernate.ddl-auto=update
jwt.secret=YOUR_JWT_SECRET_KEY / AUTO_GENERATED
jwt.expiration=JWT_EXPIRATION
```

**Step 3** — Build and start:

```bash
   mvn clean install
   mvn spring-boot:run
```

The server runs on `http://localhost:9000`. Tables get created automatically on first run, no need to run any SQL scripts manually.

To run tests:

```bash
  mvn test
```

I tested this on Windows 11 with MySQL 8.0 and Java 17.

---

## Project structure

```
src/main/java/com/finance/
├── config/          # JWT filter, rate limiter, security config
├── controller/      # REST controllers for each module
├── service/         # Business logic
├── repository/      # JPA repositories with custom queries
├── model/           # User and FinancialRecord entities
├── dto/             # Request/response objects
├── enums/           # Role, TransactionType, UserStatus
└── exception/       # Custom exceptions + global error handler
```

---

## ✅ Requirements Traceability

| Requirement            | Implementation                   | Location                              |
| ---------------------- | -------------------------------- | ------------------------------------- |
| User & Role Management | User entity with Role enum       | `model/User.java`                     |
| Financial Records CRUD | Complete CRUD with soft delete   | `service/FinancialRecordService.java` |
| Dashboard APIs         | Aggregated summary endpoint      | `service/DashboardService.java`       |
| Access Control         | `@PreAuthorize` annotations      | `controller/*Controller.java`         |
| Validation             | Bean validation + global handler | `dto/*.java`, `exception/`            |
| Data Persistence       | MySQL + JPA                      | `application.properties`              |
| Authentication         | JWT tokens                       | `security/JwtTokenProvider.java`      |
| Pagination             | Spring Data Pageable             | `FinancialRecordController.java`      |
| Search                 | Keyword search across fields     | `FinancialRecordRepository.java`      |
| Soft Delete            | `deleted_at` timestamp           | `model/FinancialRecord.java`          |
| Rate Limiting          | 100 req/min per IP               | `config/RateLimitingFilter.java`      |
| Unit Tests             | 13 tests with Mockito            | `test/java/`                          |

## Roles

I defined three roles:

- **ADMIN** — full access, can manage users and delete records
- **ANALYST** — can create and update records, view everything
- **VIEWER** — read-only access to records and dashboard

| Action          | VIEWER | ANALYST | ADMIN |
| --------------- | ------ | ------- | ----- |
| View records    | yes    | yes     | yes   |
| Search / filter | yes    | yes     | yes   |
| View dashboard  | yes    | yes     | yes   |
| Create records  | no     | yes     | yes   |
| Update records  | no     | yes     | yes   |
| Delete records  | no     | no      | yes   |
| Manage users    | no     | no      | yes   |

---

## Authentication

I used JWT for authentication. After login you get a token which needs to be sent with every request:

```
Authorization: Bearer <token>
```

Tokens expire after 24 hours.

---

## API endpoints

### Auth

```
POST /api/auth/register
POST /api/auth/login
```

Register body:

```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "secret123",
  "role": "ADMIN"
}
```

Login body:

```json
{
  "email": "john@example.com",
  "password": "secret123"
}
```

Both return:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "john@example.com",
  "name": "John Doe",
  "role": "ADMIN"
}
```

---

### Users (admin only)

```
GET    /api/users
GET    /api/users/{id}
PUT    /api/users/{id}/role
PUT    /api/users/{id}/status
DELETE /api/users/{id}
```

---

### Financial Records

```
POST   /api/records           (ANALYST or ADMIN)
GET    /api/records           (all authenticated users)
GET    /api/records/search    (all authenticated users)
GET    /api/records/{id}      (all authenticated users)
PUT    /api/records/{id}      (ANALYST or ADMIN)
DELETE /api/records/{id}      (ADMIN only — soft delete)
```

Create body:

```json
{
  "amount": 50000.0,
  "type": "INCOME",
  "category": "Salary",
  "date": "2024-04-03",
  "description": "Monthly salary"
}
```

GET /api/records supports filtering and pagination:

```
?type=INCOME
?category=Salary
?startDate=2024-01-01&endDate=2024-12-31
?page=0&size=10&sortBy=date&sortDir=desc
```

Search:

```
GET /api/records/search?keyword=salary
```

Paginated response looks like:

```json
{
  "totalPages": 1,
  "totalElements": 1,
  "size": 10,
  "content": [ ... ],
  "number": 0,
  "first": true,
  "last": true
}
```

---

### Dashboard

```
GET /api/dashboard/summary
```

Returns:

```json
{
  "totalIncome": 50000.00,
  "totalExpenses": 0.00,
  "netBalance": 50000.00,
  "totalTransactions": 1,
  "recentTransactions": [ ... ],
  "categoryTotals": {
    "Salary": 50000.00
  },
  "monthlyTrends": [
    {
      "month": "2024-04",
      "income": 50000.00,
      "expense": 0.00,
      "net": 50000.00
    }
  ]
}
```

---

## Error responses

All errors come back in the same format:

```json
{
  "status": 404,
  "message": "Financial record not found with id: 99",
  "timestamp": "2024-04-03T10:00:00"
}
```

For validation errors, there's also a `fieldErrors` map showing which fields failed.

Status codes used: 400 for bad input, 401 for missing/invalid token, 403 for wrong role, 404 for not found, 429 for rate limit, 500 for unexpected errors.

---

## Extra things I added

**Soft delete** — when you delete a record it doesn't actually get removed from the database. It just sets a `deleted_at` timestamp. I used Hibernate's `@SQLRestriction("deleted_at IS NULL")` to automatically filter these out of all queries. This way the data is still there if you ever need to recover it.

**Rate limiting** — I added a simple filter that allows 100 requests per minute per IP. It uses a `ConcurrentHashMap` to track request counts. This works fine for a single server instance. If you were running multiple instances you'd want to use Redis instead.

**Pagination and search** — all list endpoints support page/size/sort params. Search looks through the category and description fields using a LIKE query.

**Unit tests** — I wrote 13 tests covering the auth, record, and dashboard services. They use Mockito to mock the repositories so no database is needed to run them.

---

## Decisions and tradeoffs

**Layered architecture** — I kept controllers, services, and repositories strictly separate. Controllers only handle HTTP concerns, all business logic lives in the service layer, and repositories only deal with data access. I did this because it makes each layer easier to test independently and easier to change without breaking other parts.

**Dashboard as a separate service** — I could have put the summary queries inside `FinancialRecordService` but that felt wrong. The dashboard aggregations are read-only and have nothing to do with managing records. Keeping `DashboardService` separate means if I ever need to optimize those queries (like adding caching), I don't have to touch the record management logic.

**`deleted_at` timestamp over an `is_deleted` boolean** — both approaches work for soft delete but a timestamp is more useful. You can tell not just that a record was deleted but exactly when, which is helpful for auditing. I used `@SQLRestriction("deleted_at IS NULL")` on the entity so deleted records are filtered out automatically at the Hibernate level — I don't need to remember to add the check in every query.

**JWT over sessions** — this is an API so there's no browser session to manage. JWT keeps the server stateless which makes more sense here.

**Role at registration** — in a real system only an admin should be able to assign roles. I allowed it at registration to make testing straightforward. I documented this as an assumption.

**One role per user** — the assignment didn't specify whether users could have multiple roles so I kept it simple with a single role. A many-to-many relationship could be added later if needed.

**Partial updates on PUT** — the update endpoint checks each field for null before applying it, so you only need to send the fields you actually want to change. This is more practical than requiring the full object every time.

---

## Known limitations

**Rate limiter memory leak** — the `ConcurrentHashMap` used for rate limiting grows over time because old entries are never cleaned up. For this assignment it's fine, but in production you'd want a scheduled task to remove expired windows or just use Redis with TTL keys.

**Search uses LIKE queries** — searching by keyword works but LIKE queries don't use indexes well and will get slow on large datasets. For production scale you'd want MySQL full-text indexes or something like Elasticsearch.

**Filter logic in service layer** — the record filtering uses if-else branches to pick the right repository method depending on which params are provided. This works for the current set of filters but would get messy if more filter options were added. A JPA Specification or Criteria API approach would be cleaner and more extensible.

**Rate limiter is per instance** — if the app runs on multiple servers, each instance has its own counter so the limit effectively multiplies. Redis would solve this by giving all instances a shared counter.

**No input sanitization beyond validation** — bean validation checks types and constraints but doesn't sanitize strings against things like SQL injection (JPA parameterized queries handle that) or XSS. Worth noting if this were a frontend-facing API.

---

---

## 📸 Screenshots

Screenshots of working API tests are included in the submission:

- `screenshot1.png` - Registration
- `screenshot2.png` - Login
- `screenshot3.png` - Create Record
- `screenshot4.png` - Get Records
- `screenshot5.png` - Dashboard Summary

---
## 📸 Screenshots

| Test              | Screenshot Link                                |
|-------------------|------------------------------------------------|
| Registration      | [View Screenshot](screenshots/screenshot1.png) |
| Login             | [View Screenshot](screenshots/screenshot2.png) |
| Create Record     | [View Screenshot](screenshots/screenshot3.png) |
| Get Records       | [View Screenshot](screenshots/screenshot4.png) |
| Dashboard Summary | [View Screenshot](screenshots/screenshot5.png) |

## 🔮 Future Improvements

If this were to be extended for production, I would add:

| Improvement         | Why                                                     |
| ------------------- | ------------------------------------------------------- |
| Redis rate limiting | Fixes memory leak and works across multiple instances   |
| Full-text search    | Better performance for keyword search on large datasets |
| JPA Specifications  | Cleaner dynamic query building than if-else branches    |
| Refresh tokens      | Better security without forcing frequent logins         |
| Docker              | Consistent deployment across environments               |
| OpenAPI/Swagger     | Auto-generated API documentation                        |

---

## Quick test using curl

```bash
# register
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Admin","email":"admin@test.com","password":"admin123","role":"ADMIN"}'

# login and grab the token from response
curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@test.com","password":"admin123"}'

# create a record
curl -X POST http://localhost:9000/api/records \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"amount":50000,"type":"INCOME","category":"Salary","date":"2024-04-03","description":"Monthly salary"}'

# get records
curl "http://localhost:9000/api/records?page=0&size=10" \
  -H "Authorization: Bearer YOUR_TOKEN"

# dashboard
curl http://localhost:9000/api/dashboard/summary \
  -H "Authorization: Bearer YOUR_TOKEN"
```
