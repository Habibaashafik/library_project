# Fines Service

Port: `8084`  
Eureka service ID: `fines-service`  
Database: `fines_db`  
Daily rate: `5.00` EGP per overdue calendar day (configurable with `FINE_DAILY_RATE`).

## Business behavior

A fine is generated only after Loan Service confirms the physical return. The service retrieves the returned loan from `loan-service`, uses its `overdueDays`, and stores one fine per loan. On-time returns do not produce a fine. Generation is idempotent: a second trigger returns the existing fine.

Payment is deliberately not implemented because the team has not selected a payment process. New fines have status `UNPAID`; `PAID` is reserved for a later payment feature.

## Run locally

1. Start MySQL and create/use database `fines_db` (or allow the configured URL to create it).
2. Start Eureka on port `8761`.
3. Set `JWT_SECRET` to the same Base64-encoded HS256 secret used by Members Service; it must decode to at least 32 bytes.
4. Set `INTERNAL_SERVICE_API_KEY` to a private shared value and configure the same value in Loan Service.
5. Run `mvn spring-boot:run`.

Swagger: `http://localhost:8084/swagger-ui.html`

## Public endpoints

- `GET /api/fines` — ADMIN, LIBRARIAN
- `GET /api/fines/{id}` — ADMIN, LIBRARIAN
- `GET /api/fines/member/{memberId}` — ADMIN, LIBRARIAN, or that MEMBER (JWT must contain numeric `memberId`)
- `GET /api/fines/unpaid` — ADMIN, LIBRARIAN

## Internal endpoint

- `POST /internal/fines/loans/{loanId}/calculate`
- Required header: `X-Internal-Service-Key`
- Must be called by Loan Service after `confirmReturn` succeeds.

## Required Loan Service integration

Loan Service currently saves a returned loan but does not notify Fines Service. Follow `LOAN-SERVICE-INTEGRATION.md`: protect its internal loan endpoints with the shared `X-Internal-Service-Key`, add an OpenFeign client for `fines-service`, and call `POST /internal/fines/loans/{loanId}/calculate` only after a returned loan has been saved and only when `overdueDays > 0`.

## JWT contract assumption

This service validates HS256 JWTs locally. The token must be signed with the shared `JWT_SECRET` and contain a `roles` array such as `["ADMIN"]`, `["LIBRARIAN"]`, or `["MEMBER"]`. Member tokens must also contain a numeric `memberId` claim. Align this with Members Service before integration; do not deploy with the development fallback secrets.


## Integration details

Fines Service calls Loan Service through Eureka (`@FeignClient(name = "loan-service")`) and sends the shared internal API key on its internal GET request. Loan Service must implement the reciprocal Feign call and protect its internal endpoints as described in `LOAN-SERVICE-INTEGRATION.md`. JWT claim names/role values must be checked against Members Service before production integration; the current security configuration expects a Base64 HS256 secret, a `roles` claim with values such as `ADMIN`, `LIBRARIAN`, `MEMBER`, and a numeric `memberId` claim for members.
