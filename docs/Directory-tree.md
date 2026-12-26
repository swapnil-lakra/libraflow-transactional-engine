# Directory Tree

```text
libraflow-transactional-engine/
├── .gitattributes
├── .gitignore
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
├── LICENSE
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── libraflow/
    │   │           └── libraflow_transactional_engine/
    │   │               ├── LibraflowEngineApplication.java
    │   │               ├── config/
    │   │               │   └── JpaConfig.java
    │   │               ├── controller/
    │   │               │   ├── AuthorController.java
    │   │               │   ├── BookController.java
    │   │               │   ├── LoanController.java
    │   │               │   └── MemberController.java
    │   │               ├── dto/
    │   │               │   ├── request/
    │   │               │   │   ├── BorrowBookRequest.java
    │   │               │   │   ├── CreateAuthorRequest.java
    │   │               │   │   ├── CreateBookRequest.java
    │   │               │   │   ├── CreateMemberRequest.java
    │   │               │   │   └── UpdateBookCopiesRequest.java
    │   │               │   └── response/
    │   │               │       ├── AuthorResponse.java
    │   │               │       ├── BookResponse.java
    │   │               │       ├── LoanResponse.java
    │   │               │       └── MemberResponse.java
    │   │               ├── entity/
    │   │               │   ├── Author.java          
    │   │               │   ├── Book.java            
    │   │               │   ├── LoanRecord.java      
    │   │               │   ├── LoanStatus.java      
    │   │               │   └── Member.java          
    │   │               ├── exception/
    │   │               │   ├── ApiErrorResponse.java
    │   │               │   ├── BookNotAvailableException.java
    │   │               │   ├── GlobalExceptionHandler.java
    │   │               │   ├── InactiveMemberException.java
    │   │               │   └── ResourceNotFoundException.java
    │   │               ├── repository/
    │   │               │   ├── AuthorRepository.java
    │   │               │   ├── BookRepository.java
    │   │               │   ├── LoanRecordRepository.java
    │   │               │   └── MemberRepository.java
    │   │               └── service/
    │   │                   ├── BookService.java
    │   │                   └── LoanService.java
    │   └── resources/
    │       ├── application.yml
    │       ├── application-dev.yml
    │       └── db/
    │           └── migration/                 # Optional: Flyway/Liquibase SQL scripts
    └── test/
        └── java/
            └── com/
                └── libraflow/
                    └── libraflow_transactional_engine/
                        ├── repository/
                        │   └── LoanRecordRepositoryNPlusOneTest.java
                        └── service/
                            └── LoanServiceTransactionTest.java
```