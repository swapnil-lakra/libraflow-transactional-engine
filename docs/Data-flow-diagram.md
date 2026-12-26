# End-to-End ASCII Data Flow Diagram

```text
[Client / Postman / Swagger]
       │
       │  (1) HTTP Request + DTO JSON (e.g., POST /api/loans/borrow)
       ▼
[REST Controller]  (@Valid, no business logic, no @Entity exposure)
       │
       │  (2) Calls Service method
       ▼
[@Service + @Transactional]  (Transaction & Persistence Context boundary)
       │
       ├──► (3a) Validate Member (active?) & Book (availableCopies > 0?)
       │
       ├──► (3b) Mutate State: Book.decrementAvailableCopies() [@Version check]
       │                     + create LoanRecord(ACTIVE)
       │
       ├──► (3c) Exception? ──► ROLLBACK entire TX (no partial DB writes)
       │
       ▼
[Spring Data JPA Repositories]
       │  • Derived queries (findByMemberIdAndReturnedAtIsNull)
       │  • @Query (JPQL aggregations / unpaid fines)
       │  • JOIN FETCH / @EntityGraph (prevents N+1 on GET /api/loans)
       ▼
[Hibernate / JDBC]  (Dirty checking on flush, SQL + bind params)
       │
       ▼
[PostgreSQL / MySQL]  (ACID commit, indexes, unique constraints, @Version)
       │
       │  (4) Mapped Response DTO (inside TX so LAZY fields are safe)
       ▼
[Global Exception Handler (@RestControllerAdvice)]  ──► 400 / 404 / 409 JSON
       │
       ▼
[Client]  (201 Created / 200 OK JSON)

```