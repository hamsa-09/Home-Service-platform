HuSpark — HomeSolutions (Quick-Service Home Services Platform)

Overview
--------
HuSpark is a Spring Boot (Java 17) REST API that models an on-demand home services platform inspired by HomeSolutions. The project implements multilayered architecture (controller → service → repository), JWT-based authentication, role-based access (CUSTOMER, EXPERT, ADMIN), a minimal catalog, booking and simulated payments with receipts, ratings and support tickets.

This repository includes work up through Milestone 4 (Payments, Receipts, Feedback) and scaffolding for Milestone 5 (Expert onboarding, admin catalog and expert job actions).

Tech stack
----------
- Java 17
- Spring Boot 3.x
- Spring Security (JWT)
- Spring Data JPA (Hibernate)
- PostgreSQL (runtime)
- springdoc-openapi (Swagger UI)
- JUnit 5 + Mockito for tests

Repository structure (high level)
--------------------------------
- src/main/java/com/hashedin/huSpark
  - controller/  — REST controllers (customer, auth, catalog, admin, expert, payments, etc.)
  - service/     — service interfaces
  - service/impl — service implementations
  - repository/  — Spring Data JPA repositories
  - model/       — JPA entities
  - dto/         — request/response DTOs
  - security/    — JWT utils & filter
  - utils/       — helper classes (e.g., MaskSerializer)
- src/main/resources
  - application.properties
  - data.sql (seed data)
- src/test/java — unit and controller tests

Quick start (development)
-------------------------
Prerequisites
- Java 17 JDK
- Maven (the repo includes the Maven wrapper: use ./mvnw on Windows: .\mvnw)
- PostgreSQL (or configure an H2 profile for tests)

Recommended environment variables (or edit src/main/resources/application.properties)
- spring.datasource.url=jdbc:postgresql://localhost:5432/huspark
- spring.datasource.username=postgres
- spring.datasource.password=postgres
- jwt.secret=change-this-to-a-32-byte-secret
- jwt.expiration-ms=3600000

Run the application (development)
- From repo root (PowerShell):
  cd C:\Users\Hp\Downloads\huSpark
  .\mvnw spring-boot:run

Or build and run JAR
  .\mvnw package -DskipTests=true
  java -jar target/huSpark-0.0.1-SNAPSHOT.jar

Open API docs (Swagger)
- After the app starts, open: http://localhost:8080/swagger-ui.html or http://localhost:8080/swagger-ui/index.html

Important endpoints (Milestone overview)
---------------------------------------
Public / auth
- POST /api/auth/register — register (ROLE_CUSTOMER or ROLE_EXPERT)
- POST /api/auth/login — returns { token, tokenType, expiresIn }
- GET  /health — public health check

Catalog & pricing
- GET /services — list services (paging, q search, sort=priceAsc|priceDesc)
- GET /services/{id} — service detail with addons
- GET /pricing/quote?serviceId={id}&durationMinutes={mins}[&coupon=NEW50]
  - coupon NEW50 applies flat 50 discount on base price

Customer (ROLE_CUSTOMER)
- GET /customer/profile
- PATCH /customer/profile
- GET /customer/addresses
- POST /customer/addresses
- POST /customer/bookings — create booking (initial status PENDING_PAYMENT)
- POST /customer/payments — create Payment (PENDING)
- POST /customer/payments/{paymentId}/confirm — confirm outcome: SUCCEEDED|FAILED
- GET  /customer/payments/{paymentId}
- GET  /customer/bookings/{bookingId}/receipt
- POST /customer/bookings/{bookingId}/rating
- POST /customer/tickets

Expert / Admin (Milestone 5)
- POST /expert/onboarding — expert submits profile
- POST /admin/experts/{expertId}/approve — admin approves expert
- POST /admin/experts/{expertId}/reject — admin rejects expert
- GET /admin/users — list users (ROLE_ADMIN)
- PATCH /admin/users/{userId}/roles — assign roles (ROLE_ADMIN)
- POST /admin/categories — create category (ROLE_ADMIN)
- POST /admin/services — create service (ROLE_ADMIN)
- Expert job actions (ROLE_EXPERT):
  - POST /expert/jobs/{bookingId}/accept
  - POST /expert/jobs/{bookingId}/decline
  - POST /expert/jobs/{bookingId}/arrived
  - POST /expert/jobs/{bookingId}/start  { "otp": "..." }
  - POST /expert/jobs/{bookingId}/complete { "actualDurationMinutes": n, "notes": "..." }
  - POST /expert/jobs/{bookingId}/issue  (create ticket)

