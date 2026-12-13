
# Library-project
Software Engineering-2 project, Faculty of Computers & Artificial Intelligence, Capital University.

A library system built as Spring Boot microservices. Members search books and ask to borrow, return and renew them. Librarians approve requests, confirm returns and record cash payments of fines. Admins manage accounts and library settings.

## Team: 2



| Name | ID | Part |
|---|---|---|
| [Eyad Yasser] | [212400188] | Member Service |
| [Habiba Mohamed Shafik] | [212400657] | Book Service, API Gateway,OCL documentation |
| [Razan Mohamed] | [212401660] | Finea Service, Frontend |
| [Mohamed Ahmed] | [212400363] | ERD, Docker, Eureka server, linking the project |
| [Aisha Yasser] | [212400335] | All the diagrams, SRS |
| [Habiba Hassan] | [212400324] | Loan service |

## Services and ports

| Service | Folder | Eureka name | Port | Swagger UI / dashboard |
|---|---|---|---|---|
| Eureka Server | `eureka-server` | | 8761 | http://localhost:8761 |
| API Gateway | `api-gateway` | `api-gateway` | 8085 | |
| Member Service | `member-service` | `member-service` | 8086 | http://localhost:8086/swagger-ui.html |
| Book Service | `book-service` | `book-service` | 8082 | http://localhost:8082/swagger-ui.html |
| Loan Service | `loans-service` | `loan-service` | 8083 | http://localhost:8083/swagger-ui.html |
| Fine Service | `fines-service` | `fines-service` | 8084 | http://localhost:8084/swagger-ui.html |
| Frontend | `Frontend` | | 3000 / 5500 | |

The frontend and Postman call only the API Gateway (`http://localhost:8085`). The gateway routes by service name through Eureka:

| Path | Service |
|---|---|
| `/api/books/**` | book-service |
| `/api/loans/**` | loan-service |
| `/api/fines/**` | fines-service |

Each service has its own MySQL database: `book_db`, `loan_db`, `fines_db` and the Member Service database. Services never read each other's databases; they call each other's APIs.

## Tech stack

- Java 17, Spring Boot 3, Spring Cloud (Eureka, Gateway, OpenFeign)
- Spring Security with JWT, BCrypt for passwords
- Spring Data JPA, MySQL 8
- Spring AOP, springdoc-openapi (Swagger UI)
- Docker and Docker Compose
- Frontend: HTML, CSS, JavaScript

## Run with Docker

You need Docker and Docker Compose.

```sh
git clone <repository-url>
cd <repository-folder>
docker compose up --build -d
```

Then open the Eureka dashboard at http://localhost:8761 and check that all services are registered.

## Run without Docker

You need Java 17, Maven and MySQL 8. Start the services in this order, each one in its own terminal:

1. `eureka-server`
2. `member-service`
3. `book-service`
4. `loans-service`
5. `fines-service`
6. `api-gateway`

```sh
cd <service-folder>
./mvnw spring-boot:run
```

Each service creates its database on first start (`createDatabaseIfNotExist=true`). The SQL scripts are also in `db/schema.sql` inside the Book and Loan services.

### Settings

These values can be changed with environment variables. Use the same `JWT_SECRET` and `INTERNAL_SERVICE_API_KEY` in every service that uses them.

| Variable | Used by | Meaning | Default |
|---|---|---|---|
| `DB_URL` | all services | JDBC URL of the service database | local MySQL |
| `DB_USERNAME` | all services | Database user | `root` |
| `DB_PASSWORD` | all services | Database password | set in each `application.yml` |
| `EUREKA_URL` | all services | Eureka address | `http://localhost:8761/eureka/` |
| `JWT_SECRET` | Member, Fine, gateway | Base64 HS256 secret for the tokens | development value only |
| `INTERNAL_SERVICE_API_KEY` | Loan, Fine | Key for the internal calls between them | development value only |
| `FINE_DAILY_RATE` | Fine | Starting daily fine rate | `5.00` |

Do not use the development secrets outside your own machine.

## Roles

| Role | Can do |
|---|---|
| Member | Search books, submit and cancel borrow requests, see own loans, request return and renewal, see own fines |
| Librarian | Manage books and copies, approve or reject borrow and renewal requests, confirm returns, record fine payments |
| Admin | Manage Member and Librarian accounts, set the daily fine rate and the maximum loan duration |

## Main business rules

- A borrow request is possible only for an Available copy, and it can be approved, rejected or cancelled only while Pending.
- A Loan is created only after a Librarian approves the request. The copy becomes Borrowed in one atomic step, so two members can never get the same copy.
- A renewal changes the due date only after a Librarian approves it (default: 14 days loan, 7 days renewal).
- A return becomes final only when a Librarian confirms it. Then the copy is Available again.
- A late return creates one fine: overdue days x daily rate (default 5.00 EGP).
- A fine becomes Paid only when a Librarian records the full cash payment. A Paid fine cannot be paid again.

## API documentation

- **Swagger UI:** one page per service (links in the table above).
- **Postman:** import `docs/postman-collection.json`, then set the variables `baseUrl` (`http://localhost:8085`) and `token` (the JWT from the login request). The collection has valid and invalid examples, grouped by service.

## Tests

```sh
cd <service-folder>
./mvnw test
```

## Repository structure

```
.
├── eureka-server/
├── api-gateway/
├── member-service/
├── book-service/
├── loans-service/
├── fines-service/
├── Frontend/
├── docs/                 SRS, diagrams, OCL constraints, Postman collection
├── docker-compose.yml
└── README.md
```

Every service folder has its own `Dockerfile`. The Book, Loan and Fine services also have a short `.md` file that lists their endpoints.
