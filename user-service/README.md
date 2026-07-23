# User Service — Smart Expense & Budget Management System

Handles user registration, login, and JWT authentication. First microservice in the system.

## Tech Stack
- Spring Boot 3.3
- Spring Security (JWT-based, stateless)
- Spring Data JPA
- H2 (in-memory, for instant local testing) — swap to PostgreSQL later
- Lombok

## How to Run

### Option 1: Using Maven (if installed)
```bash
cd user-service
mvn spring-boot:run
```

### Option 2: No Maven installed? Use the wrapper (recommended)
If you don't have Maven, generate the wrapper once (from a machine that does have Maven, or via IntelliJ which bundles Maven):
```bash
mvn -N io.takari:maven:wrapper
./mvnw spring-boot:run
```

### Option 3: Run from IntelliJ IDEA
Open the `user-service` folder as a Maven project, then run `UserServiceApplication.java` directly (right-click → Run).

The service starts on **http://localhost:8081**

## Database
Uses an in-memory H2 database by default — no installation needed. Data resets every restart.
View the DB console at: http://localhost:8081/h2-console
(JDBC URL: `jdbc:h2:mem:userdb`, username: `sa`, no password)

To switch to PostgreSQL: edit `application.yml`, comment out the H2 block, uncomment the PostgreSQL block, and update credentials.

## API Endpoints

### Register
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Doe","email":"jane@example.com","password":"secret123"}'
```

### Login
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"jane@example.com","password":"secret123"}'
```
Both return:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "name": "Jane Doe",
  "email": "jane@example.com",
  "role": "USER"
}
```

### Get current user (protected — requires JWT)
```bash
curl http://localhost:8081/api/users/me \
  -H "Authorization: Bearer <paste token here>"
```

## Before Deploying / Sharing Publicly
Generate your own JWT secret instead of the placeholder one in `application.yml`:
```bash
openssl rand -base64 32
```

## Next Steps
1. Get this running and tested via curl/Postman
2. Build `expense-service` the same way (entity → repository → service → controller)
3. Build `budget-service`
4. Connect a React frontend to these APIs
