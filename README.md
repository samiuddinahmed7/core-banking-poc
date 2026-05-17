# Core Banking POC

A two service Spring Boot + React proof of concept that simulates a simplified core banking system. It demonstrates transaction processing (withdrawals and top ups), card validation, PIN authentication with SHA 256 hashing, AES 256 card encryption at rest, and a role based UI for Super Admin and Customer users.

## Architecture

```
+-------------+      +---------------------+      +---------------------+
|  React UI   | ---> | System 1: Gateway   | ---> | System 2: Core Bank |
|  port 3000  |      | port 8081           |      | port 8082 (H2)      |
+-------------+      +---------------------+      +---------------------+
       |                                                    ^
       |  Login / dashboards / reports (JWT auth)           |
       +----------------------------------------------------+
```

* System 1 (port 8081) accepts transaction requests over REST, validates them, and routes to System 2 only when the card number starts with `4` (simulated Visa range).
* System 2 (port 8082) owns the card vault and the transaction journal. It authenticates PINs against SHA 256 hashes, encrypts card numbers with AES 256 GCM at rest, applies balance updates inside a database transaction, and exposes reporting endpoints protected by JWT auth (roles: SUPER_ADMIN, CUSTOMER).
* The React UI talks to System 2 for auth and reporting, and to System 1 for submitting transactions.

## Repository layout

```
core-banking-poc/
  system1-gateway/      Spring Boot transaction gateway
  system2-core/         Spring Boot core banking with H2
  frontend/             React (Vite) role based UI
  docs/                 API, setup, test cases
```

## Quick start

Prerequisites: Java 17+, Maven 3.9+, Node 18+.

Open three terminals.

```bash
# Terminal 1: System 2 (must start first)
cd system2-core
mvn spring-boot:run

# Terminal 2: System 1
cd system1-gateway
mvn spring-boot:run

# Terminal 3: Frontend
cd frontend
npm install
npm run dev
```

Then visit http://localhost:3000.

Seeded demo accounts (printed on System 2 startup):

| Username | Password  | Role        | Card               | PIN  | Balance |
|----------|-----------|-------------|--------------------|------|---------|
| admin    | admin123  | SUPER_ADMIN | n/a                | n/a  | n/a     |
| alice    | alice123  | CUSTOMER    | 4111111111111111   | 1234 | 1500.00 |
| bob      | bob123    | CUSTOMER    | 4222222222222222   | 5678 |  250.50 |
| bob      | bob123    | CUSTOMER    | 5555444433332222   | 9999 |  500.00 (unsupported range, declined by System 1) |

See `docs/SETUP.md`, `docs/API.md`, and `docs/TEST_CASES.md` for full details.

## Security highlights

* PINs are stored only as SHA 256 hex hashes (never plain text, never logged). Verification uses constant time comparison.
* Card numbers are encrypted at rest with AES 256 GCM. A deterministic SHA 256 lookup hash is stored alongside so cards can be looked up in O(1) without decryption.
* Logging redacts card numbers down to the last four digits.
* JWT auth (HMAC SHA 256) on the user facing endpoints. Role based access control via Spring Security.
* H2 in memory database for POC simplicity. Production deployment would swap in a real KMS managed key and a durable database.

## Tech stack

Backend: Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA, H2, jjwt, Lombok, Bean Validation.
Frontend: React 18, React Router 6, Vite.
