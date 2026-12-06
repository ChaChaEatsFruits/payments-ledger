# payments-ledger

A small payments ledger REST API in **Java 21 + Spring Boot 4**: accounts, and money transfers between them that stay correct under retries and concurrent requests.

## What it guarantees

| Problem | How it's handled |
|---|---|
| Money appearing or vanishing | **Double-entry ledger**: every transfer writes a debit (`-amount`) and a credit (`+amount`) entry, so all entries always sum to zero and every balance can be explained. |
| A crash halfway through a transfer | Balance updates, the transfer and both ledger entries run in **one `@Transactional`** method, so they all commit or all roll back. |
| A client retrying after a lost response | Required **`Idempotency-Key`** header, stored with a **`UNIQUE` constraint**. The same key and request replays the stored transfer, and the same key with a different request is `409`. The constraint also holds when several servers race. |
| Two transfers from the same account at once (lost update) | Accounts are loaded with **`SELECT ... FOR UPDATE`** (pessimistic row locks), always **lowest id first**, so opposite transfers cannot deadlock. |
| Overdrafts and bad input | `Account.debit()` refuses overdrafts (`422`). Bean Validation rejects missing fields, non-positive amounts and more than 2 decimals (`400`). Unknown accounts are `404`. All errors are RFC 9457 Problem Details. |
| Floating-point rounding | Money is `BigDecimal` and `DECIMAL(19,2)`, never `double`. |

## API

| Method | Path | Notes |
|---|---|---|
| `POST` | `/accounts` | `{"ownerName": "Aadi", "initialBalance": 1000.00}` → `201` |
| `GET` | `/accounts`, `/accounts/{id}` | |
| `POST` | `/transfers` | header `Idempotency-Key: <unique id>`, body `{"fromAccountId": 1, "toAccountId": 2, "amount": 100.00}` → `201` |

## Run

```bash
./mvnw spring-boot:run          # or: docker build -t payments-ledger . && docker run -p 8080:8080 payments-ledger
./mvnw test                     # unit, integration and concurrency tests
```

Data lives in an in-memory H2 database (console at `/h2-console`, JDBC URL `jdbc:h2:mem:ledger`), so it resets on restart.

## Tests

- `AccountTest`: debit boundaries (less than, equal to, more than the balance).
- `ConcurrentTransferTest`: 150 parallel transfers of 10.00 from an account holding 1000.00. Exactly 100 must succeed, the balances must end at 0 and 1000, and the ledger must match. Without row locks this test fails (all 150 succeed).
- CI (GitHub Actions) runs the tests, builds the Docker image, and smoke-tests a transfer and its retry against the running container.

## Structure

```
account/   Account entity (debit/credit rules), repository with locking query, service, controller
transfer/  Transfer and LedgerEntry entities, TransferService (idempotency, locking, double-entry), controller
common/    GlobalExceptionHandler: domain exceptions → HTTP status + Problem Details
```

## Not done (next steps)

PostgreSQL instead of H2 (with Testcontainers in tests), authentication, multiple currencies, and storing an initial deposit as a ledger entry (opening balances are currently set directly).
