# ASCII ER Diagram (`libraflow-transactional-engine`)

```text
+-----------------------------------+
|              authors              |
+-----------------------------------+
| PK  id               BIGINT       |
|     name             VARCHAR(120) |
|     country          VARCHAR(80)  |
+-----------------------------------+
                 │
                 │ 1
                 │ writes
                 ▼ N (FK: author_id, IDX: idx_books_author_id)
+-----------------------------------+          +-----------------------------------+
|               books               |          |              members              |
+-----------------------------------+          +-----------------------------------+
| PK  id               BIGINT       |          | PK  id               BIGINT       |
| FK  author_id        BIGINT (NN)  |          |     name             VARCHAR(120) |
| UQ  isbn             VARCHAR(32)  |          | UQ  email            VARCHAR(150) |
|     title            VARCHAR(180) |          |     membership_active BOOLEAN     |
|     total_copies     INT (NN)     |          +-----------------------------------+
|     available_copies INT (NN)     |                            │
|     version          BIGINT       |                            │ 1
|       [@Version / optimistic lock]|                            │ borrows
+-----------------------------------+                            ▼ N (FK: member_id, IDX: idx_loan_member_id)
                 │                               +-----------------------------------+
                 │ 1                             |           loan_records            |
                 │ lent_via                      +-----------------------------------+
                 ▼ N (FK: book_id,               | PK  id               BIGINT       |
                 |    IDX: idx_loan_book_id)     | FK  book_id          BIGINT (NN)  |
                 +──────────────►◄───────────────┤ FK  member_id        BIGINT (NN)  |
                                                 |     borrowed_at      TIMESTAMP    |
                                                 |     due_date         DATE         |
                                                 |     returned_at      TIMESTAMP    |
                                                 |     fine_amount      DECIMAL(10,2)|
                                                 |     status           VARCHAR(20)  |
                                                 |       [ACTIVE|RETURNED|OVERDUE]   |
                                                 |       [IDX: idx_loan_status]      |
                                                 +-----------------------------------+
```