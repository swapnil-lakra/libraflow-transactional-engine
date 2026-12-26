# LibraFlow Transactional Engine

A transactional Library & Book Lending backend built with **Java 25**, **Spring Boot 4.2.0**, **Spring Data JPA (Hibernate 7)**, **PostgreSQL (`pgtest`)**, and **H2**. Focused on strict inventory invariants, OSIV-safe reads, N+1 prevention, and optimistic concurrency control.

## Current Status
**Phase 6 Completed (Recruiter-Ready Hardening & Verification):**
- Core domain model (`Author`, `Book`, `Member`, `LoanRecord`, `LoanStatus`) with optimistic locking (`@Version`) on `Book`.
- OSIV disabled (`spring.jpa.open-in-view=false`) with explicit `JOIN FETCH` / `@EntityGraph` query paths.
- Centralized API error responses via `GlobalExceptionHandler` (`400`, `404`, `409`).
- Verified test suite covering transactional flows, duplicate-return guards, N+1 query counts, and `@Version` conflicts.

## Domain Model & Relationships

```text
Author (1) ────────< (N) Book (1) ────────< (N) LoanRecord >──────── (1) Member
                         │                         │
                         ├─ isbn (unique)          ├─ status (ACTIVE, RETURNED, OVERDUE)
                         ├─ totalCopies            ├─ borrowedAt, dueDate, returnedAt
                         ├─ availableCopies        └─ fineAmount (DECIMAL 10,2)
                         └─ @Version
```

## Key Engineering Decisions & ADRs

1. **Disable OSIV (`spring.jpa.open-in-view=false`):** Prevents persistence contexts from staying open during serialization; controllers map DTOs from queries that explicitly fetch required associations (`author`, `book`, `member`).
2. **Inventory Invariants & Due Dates:** `Book` guards copy deltas (`updateTotalCopies`, `decrementAvailableCopies`, `incrementAvailableCopies`), and `LoanService.borrowBook` computes `dueDate` from `DEFAULT_LOAN_DAYS`.
3. **Deterministic N+1 Guardrails:** `LoanRecordRepositoryNPlusOneTest` uses Hibernate `Statistics` (`prepareStatementCount == 1`) after `flush()` + `clear()` to verify both `@EntityGraph` and `JOIN FETCH` queries.
4. **Optimistic Concurrency Testing:** `BookOptimisticLockingTest` isolates concurrent updates in `REQUIRES_NEW` transactions so L1 cache merging does not mask `ObjectOptimisticLockingFailureException`.

## Incident & Debugging Log

- **JPQL Entity Casing:** Fixed `Book` vs `book` mismatch in JPQL queries.
- **Service Wiring:** Ensured `@Service` stereotype and constructor injection alignment for `LoanService`.
- **Duplicate Return & Due-Date Bug:** Hardened return idempotency/conflict handling and corrected `borrowBook` to apply `DEFAULT_LOAN_DAYS`.
- **Test Fixture Collision (`members_email_key`):** Removed duplicate seeding inside `LoanRecordRepositoryNPlusOneTest` so `@BeforeEach` fixtures stay unique across assertions.

## Running Tests

- Run full suite: `mvn test`
- Repository N+1 checks use the `pgtest` PostgreSQL profile; service transaction tests run against H2.

