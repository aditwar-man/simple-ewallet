# E-Wallet Interview Project (Java + Spring Boot)

This project implements a simple e-wallet system with thread-safe credit and debit operations,
REST endpoints, and a concurrency unit test.

## How it's implemented (short)
- Java 17 + Spring Boot
- H2 in-memory database for easy testing (no external DB needed)
- `EWalletSystem` component implements **per-user ReentrantLock** + `@Transactional` db updates.
- REST endpoints:
  - `POST /api/users/create` -> body `{ "username": "userTest1"`
  - `GET /api/users/{id}/balance`
  - `POST /api/transactions/credit` -> body `{ "user_id": 1, "amount": 100.00 }`
  - `POST /api/transactions/debit`  -> body `{ "user_id": 1, "amount": 50.00 }`
- Unit test `EWalletConcurrencyTest` starts 100 threads, each doing 100 credit tx of 1000
  and verifies final balance is `10_000_000`.

## Run locally
Requires Java 17 and Maven.

1. Build:
   ```
   mvn -DskipTests clean package
   ```

2. Run:
   ```
   mvn spring-boot:run
   ```

3. Execute tests:
   ```
   mvn test -Dtest=EWalletConcurrencyTest
   ```

## Notes / Explanation
- Thread-safety is achieved by using a `ConcurrentHashMap<Long, ReentrantLock>` to lock per-user during updates.
- Each credit/debit method is `@Transactional` so DB changes roll back on exception.
- Logging is added (SLF4J) to help trace before/after balances and transaction IDs for debugging.
