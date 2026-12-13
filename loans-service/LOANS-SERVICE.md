# Loans Service (port 8083, Eureka name `loan-service`)

## Endpoints (all through the gateway: `/api/loans/**`)
Identity comes from headers `X-User-Id` and `X-User-Role` (MEMBER | LIBRARIAN | ADMIN).

| Method & path | Role | What it does |
|---|---|---|
| POST `/api/loans/borrow-requests` `{"bookCopyId":1}` | MEMBER | Submit borrow request (copy must be AVAILABLE) |
| POST `/api/loans/borrow-requests/{id}/cancel` | MEMBER | Cancel while PENDING |
| GET  `/api/loans/borrow-requests/my` | MEMBER | My requests |
| GET  `/api/loans/borrow-requests/pending` | LIBRARIAN | Pending requests |
| POST `/api/loans/borrow-requests/{id}/approve` | LIBRARIAN | Creates Loan, copy -> BORROWED |
| POST `/api/loans/borrow-requests/{id}/reject` | LIBRARIAN | Reject, no Loan |
| GET  `/api/loans/my?status=` | MEMBER | Current loans + history |
| POST `/api/loans/{loanId}/return-request` | MEMBER | Loan -> RETURN_REQUESTED |
| GET  `/api/loans/return-requests` | LIBRARIAN | Loans waiting for return confirmation |
| POST `/api/loans/{loanId}/confirm-return` | LIBRARIAN | Loan -> RETURNED, copy -> AVAILABLE |
| GET  `/api/loans/active` | LIBRARIAN | Active loans |
| POST `/api/loans/{loanId}/renewal-requests` | MEMBER | Renewal request (loan must be ACTIVE) |
| GET  `/api/loans/renewal-requests/my` | MEMBER | My renewal requests |
| GET  `/api/loans/renewal-requests/pending` | LIBRARIAN | Pending renewals |
| POST `/api/loans/renewal-requests/{id}/approve` | LIBRARIAN | Due date += renewal days |
| POST `/api/loans/renewal-requests/{id}/reject` | LIBRARIAN | Due date unchanged |

Internal (for Fine Service, not routed by the gateway): `GET /internal/loans/overdue`, `GET /internal/loans/{id}`.
`LoanResponse.overdueDays` = calendar days past due (until return date, or today if not returned).

## Contract Book Service must provide
- `GET  /api/books/copies/{id}` -> `{ "id", "bookId", "status": "AVAILABLE|BORROWED" }`, 404 if missing
- `POST /api/books/copies/{id}/borrow` -> atomic AVAILABLE -> BORROWED, **409** if not available
- `POST /api/books/copies/{id}/return` -> BORROWED -> AVAILABLE

## API Gateway changes
```yaml
server:
  port: 8080            # (currently not indented in application.yml)
spring.cloud.gateway.server.webflux.routes:
  - id: loan-service-route
    uri: lb://loan-service
    predicates:
      - Path=/api/loans/**
```
Also: disable `discovery.locator` so `/internal/**` is not reachable from outside, and make the gateway validate the JWT and add `X-User-Id` / `X-User-Role`.

## OCL
```
context BorrowRequest inv PendingOnlyDecision:
  self.decisionBy->notEmpty() implies self.status <> BorrowRequestStatus::PENDING

context BorrowRequestService::approve(r : BorrowRequest)
  pre : r.status = BorrowRequestStatus::PENDING and r.bookCopy.status = CopyStatus::AVAILABLE
  post: Loan.allInstances()->exists(l | l.borrowRequest = r and l.status = LoanStatus::ACTIVE)
        and r.bookCopy.status = CopyStatus::BORROWED

context BorrowRequestService::cancel(r : BorrowRequest)
  pre : r.status = BorrowRequestStatus::PENDING

context RenewalService::submit(l : Loan)
  pre : l.status = LoanStatus::ACTIVE

context RenewalService::approve(rr : RenewalRequest)
  pre : rr.status = RenewalStatus::PENDING and rr.loan.status = LoanStatus::ACTIVE
  post: rr.loan.dueDate = rr.loan.dueDate@pre + renewalDays

context RenewalService::reject(rr : RenewalRequest)
  post: rr.loan.dueDate = rr.loan.dueDate@pre

context Loan inv ReturnedHasDate:
  self.status = LoanStatus::RETURNED implies self.returnDate->notEmpty()

context LoanService::confirmReturn(l : Loan)
  pre : l.status <> LoanStatus::RETURNED
  post: l.status = LoanStatus::RETURNED and l.bookCopy.status = CopyStatus::AVAILABLE
```

## Fines Service integration
- Internal endpoints (`/internal/loans/**`) require header `X-Internal-Service-Key` (value of `security.internal.api-key`, env `INTERNAL_SERVICE_API_KEY`, same in both services). Missing/wrong key -> 401.
- When a librarian confirms a **late** return, Loan Service calls `POST /internal/fines/loans/{id}/calculate` on `fines-service` (Eureka) **after the commit**, via `FineNotifier`. If Fines Service is down the return stays confirmed and an ERROR is logged (call the endpoint again later).
