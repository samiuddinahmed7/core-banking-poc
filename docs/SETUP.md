# Setup

## Prerequisites

* JDK 17 or newer (`java -version`)
* Maven 3.9 or newer (`mvn -v`)
* Node.js 18 or newer (`node -v`) and npm
* Free ports: 3000 (frontend), 8081 (System 1), 8082 (System 2)

## Start order

Always start System 2 before System 1, because System 1 calls into System 2 at request time.

### 1. System 2 (Core Banking)

```bash
cd system2-core
mvn spring-boot:run
```

On startup the console prints the seeded demo accounts and cards. The H2 console is available at http://localhost:8082/h2-console (JDBC URL `jdbc:h2:mem:corebank`, user `sa`, no password).

### 2. System 1 (Gateway)

```bash
cd system1-gateway
mvn spring-boot:run
```

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

Visit http://localhost:3000 and sign in with one of the seeded accounts.

## Building jars

```bash
cd system2-core && mvn clean package
cd ../system1-gateway && mvn clean package
java -jar system2-core/target/system2-core-1.0.0.jar
java -jar system1-gateway/target/system1-gateway-1.0.0.jar
```

## Environment overrides

System 1 (`system1-gateway/src/main/resources/application.yml`):

* `app.system2.base-url` (default `http://localhost:8082`)
* `app.routing.supported-prefixes` (default `[ "4" ]`)
* `server.port` (default 8081)

System 2 (`system2-core/src/main/resources/application.yml`):

* `app.security.jwt.secret` base64 encoded HMAC SHA 256 key
* `app.security.card-encryption.key` base64 encoded 32 byte AES key
* `app.security.jwt.expiration-ms` (default 3600000)
* `server.port` (default 8082)

Frontend (`frontend/.env.local` optional):

```
VITE_SYSTEM1_URL=http://localhost:8081
VITE_SYSTEM2_URL=http://localhost:8082
```
