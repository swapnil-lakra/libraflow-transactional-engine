# LibraFlow Transactional Engine

A transactional Library & Book Lending domain model and backend service built with **Java**, **Spring Boot**, and **Spring Data JPA**, designed around strict inventory invariants, lazy-loading discipline, concurrency safeguards, and query optimization.

> **Current Status (Milestone 1 — Domain & JPA Entities Completed):**  
> Core relational entities (`Author`, `Book`, `Member`, `LoanRecord`) and the `LoanStatus` lifecycle enum are implemented with explicit foreign-key ownership, lazy associations, database indexes, optimistic locking (`@Version`), and copy-count consistency guards.

---

## Domain Model & Entity Relationships

```text
Author (1) ────────< (N) Book (1) ────────< (N) LoanRecord >──────── (1) Member
                         │                         │
                         ├─ isbn (unique)          ├─ status (ACTIVE, RETURNED, OVERDUE)
                         ├─ totalCopies            ├─ borrowedAt, dueDate, returnedAt
                         ├─ availableCopies        └─ fineAmount (DECIMAL 10,2)
                         └─ @Version
```

### Implemented Components (`com.libraflow.engine.entity`)

| Component | Role | Key Design & Integrity Details |
| :--- | :--- | :--- |
| **`LoanStatus`** | Enum | Tracks loan lifecycle states: `ACTIVE`, `RETURNED`, and `OVERDUE`. |
| **`Author`** | Aggregate / Reference Entity | Owns bidirectional helper `addBook(Book)` with `FetchType.LAZY` on `books` to prevent accidental collection loads. |
| **`Book`** | Inventory Entity | Enforces unique `isbn`, indexes `author_id`, uses `@Version` for optimistic concurrency control, and guards inventory changes via `decrementAvailableCopies()`, `incrementAvailableCopies()`, and `updateTotalCopies(int)`. |
| **`Member`** | Borrower Entity | Enforces unique `email`, tracks `membershipActive`, and maps `loanRecords` lazily. |
| **`LoanRecord`** | Transaction / Audit Entity | Maps `book_id` and `member_id` via lazy `@ManyToOne` associations, indexes lookup columns (`book_id`, `member_id`, `status`), uses `BigDecimal` for `fineAmount`, and encapsulates return state updates via `markReturned(...)`. |

---

## Key Engineering Decisions So Far

1. **Lazy Associations by Default:** All `@OneToMany` and `@ManyToOne` associations default to `FetchType.LAZY` so fetching a single entity does not trigger unintended join or secondary queries.
2. **Inventory Invariant Protection (`Book`):**
   - Creating a new `Book` initializes `availableCopies = totalCopies` after non-negative validation.
   - Updating `totalCopies` via `updateTotalCopies(newTotal)` applies the delta (`newTotal - currentTotal`) to `availableCopies` instead of overwriting it—preventing drift when copies are currently borrowed.
   - `decrementAvailableCopies()` and `incrementAvailableCopies()` guard against negative availability or exceeding `totalCopies`.
3. **Optimistic Concurrency (`@Version` on `Book`):** Prepares the inventory entity to detect concurrent modifications when multiple borrow/return operations target the same book.
4. **Safe Equality & `toString`:** Entities implement `id`-based equality (`equals`/`hashCode`) and exclude lazy collections from `toString()` to avoid `LazyInitializationException` or recursion issues.

---

## Implementation Roadmap

- [x] **Step 1 — Core JPA Entities & Enum:** `Author`, `Book`, `Member`, `LoanRecord`, `LoanStatus`
- [ ] **Step 2 — Repositories & Queries:** `JpaRepository` interfaces, derived query methods, custom JPQL `@Query` reports, and N+1 fixes (`JOIN FETCH` / `@EntityGraph`)
- [ ] **Step 3 — Transactional Workflows:** `@Transactional` `borrowBook` and `returnBook` services, rollback verification, and exception handling
- [ ] **Step 4 — REST API, DTOs & Tests:** Controllers, request/response DTOs, and `@DataJpaTest` / `@SpringBootTest` integration tests