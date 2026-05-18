# Payment Transaction API

Payment Transaction API is a Java Spring Boot practice project that simulates a simple wallet/payment backend.

The project demonstrates:

- User registration and login
- JWT authentication
- Role-based authorization with `USER` and `ADMIN`
- Wallet balance lookup
- Internal money transfer
- Transaction history
- Withdrawal request simulation
- Admin withdrawal approval/rejection
- PostgreSQL transactions for atomic balance updates
- Redis rate limiting and caching
- Flyway database migrations
- OpenAPI/Swagger documentation
- Docker and Docker Compose setup

## Tech Stack

- Java 17
- Spring Boot 3.5
- Maven
- Spring Web
- Spring Security
- Spring Data JPA / Hibernate
- PostgreSQL
- Redis
- Flyway
- Springdoc OpenAPI / Swagger UI
- Docker / Docker Compose
- JUnit 5

## Project Structure

```text
payment-api/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
├── src/main/java/com/example/paymentapi/
│   ├── auth/
│   ├── wallet/
│   ├── transaction/
│   ├── withdrawal/
│   ├── user/
│   ├── audit/
│   ├── common/
│   ├── config/
│   └── health/
└── src/main/resources/
    ├── application.yml
    └── db/migration/
        ├── V1__init_schema.sql
        └── V2__seed_admin.sql
```

## API Endpoints

### Auth

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Register user and create wallet |
| `POST` | `/api/v1/auth/login` | Login and receive JWT |

### Wallet

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/v1/wallets/me` | Get current user wallet balance |

### Transfer

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/v1/transfers` | Transfer money to another user |

### Transactions

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/v1/transactions` | Get transaction history |
| `GET` | `/api/v1/transactions/{id}` | Get transaction detail |

### Withdrawals

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/v1/withdrawals` | Create withdrawal request |
| `GET` | `/api/v1/withdrawals` | List current user withdrawals |
| `GET` | `/api/v1/withdrawals/{id}` | Get withdrawal detail |

### Admin

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/v1/admin/withdrawals/{id}/approve` | Approve withdrawal |
| `POST` | `/api/v1/admin/withdrawals/{id}/reject` | Reject withdrawal |

### Health

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/v1/health` | Simple app health |
| `GET` | `/actuator/health` | Spring Actuator health |

## Requirements

Install these tools first:

```bash
java -version
./mvnw -version
docker --version
docker compose version
```

Expected Java version: Java 17.

## Run Locally

Go to the project folder:

```bash
cd /home/miyuki/java-project/payment-api/payment-api
```

Start PostgreSQL and Redis:

```bash
docker compose up -d postgres redis
```

Run Spring Boot app:

```bash
./mvnw spring-boot:run
```

Open Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

Health check:

```bash
curl http://localhost:8080/api/v1/health
curl http://localhost:8080/actuator/health
```

## Run Everything with Docker

```bash
cd /home/miyuki/java-project/payment-api/payment-api
docker compose up --build
```

Stop containers:

```bash
docker compose down
```

Stop containers and remove database volume:

```bash
docker compose down -v
```

## Fix Port 8080 Already in Use

If you see this error:

```text
Web server failed to start. Port 8080 was already in use.
```

Find the process:

```bash
ss -ltnp | grep ':8080'
```

Stop it by PID:

```bash
kill <PID>
```

If it is a Docker container:

```bash
docker ps
```

Then stop the container:

```bash
docker stop <container_id>
```

Alternative: run the app on another port:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

Then use:

```text
http://localhost:8081/swagger-ui.html
```

## Build and Test

Run unit/context tests:

```bash
./mvnw test
```

Build JAR:

```bash
./mvnw clean package
```

Run built JAR:

```bash
java -jar target/payment-api-0.0.1-SNAPSHOT.jar
```

## Environment Variables

| Variable | Default | Description |
| --- | --- | --- |
| `DATABASE_HOST` | `localhost` | PostgreSQL host |
| `DATABASE_PORT` | `5432` | PostgreSQL port |
| `DATABASE_NAME` | `payment_db` | PostgreSQL database |
| `DATABASE_USER` | `payment` | PostgreSQL username |
| `DATABASE_PASSWORD` | `payment` | PostgreSQL password |
| `REDIS_HOST` | `localhost` | Redis host |
| `REDIS_PORT` | `6379` | Redis port |
| `JWT_SECRET` | `change-this-secret-change-this-secret` | JWT signing secret |
| `JWT_EXPIRATION_SECONDS` | `3600` | Token expiration time |

## Test API with Curl

### 1. Register user 1

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@example.com","password":"Password@123","fullName":"User One"}'
```

### 2. Register user 2

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user2@example.com","password":"Password@123","fullName":"User Two"}'
```

### 3. Login user 1

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@example.com","password":"Password@123"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['accessToken'])")
```

Check token:

```bash
echo $TOKEN
```

### 4. Get wallet balance

```bash
curl http://localhost:8080/api/v1/wallets/me \
  -H "Authorization: Bearer $TOKEN"
```

### 5. Add test balance manually

This project does not include a deposit endpoint, so add balance directly for testing:

```bash
docker exec -it payment-postgres psql -U payment -d payment_db
```

Inside `psql`:

```sql
UPDATE wallets SET balance = 1000000 WHERE user_id = 1;
SELECT * FROM wallets;
\q
```

### 6. Transfer money from user 1 to user 2

```bash
curl -X POST http://localhost:8080/api/v1/transfers \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: transfer_test_001" \
  -d '{"toUserId":2,"amount":"100000.00","description":"Lunch payment"}'
```

### 7. Get transaction history

```bash
curl "http://localhost:8080/api/v1/transactions?limit=20" \
  -H "Authorization: Bearer $TOKEN"
```

### 8. Create withdrawal

```bash
curl -X POST http://localhost:8080/api/v1/withdrawals \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: withdrawal_test_001" \
  -d '{"amount":"50000.00","bankAccount":"9704000000000000"}'
```

### 9. List withdrawals

```bash
curl http://localhost:8080/api/v1/withdrawals \
  -H "Authorization: Bearer $TOKEN"
```

### 10. Login admin

Default admin is created by Flyway migration:

```text
Email: admin@example.com
Password: Password@123
```

```bash
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"Password@123"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['accessToken'])")
```

### 11. Approve withdrawal

Replace `1` with the withdrawal id:

```bash
curl -X POST http://localhost:8080/api/v1/admin/withdrawals/1/approve \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

### 12. Reject withdrawal

Replace `1` with the withdrawal id:

```bash
curl -X POST http://localhost:8080/api/v1/admin/withdrawals/1/reject \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"reason":"Invalid bank account"}'
```

## Swagger Test

Open:

```text
http://localhost:8080/swagger-ui.html
```

Click **Authorize** and enter:

```text
Bearer <your_access_token>
```

Then call protected endpoints directly from Swagger.

## Error Response Format

```json
{
  "statusCode": 400,
  "code": "INSUFFICIENT_BALANCE",
  "message": "Insufficient balance",
  "details": [],
  "timestamp": "2026-05-15T10:00:00Z",
  "path": "/api/v1/transfers"
}
```

## Notes

- Money is stored as `BigDecimal`, not `double`.
- Transfer and withdrawal creation require `Idempotency-Key` header.
- Login, transfer, and withdrawal endpoints are rate-limited by Redis.
- Wallet and transaction detail responses are cached with Redis.
- PostgreSQL schema is managed by Flyway migrations.