Milestone 4: Payments & receipts — example JSON and curl
-------------------------------------------------------
Headers
- Authorization: Bearer <JWT_TOKEN>
- Content-Type: application/json

1) Create Payment
- POST /customer/payments
Request body:
{ "bookingId": 123, "amount": 250.00, "currency": "INR", "method": "CARD" }
Response: 201 Created with PaymentDto:
{ "id": 1, "bookingId": 123, "amount": 250.00, "currency": "INR", "status": "PENDING", "createdAt": "..." }

2) Confirm Payment
- POST /customer/payments/{paymentId}/confirm
Request body (SUCCEEDED):
{ "outcome": "SUCCEEDED", "providerReference": "PAY-REF-abc123" }
Effect: Payment.status -> SUCCEEDED, Booking.status -> CONFIRMED, Receipt created

Example curl (PowerShell):
  curl -X POST "http://localhost:8080/customer/payments/1/confirm" -H "Authorization: Bearer <JWT>" -H "Content-Type: application/json" -d '{"outcome":"SUCCEEDED","providerReference":"PAY-REF-abc123"}'

3) Get Receipt
- GET /customer/bookings/{bookingId}/receipt
Response ReceiptDto:
{ "id": 10, "paymentId": 1, "bookingId": 123, "receiptNumber": "RCPT-1", "total": 250.00, "issuedAt": "..." }

Error Response shape (unified)
{
  "code": "UNAUTHORIZED|FORBIDDEN|VALIDATION_ERROR|INTERNAL_ERROR|NOT_FOUND|CONFLICT",
  "message": "Human-friendly message",
  "timestamp": "2026-02-05T..."
}

Testing
-------
Run unit tests (fast):
  .\mvnw test

Run a single test class:
  .\mvnw -Dtest=PaymentServiceImplTest test

What tests cover (selected)
- Service layer unit tests for catalog, customer (addresses), payments/receipts (Milestone 4) — mocked repositories.
- Controller unit tests (Mockito) for Auth, Admin, Catalog, Customer, Expert jobs.
- JwtAuthenticationFilter unit test to validate token -> SecurityContext wiring.

Troubleshooting
---------------
- Common test issues: missing mock beans for WebMvcTest slices (mock JwtUtil or disable filters with @AutoConfigureMockMvc(addFilters = false)).
- If beans fail to load due to duplicate component names after refactors, ensure only one implementation of a class is annotated @Service.
- Build error complaining about annotationProcessorPath in pom.xml: open the pom and ensure the lombok processor path has version or remove custom annotationProcessorPaths if not needed.

Next steps & improvements
-------------------------
- Add integration tests (SpringBootTest with H2) to validate end-to-end flows (booking -> payment -> receipt).
- Add JaCoCo reporting to the Maven build to measure coverage and reach target >= 70% (or >80% as desired).
- Harden security tests: test 401/403 responses and error JSON payloads.
- Implement more admin/expert acceptance tests for Milestone 5.

Contact / Notes
---------------
- This README outlines how to run, test, and exercise Milestone 4 flows (payments/receipts). If you want, I can:
  - run the full test suite here and fix failing tests, or
  - add a Postman collection for the happy path (register -> create service -> booking -> payment -> confirm -> expert flow).

Thank you — tell me if you want the README adjusted (more examples, Postman collection, or CI instructions).

## Database schema & flow (overview)

This section summarizes the database tables used by HuSpark, the important columns for each table, how they relate to each other, and the typical runtime flow for a booking → payment → receipt lifecycle (Milestone 4).

Where to find the entity classes
- Entity classes live in `src/main/java/com/hashedin/huSpark/model`
- Repositories are in `src/main/java/com/hashedin/huSpark/repository`

High-level ER relationships (short)
- `User` (customers, experts, admin) —< has many >— `Address`
- `User` (expert) —1:1— `ExpertProfile`
- `Category` —1:many— `ServiceEntity`
- `ServiceEntity` —1:many— `Addon`
- `Booking` references `User` (customer), `ServiceEntity`, and `Address`
- `Payment` references `Booking` (many payments can be associated with a booking)
- `Receipt` references `Booking` and `Payment`
- `Rating` references `Booking` and `User` (customer)
- `Ticket` references `Booking` and `User` (customer or expert)

Tables & important columns (summary)
- users
  - id (PK), phone (unique), email, full_name, password, role (ROLE_CUSTOMER|ROLE_EXPERT|ROLE_ADMIN), enabled, created_at
  - Notes: phone/email are masked in API responses using `MaskSerializer`.

