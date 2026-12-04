# payments-ledger

**Goal:** a payments ledger REST API in Java + Spring Boot, built in about a week, that Aadi understands well enough to defend in the PayPal technical round.
**User:** Aadi and his interviewer (learning and portfolio project).

**Smallest version:** accounts; transfers with double-entry ledger entries; no overdrafts; idempotency keys; correct under concurrent transfers; proven by tests. **Non-goals:** auth, frontend, multi-currency, Trading Floor integration, Kafka or microservices.

## Week 1 (about 2–3 h/day)
1. Setup, `Account` entity, `GET /accounts/{id}` (controller → service → repository).
2. Database: create and list accounts (JPA).
3. `POST /transfers`: debit and credit in one `@Transactional`.
4. Validation, `InsufficientFundsException`, global error handler (400/404/409/422).
5. Idempotency keys via a DB unique constraint (compare `..\trading-floor\backend\orders.py`).
6. Concurrency: row locking and a 100-concurrent-transfers test; PostgreSQL in Docker.
7. GitHub Actions CI, Dockerfile, README, then a mock interview.

## Second brain
Vault: `C:\Users\Aadinarayan R\brain`. Before planning or deciding, read `index.md`, `areas/startup/_moc.md`, `projects/payments-ledger.md`, `areas/ai-learning/learning-style-build-along.md` and `areas/people/coaching-style-push-hard.md`. The vault is read-only, except for appending a handoff to `inbox/<date>-payments-ledger.md` at the end of each session (decisions, what was built, next steps, to-dos, Aadi's words verbatim). No passwords, ID numbers or bank details in any file.

## How to work with me
- Build along with explanations: show the pattern, let Aadi write the meaningful parts (business logic, checks), then review them. Explain every Spring annotation the first time it appears.
- Be honest and push; no padding. Ask one question at a time when unsure.
- After each step, give a one-line "how I'd explain this in an interview" summary.

## Project rules
- Stack: Java 21 (Temurin), Spring Boot 4.2 (generated 2026-12-04; most tutorials still show Boot 3, which is almost the same), Maven wrapper (`mvnw`, no global Maven), Spring Data JPA, H2 then PostgreSQL, JUnit 5. IDE: IntelliJ IDEA.
- Run: (fill in on Day 1)
- Test: (fill in on Day 1)
