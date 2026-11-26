# Digital Wallet API

A mini banking REST API built with Spring Boot. Users register, open accounts, and
deposit, withdraw and transfer money, with a full transaction history. Written as a
hands-on project to work through core Spring Boot, JPA and security concepts.

## Tech Stack

- Java 25
- Spring Boot 4 (Spring Web, Spring Data JPA, Spring Security)
- PostgreSQL
- Flyway for database migrations
- JWT authentication (jjwt)
- BCrypt password hashing
- Maven

## Features

- User registration and JWT-based login
- Multiple accounts per user, each with its own account number, currency and balance
- Deposits, withdrawals and transfers between accounts
- Paginated transaction history, newest first
- Monetary amounts handled with `BigDecimal` throughout
- Optimistic locking (`@Version`) to prevent lost updates under concurrent operations
- Transfers are atomic: debit, credit and both ledger entries commit together or not at all
- Ownership checks so users can only access their own accounts
- Role-based access control (`USER`, `ADMIN`)
- Consistent JSON error responses with appropriate HTTP status codes

## Getting Started

### Prerequisites

- JDK 25
- PostgreSQL running locally on port 5432

### Setup

Create the database:

```sql
CREATE DATABASE wallet_db;
```

Update the credentials in `src/main/resources/application-dev.yml` if yours differ
from the defaults.

### Run

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`. Flyway applies the schema migrations
automatically on first start.

## API Endpoints

All endpoints are prefixed with `/api/v1`.

### Public

| Method | Endpoint | Description |
|---|---|---|
| GET | `/ping` | Health check |
| POST | `/users` | Register a new user |
| POST | `/auth/login` | Log in, returns a JWT |

### Authenticated

Send the token as `Authorization: Bearer <token>`.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/users/me` | Current user's profile |
| POST | `/accounts` | Open an account for the current user |
| GET | `/accounts` | List the current user's accounts |
| GET | `/accounts/{id}` | Get one account (owner or admin only) |
| POST | `/accounts/{id}/deposits` | Deposit money |
| POST | `/accounts/{id}/withdrawals` | Withdraw money |
| POST | `/accounts/{id}/transfers` | Transfer to another account |
| GET | `/accounts/{id}/transactions` | Paginated transaction history |

### Admin only

| Method | Endpoint | Description |
|---|---|---|
| GET | `/users` | List all users |
| GET | `/users/{id}` | Get any user by id |

## Example

```bash
# Register
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Jane Doe","email":"jane@example.com","password":"secret12345"}'

# Log in
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"jane@example.com","password":"secret12345"}'

# Open an account
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"currency":"EUR"}'
```

## Error Responses

Errors share one shape, so clients can handle them uniformly:

```json
{
  "timestamp": "2026-11-26T20:15:30.123Z",
  "status": 404,
  "error": "Not Found",
  "message": "Account not found: 42",
  "path": "/api/v1/accounts/42",
  "fieldErrors": null
}
```

| Status | Meaning |
|---|---|
| 400 | Validation failed, or an invalid operation such as a self-transfer |
| 401 | Missing, invalid or expired token, or bad login credentials |
| 403 | Authenticated, but not allowed to access this resource |
| 404 | Resource not found |
| 409 | Duplicate email, or a concurrent modification conflict |
| 422 | Insufficient funds |

## Project Structure

Organized by feature rather than by layer:

```
com.blessy.digital_wallet
├── user          User entity, service, controller, repository
├── account       Account entity and balance operations
├── transaction   Deposits, withdrawals, transfers and history
├── security      JWT, authentication and authorization
└── common        Shared exceptions and global error handling
```

## Notes on Design

- **`BigDecimal` for money.** Binary floating point cannot represent decimal
  fractions exactly, so `double` accumulates rounding errors across calculations.
- **Business rules live in the entities.** `Account.debit()` performs the balance
  check itself, so it is impossible to withdraw money without it running. There is
  no `setBalance`.
- **Flyway owns the schema.** `ddl-auto` is set to `validate`, so Hibernate only
  checks that the entities match the migrated database and fails fast if they
  diverge.
- **Identity comes from the token.** No endpoint accepts an owner id from the
  client, which avoids insecure direct object references.

## Roadmap

- Docker and Docker Compose
- Unit and integration tests (JUnit 5, Mockito, Testcontainers)
- OpenAPI/Swagger documentation
- CI pipeline with GitHub Actions
- Angular frontend