- categories
  - id (PK), name (unique), description

- services (backed by `ServiceEntity`)
  - id (PK), title, description, base_price (decimal), category_id (FK -> categories.id)

- addons
  - id (PK), service_id (FK -> services.id), title, price (decimal)

- addresses
  - id (PK), user_id (FK -> users.id), line1, line2, city, state, postal_code

- bookings
  - id (PK), customer_id (FK -> users.id), service_id (FK -> services.id), address_id (FK -> addresses.id),
    status (PENDING_PAYMENT|CONFIRMED|ASSIGNED|IN_PROGRESS|COMPLETED|CANCELLED), duration_minutes, scheduled_start_time, eta, created_at

- payments
  - id (PK), booking_id (FK -> bookings.id), amount (decimal), currency (default INR), method (CARD|UPI|CASH),
    status (PENDING|SUCCEEDED|FAILED), provider_reference, created_at, updated_at

- receipts
  - id (PK), payment_id (FK -> payments.id), booking_id (FK -> bookings.id), receipt_number, total (decimal), issued_at

- ratings
  - id (PK), booking_id (FK -> bookings.id), customer_id (FK -> users.id), stars (1-5), comment, created_at

- tickets
  - id (PK), booking_id (FK -> bookings.id, nullable), customer_id (FK -> users.id), subject, description, status, created_at

- expert_profiles
  - id (PK), user_id (FK -> users.id), bio, skills (comma-separated or JSON), status (PENDING|APPROVED|REJECTED), created_at

Notes about foreign keys and cascade behavior
- Most FK relationships are simple references; cascade rules are intentionally conservative to avoid accidental deletes (prefer logically deleting users or disabling instead of removing rows).
- Use `booking_id` in `payments` and `receipts` to trace financial flows for auditability.

Runtime flow: Booking → Payment → Receipt (Milestone 4)
1. Customer creates a booking (POST `/customer/bookings`) — the booking record is created with `status = PENDING_PAYMENT` and `created_at` timestamp.
2. Customer initiates a payment (POST `/customer/payments`) — a `payments` row is created with `status = PENDING` and linked to the booking via `booking_id`.
3. Customer confirms the payment outcome (POST `/customer/payments/{paymentId}/confirm`) with `{ outcome: "SUCCEEDED" | "FAILED" }`:
   - If `SUCCEEDED`:
     - Payment.status = `SUCCEEDED` and `provider_reference` is recorded.
     - Booking.status is updated to `CONFIRMED`.
     - A `receipts` row is created (receipt_number = `RCPT-<paymentId>`) containing the total amount and issued_at timestamp.
   - If `FAILED`:
     - Payment.status = `FAILED` (booking remains PENDING_PAYMENT so customer can retry).
4. Receipt lookup (GET `/customer/bookings/{bookingId}/receipt`) fetches the `receipts` record by `booking_id` and returns `ReceiptDto` with receipt details.

Example SQL queries (read-only examples)
- Find bookings waiting for payment older than 24 hours (cleanup/monitoring):

  SELECT id FROM bookings WHERE status = 'PENDING_PAYMENT' AND created_at < now() - interval '24 hours';

- Total receipts for a booking:

  SELECT r.id, r.receipt_number, r.total, r.issued_at FROM receipts r WHERE r.booking_id = :bookingId;

- Payments for a user (recent):

  SELECT p.id, p.booking_id, p.amount, p.status, p.created_at FROM payments p
  JOIN bookings b ON p.booking_id = b.id
  WHERE b.customer_id = :userId ORDER BY p.created_at DESC LIMIT 20;

Where to change schema if you need to evolve
- Entity classes: `src/main/java/com/hashedin/huSpark/model` — add fields/relations, run migration manually or use a migration tool.
- Repositories: `src/main/java/com/hashedin/huSpark/repository` — add query methods like `findByStatus(...)` or `findByBookingId(...)` as needed.

Tips for local development & debugging
- Use `data.sql` (in `src/main/resources`) to seed minimal catalog data (categories/services) for local manual testing.
- Enable SQL logs in `application.properties` to see executed SQL (helpful when debugging mappings):
  spring.jpa.show-sql=true
  spring.jpa.properties.hibernate.format_sql=true

If you'd like I can also:
- Produce a simple ER diagram image or Mermaid diagram and add it to the README.
- Provide example `CREATE TABLE` DDL for each table (useful if you want to initialize DB manually).
