# Book Service

The book catalog and the physical copies of each book.

- Port: 8082
- Eureka name: book-service
- Database: book_db
- Swagger: http://localhost:8082/swagger-ui.html

The user comes from the X-User-Id and X-User-Role headers. The gateway sets them after checking the JWT. In Swagger you type them yourself.

## Endpoints

| Method and path | Who | What it does |
|---|---|---|
| GET /api/books | any | All books with copy counts |
| GET /api/books?keyword= | any | Search title, author, ISBN, category |
| GET /api/books/{id} | any | One book |
| GET /api/books/{id}/availability | any | true if a copy is available |
| POST /api/books | LIBRARIAN | Add a book |
| PUT /api/books/{id} | LIBRARIAN | Update a book |
| DELETE /api/books/{id} | LIBRARIAN | Delete a book and its copies |
| GET /api/books/{bookId}/copies | any | Copies of a book |
| POST /api/books/{bookId}/copies | LIBRARIAN | Add a copy |
| GET /api/books/copies/{id} | any | One copy (Loan Service uses it) |
| PUT /api/books/copies/{id} | LIBRARIAN | Change barcode or shelf |
| DELETE /api/books/copies/{id} | LIBRARIAN | Remove a copy |
| POST /api/books/copies/{id}/borrow | LIBRARIAN | AVAILABLE to BORROWED |
| POST /api/books/copies/{id}/return | LIBRARIAN | BORROWED to AVAILABLE |

The last two are called by Loan Service. The gateway blocks them for outside callers.

## Business rules

- ISBN is unique and barcode is unique.
- A book with a borrowed copy cannot be deleted.
- A borrowed copy cannot be removed.
- Borrowing is one atomic update, so two requests cannot take the same copy.
- Returning a copy that is already available does nothing.

## Settings

| Variable | Default |
|---|---|
| DB_URL | jdbc:mysql://localhost:3306/book_db |
| DB_USERNAME / DB_PASSWORD | root / root12345 |
| EUREKA_URL | http://localhost:8761/eureka/ |
| library.seed.enabled | true (seven sample books on first start) |

The port is fixed at 8082 in application.yml.

## Run

    docker compose up --build book-service

Or without Docker:

    mvn spring-boot:run

db/schema.sql has the table definitions if you want to create the database by hand.

## OCL

    context BookCopy inv ValidBarcode:
      self.barcode.size() > 0
    -- @NotBlank on CopyRequest, NOT NULL in the database

    context Book inv UniqueIsbn:
      Book.allInstances()->isUnique(isbn)
    -- BookService.addBook/updateBook, UNIQUE(isbn)

    context BookCopy inv UniqueBarcode:
      BookCopy.allInstances()->isUnique(barcode)
    -- BookCopyService.addBookCopy/updateBookCopy, UNIQUE(barcode)

    context BookCopy::markAsBorrowed()
      pre  CopyMustBeAvailable: self.copyStatus = CopyStatus::AVAILABLE
      post CopyBecomesBorrowed: self.copyStatus = CopyStatus::BORROWED
    -- BookCopy.markAsBorrowed() and the atomic BookCopyRepository.changeStatus (0 rows changed gives 409)

    context BookService::deleteBook(b : Book)
      pre: b.copies->forAll(c | c.copyStatus <> CopyStatus::BORROWED)
    -- BookService.deleteBook

    context BookCopyService::returnCopy(c : BookCopy)
      post: c.copyStatus = CopyStatus::AVAILABLE
    -- BookCopyRepository.changeStatus(id, BORROWED, AVAILABLE)

## AOP

- ExecutionTimeAspect (@Around): time of every service method.
- ServiceAuditAspect (@AfterReturning): audit line after add, update, delete, borrow and return methods.
- ServiceAuditAspect (@AfterThrowing): warning when a service method throws.
