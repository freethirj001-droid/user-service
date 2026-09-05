# Smart Expense & Budget Management System

A full-stack **microservices** expense tracker: users sign in with JWT, record daily spending, set monthly budgets, receive overspend alerts, and view analytics charts.

```
React UI  →  API Gateway (:8080)  →  User / Expense / Budget / Notification / Analytics
                                      each service owns its own database
```

## Architecture

```mermaid
flowchart LR
  UI[React frontend] --> GW[API Gateway]
  GW --> US[User Service]
  GW --> ES[Expense Service]
  GW --> BS[Budget Service]
  GW --> NS[Notification Service]
  GW --> AS[Analytics Service]
  ES -->|evaluate spend| BS
  BS -->|create alert| NS
  AS -->|read expenses| ES
  US --> UDB[(userdb)]
  ES --> EDB[(expensedb)]
  BS --> BDB[(budgetdb)]
  NS --> NDB[(notificationdb)]
```

| Service | Port | Responsibility |
|---|---|---|
| discovery-server (Eureka) | 8761 | Service registry (used in Docker) |
| api-gateway | 8080 | Single entry point + CORS |
| user-service | 8081 | Register, login, JWT, profile, roles |
| expense-service | 8082 | CRUD expenses, categories, tags |
| budget-service | 8083 | Monthly budgets + threshold alerts |
| notification-service | 8084 | In-app alerts (Kafka-ready) |
| analytics-service | 8085 | Dashboard aggregates + CSV export |
| frontend | 5173 / 3000 | React + Tailwind + Recharts |

Local development uses **H2 file databases** so you can run without Docker. The `docker` Spring profile switches each service to **PostgreSQL** (database-per-service), Eureka discovery, Redis (analytics), and Kafka (optional events).

## Quick start (local, no Docker)

Requires **Java 17+**, **Maven**, and **Node 18+**.

```bash
# 1. Build backend
mvn -DskipTests package

# 2. Start services (separate terminals, or use scripts/run-local.sh)
java -jar discovery-server/target/discovery-server-1.0.0-SNAPSHOT.jar
java -jar api-gateway/target/api-gateway-1.0.0-SNAPSHOT.jar
java -jar user-service/target/user-service-1.0.0-SNAPSHOT.jar
java -jar expense-service/target/expense-service-1.0.0-SNAPSHOT.jar
java -jar budget-service/target/budget-service-1.0.0-SNAPSHOT.jar
java -jar notification-service/target/notification-service-1.0.0-SNAPSHOT.jar
java -jar analytics-service/target/analytics-service-1.0.0-SNAPSHOT.jar

# 3. Frontend
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**. The Vite dev server proxies `/api` to the gateway on port 8080.

Register a user, add a monthly budget (try a low amount), then add an expense in that category to generate an alert.

## Docker Compose (full stack)

```bash
docker compose up --build
```

- App UI: http://localhost:3000
- Gateway: http://localhost:8080
- Eureka: http://localhost:8761

## API examples

All authenticated routes need `Authorization: Bearer <token>`.

```bash
# Register
curl -s -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"name":"Ada Lovelace","email":"ada@example.com","password":"secret123"}'

# Login
curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"ada@example.com","password":"secret123"}'

# Add expense
curl -s -X POST http://localhost:8080/api/expenses \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"amount":42.50,"currency":"USD","category":"FOOD","description":"Groceries","tags":["home"],"expenseDate":"2026-09-05"}'

# Set overall monthly budget
curl -s -X POST http://localhost:8080/api/budgets \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"category":"ALL","amount":500,"year":2026,"month":9,"alertThresholdPercent":80}'

# Dashboard
curl -s http://localhost:8080/api/analytics/dashboard -H "Authorization: Bearer $TOKEN"
```

Expense categories: `FOOD`, `TRAVEL`, `BILLS`, `SHOPPING`, `ENTERTAINMENT`, `HEALTH`, `EDUCATION`, `OTHER`.

## Security

- Passwords are stored with **BCrypt**.
- JWTs are signed with `jwt.secret` (override with `JWT_SECRET`).
- Every service validates the same token so the gateway can stay a pass-through.

## Learning map

1. **Basics** — user-service + expense-service REST + H2
2. **Split** — each service has its own DB; expense → budget REST call
3. **Gateway + JWT** — api-gateway routes `/api/**`; shared `common-security` module
4. **Advanced** — Docker Compose, Eureka, Kafka (opt-in), Redis cache in Docker, CSV export, multi-currency field, USER/ADMIN role claim

## Tests

```bash
mvn test
```
