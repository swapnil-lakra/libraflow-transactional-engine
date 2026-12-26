# LLD Class Relationship Diagram

```text
+---------------------------------------------------------------------------------------------------+
|                                      API / TRANSPORT LAYER                                      |
+---------------------------------------------------------------------------------------------------+
|  [GlobalExceptionHandler] <<@RestControllerAdvice>>                                             |
|    + handleNotFound(ResourceNotFoundException)   ──► 404                                        |
|    + handleConflict(BookNotAvailableException)   ──► 409                                        |
|    + handleOptimisticLock(OptimisticLockExc)     ──► 409                                        |
|    + handleValidation(MethodArgumentNotValid)    ──► 400                                        |
|                                                                                                   |
|  [LoanController] <<@RestController>>  (/api/loans)          [BookController] (/api/books)        |
|    - loanService : LoanService                                 - bookService : BookService        |
|    + borrowBook(BorrowRequest) : LoanResponse                  + createBook(CreateBookRequest)    |
|    + returnBook(Long loanId)   : LoanResponse                  + listAvailable() : List<BookDto>  |
|    + getActiveLoans()          : List<LoanResponse>                                             |
+---------------------------------------------------------------------------------------------------+
         │ uses DTOs                          │ uses DTOs
         ▼                                      ▼
  <<record>> BorrowRequest               <<record>> LoanResponse (flat DTO; no LAZY proxy leaks)
  <<record>> CreateBookRequest           <<record>> BookResponse

+---------------------------------------------------------------------------------------------------+
|                                     SERVICE / TX LAYER                                          |
+---------------------------------------------------------------------------------------------------+
|  [LoanService] <<@Service>>                                    [BookService] <<@Service>>       |
|    - loanRepository   : LoanRecordRepository                   - bookRepository   : BookRepository|
|    - bookRepository   : BookRepository                         - authorRepository : AuthorReposit.|
|    - memberRepository : MemberRepository                       + create(CreateBookRequest)        |
|    + @Transactional borrow(BorrowRequest) : LoanResponse       + updateCopies(id, newTotal)       |
|    + @Transactional returnBook(Long id)   : LoanResponse                                          |
|    + @Transactional(readOnly=true) findAllActive()                                              |
+---------------------------------------------------------------------------------------------------+
         │ calls                                │ calls
         ▼                                      ▼
+---------------------------------------------------------------------------------------------------+
|                                    REPOSITORY / QUERY LAYER                                       |
+---------------------------------------------------------------------------------------------------+
|  [LoanRecordRepository] <<JpaRepository>>                      [BookRepository] <<JpaRepository>> |
|    + findByMemberIdAndReturnedAtIsNull(Long)                   + findByAvailableCopiesGreaterThan |
|    + sumUnpaidFineByMemberId(Long) [@Query]                    + findByIsbn(String)               |
|    + findAllActiveWithGraph() [@EntityGraph(book,member)]                                         |
|    + findAllActiveJoinFetch() [@Query JOIN FETCH]              [AuthorRepository] <<JpaRepository>>|
|                                                                + findById(Long)                   |
|  [MemberRepository] <<JpaRepository>>                                                             |
|    + findByEmail(String)                                                                          |
+---------------------------------------------------------------------------------------------------+
         │ returns managed entities / projections
         ▼
+---------------------------------------------------------------------------------------------------+
|                                   DOMAIN / ENTITY LAYER                                         |
+---------------------------------------------------------------------------------------------------+
|  <<enum>> LoanStatus { ACTIVE, RETURNED, OVERDUE }                                                |
|                                                                                                   |
|  [Author] <<@Entity>>                  [Book] <<@Entity>>                  [Member] <<@Entity>>   |
|    - id : Long (PK)                      - id : Long (PK)                      - id : Long (PK)   |
|    - name : String                       - title : String                    - name : String    |
|    - country : String                    - isbn : String (UQ)                - email : String   |
|    - books : List<Book> [LAZY]           - totalCopies : int                 - active : boolean |
|    + addBook(Book)                       - availableCopies : int               - loans : List     |
|                                          - version : Long [@Version]         [LAZY, mappedBy]   |
|                                          - author : Author [LAZY, FK]                           |
|                                          - loans : List<LoanRecord> [LAZY]                      |
|                                          + decrementAvailableCopies()                           |
|                                          + incrementAvailableCopies()                           |
|                                          + updateTotalCopies(int)                               |
|                                                  ▲                                                |
|                                                  │ @ManyToOne (LAZY, FK: book_id)                 |
|                                          [LoanRecord] <<@Entity>>                                 |
|                                            - id : Long (PK)                                     |
|                                            - book : Book [LAZY, FK]                             |
|                                            - member : Member [LAZY, FK]                         |
|                                            - borrowedAt : LocalDateTime                         |
|                                            - dueDate : LocalDate                                |
|                                            - returnedAt : LocalDateTime                         |
|                                            - fineAmount : BigDecimal                            |
|                                            - status : LoanStatus                              |
|                                            + markReturned(LocalDateTime, BigDecimal)            |
+---------------------------------------------------------------------------------------------------+
```