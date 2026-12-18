# Investment Application Approval Service

A small full-stack application for submitting investment applications and recording approval or rejection decisions.

The implementation focuses on the approval workflow, clear separation of responsibilities, persistence, basic role-based security, and a notification-event mechanism. It is intentionally a take-home demonstration rather than a production-ready investment platform.

## 1. Technology stack

| Area | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Security |
| Persistence | Spring Data JPA, PostgreSQL |
| Schema management | Flyway |
| API documentation | springdoc-openapi / Swagger UI |
| Mapping | MapStruct |
| Authentication | Stateless JWT bearer tokens with mock users |
| Frontend | Angular 22, TypeScript, standalone components |
| Frontend forms and HTTP | Angular Reactive Forms, HttpClient, RxJS |
| Database concurrency | PostgreSQL pessimistic row locking |
| Tests | JUnit, Spring test support, Testcontainers |
| Local infrastructure | Docker Compose for PostgreSQL |

## 2. Features

- Sign in using one of the predefined demonstration users.
- Create an investment application with a title, description, amount, currency and cost center.
- Load categories and their cost centers from the backend.
- Calculate the EUR equivalent and the number of required approvals.
- List applications with status filtering and server-side pagination.
- View application details and decision history.
- Allow approvers to approve or reject pending applications, optionally adding a comment.
- Record a notification event when an application reaches a final status.
- Expose API documentation and health information.

## 3. Architecture

The backend is a modular monolith. Packages are organized by responsibility rather than putting every class into a single technical layer:

- `api` - REST controllers, request/response DTOs, mappers and exception handling.
- `application` - use-case services and application ports.
- `domain` - business entities, enums and approval policy.
- `infrastructure` - persistence, currency conversion, notification implementation and configuration.
- `security` - Spring Security configuration, JWT filter and demonstration authentication.

JPA entities are used as the persisted domain model. API DTOs are kept separate from entities so that the external API contract does not expose persistence objects directly. MapStruct is used for mapping.

The Angular application uses standalone components and a feature-oriented structure. Authentication and shared infrastructure are in `core`; application screens and reference-data access are grouped under `features`; shared API models and utilities are under `shared`.

The frontend consists of:
- Login screen with a selectable demonstration user.
- Application list with status filter and pagination.
- Application creation form.
- Application details, decision history and approval/rejection controls.

The application is intentionally kept as a single deployable backend rather than split into microservices. The notification publisher is behind an interface so that a broker-based implementation can be introduced without changing the approval use case.

## 4. Business rules and assumptions

### Approval threshold

The required number of approvers is calculated from the EUR equivalent of the application amount:

```text
required approvals = ceil(amount in EUR / 1000)
```

Examples:

| EUR amount | Required approvals |
|---:|---:|
| 1,000.00 | 1 |
| 1,000.01 | 2 |
| 2,000.00 | 2 |
| 2,000.01 | 3 |

The calculated number is stored on the application when it is created. This preserves the approval requirement even if the policy is changed in a later version.

### Currency conversion

The product owner clarified that EUR is the reference currency. The original amount and currency are retained, and an EUR equivalent is calculated when the application is created. The approval threshold is applied to that EUR equivalent.

`CurrencyExchangeService` is an application-level port. Its current implementation, `FixedRateCurrencyExchangeService`, uses fixed in-memory demonstration rates for EUR, USD, GBP, SEK and VND. These are not live exchange rates and must not be used for financial calculations in a real system.

The implementation validates the number of fractional digits against the selected currency's standard fraction digits. VND is included deliberately as a zero-decimal currency: it provides a concrete example of currency-specific precision and formatting. The Angular UI uses `CurrencyPipe` to display amounts.

### Categories and cost centers

Categories and cost centers are loaded from the backend. A cost center belongs to one category. The creation request sends the selected `costCenterId`; the category is derived through that cost center rather than being submitted independently.

### Application lifecycle

- A newly created application is `PENDING` when it requires approval.
- An `APPROVE` decision contributes to the required approval count.
- The application becomes `APPROVED` when the required number of approvals is reached.
- A single `REJECT` decision immediately changes the application status to `REJECTED`.
- Decisions can only be submitted while the application is `PENDING`.
- An approver can submit at most one decision for a given application.
- A decision comment is optional.

The database also enforces uniqueness for the combination of application and approver, providing a second line of protection against duplicate decisions.

### Roles and visibility

Two roles are implemented:

- `REQUESTER` - can create applications.
- `APPROVER` - can submit approval or rejection decisions.

Both roles can currently list and view all applications. This is a deliberate simplifying assumption for the exercise, not a confirmed business requirement. The assignment does not define whether requesters should see only their own applications or whether approvers should see all applications.

The demonstration users each have one role. Whether a real user may hold both roles is also left as an open product question.

## 5. Security

The backend uses Spring Security with stateless JWT bearer-token authentication.

The demonstration login flow is intentionally simple:

1. The frontend retrieves the available mock users from `GET /api/auth/users`.
2. The user selects a username.
3. The frontend sends the username to `POST /api/auth/login`.
4. The backend returns a signed JWT containing the username and role.
5. The frontend stores the token in `sessionStorage` and sends it in the `Authorization: Bearer <token>` header for protected API requests.

There are no passwords, password storage, user registration or external identity provider in this exercise. The JWT signing secret is hardcoded for demonstration purposes. The token lifetime is 24 hours. The frontend logout action clears the local session; there is no server-side token revocation endpoint.

Authorization is enforced by Spring Security method-level rules on the API controllers. Frontend route guards and conditional controls improve the user experience but are not a security boundary; the backend remains authoritative.

HTTP is used for local development. This is convenient for a local take-home setup, but production deployment must use HTTPS, normally terminated by a trusted reverse proxy or load balancer. The signing secret must also be supplied through secure configuration, not committed to source control. Real authentication, user lifecycle management, token revocation/rotation and stronger operational security are outside the scope of this demo.

### Current access rules

| Operation | Access |
|---|---|
| List demonstration users / login | Public |
| Read categories and cost centers | Authenticated |
| Create an application | `REQUESTER` |
| List applications | `REQUESTER` or `APPROVER` |
| View application details | `REQUESTER` or `APPROVER` |
| Submit an approval/rejection decision | `APPROVER` |
| OpenAPI / Swagger UI | Public |
| Actuator health and info | Public |

## 6. Persistence and concurrency

PostgreSQL is the relational database. Flyway applies the SQL migrations automatically when the Spring Boot application starts.

The main tables are:

- `category`
- `cost_center`
- `investment_application`
- `approval_decision`
- `outbox_event`

UUID primary keys are generated by the application. Foreign keys maintain the category/cost-center and application/decision relationships. A unique constraint prevents the same approver from recording more than one decision for the same application.

Approval decisions are a concurrent operation. The service loads the application using a pessimistic write lock before checking its status and recording a decision. This serializes concurrent decisions for the same application and protects the approval count and final status transition.

## 7. Notification events

When an application becomes `APPROVED` or `REJECTED`, the approval transaction also inserts an event into `outbox_event`. The event contains a stable UUID, application ID, event type, JSON payload, creation timestamp and optional sent timestamp.

A scheduled poller reads unsent events and delegates publishing through the `NotificationPublisher` interface. The current implementation is `LoggingNotificationPublisher`, which writes the notification to the application log instead of sending it to an external system.

This approach demonstrates the transactional outbox pattern: the status change and creation of the event are persisted in the same database transaction. If the event has not been marked as sent, the poller can retry it. Delivery is therefore treated as at-least-once; a future external consumer should be idempotent, for example by tracking the event UUID.

The current implementation keeps polling and publishing within a database transaction. For a production broker integration, I would consider a claim/lease-based dispatch design that minimizes the time database locks are held while performing network I/O. A real broker, retry/backoff policy, dead-letter handling and operational monitoring are not included.

## 8. REST API

All application endpoints are under `/api`.

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/auth/users` | List demonstration users |
| `POST` | `/api/auth/login` | Issue a JWT for a demonstration user |
| `GET` | `/api/categories` | List categories |
| `GET` | `/api/categories/{id}/cost-centers` | List cost centers for a category |
| `POST` | `/api/applications` | Create an application |
| `GET` | `/api/applications` | List applications; optional `status`, `page` and `size` parameters |
| `GET` | `/api/applications/{id}` | Get application details and decision history |
| `POST` | `/api/applications/{id}/decisions` | Submit an approval or rejection decision |

The application list defaults to page `0` and size `20`; the maximum page size is `100`. Results are ordered by creation time, newest first.

The create request includes `title`, `description`, `amount`, `currency` and `costCenterId`. The category is inferred from the cost center.

The decision request includes `decisionType` (`APPROVE` or `REJECT`) and an optional `comment`.

OpenAPI documentation is available at:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Health information is available at `http://localhost:8080/actuator/health`.

## 9. Build, run and test

### Prerequisites

- JDK 21
- Node.js and npm (use a current version compatible with the Angular CLI; the project package metadata specifies npm 11)
- Docker Desktop / Docker Engine with Docker Compose

### Start PostgreSQL

From the repository root:

```powershell
docker compose up -d
```

The current `compose.yaml` starts PostgreSQL and exposes port `5432`. The backend datasource settings are in `backend/investment/src/main/resources/application.yml` and currently expect:

- Database: `mydatabase`
- Username: `myuser`
- Password: `secret`
- Host/port: `localhost:5432`

Flyway creates and seeds the schema automatically at backend startup.

To stop PostgreSQL:

```powershell
docker compose down
```

### Run the backend locally

In a separate terminal:

```powershell
cd backend/investment
.\gradlew.bat bootRun
```

The backend starts on `http://localhost:8080`.

### Run the frontend locally

In another terminal:

```powershell
cd frontend
npm ci
npm start
```

The Angular development server starts on `http://localhost:4200`. The development proxy in `frontend/proxy.conf.json` forwards `/api` requests to `http://localhost:8080`.

### Run tests

Backend:

```powershell
cd backend/investment
.\gradlew.bat test
```

Frontend:

```powershell
cd frontend
npm test
```

The test results reported for this submission are:

- Backend: `BUILD SUCCESSFUL`; all tests passed.
- Frontend: 1 test file passed; 1 test passed.

The backend test suite includes service-level behaviour tests, controller tests, security tests, repository tests and outbox-poller tests. PostgreSQL Testcontainers dependencies are included for database integration tests.

### Build the backend JAR and Docker image

The backend Dockerfile packages a JAR that has already been built locally; it does not run Gradle inside the Docker build.

```powershell
cd backend/investment
.\gradlew.bat bootJar
docker build -t investment-service .
```

The Dockerfile exposes port `8080`. To run this image while using the PostgreSQL instance started by the root Compose file on Docker Desktop:

```powershell
docker run --rm -p 8080:8080 `
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/mydatabase `
  -e SPRING_DATASOURCE_USERNAME=myuser `
  -e SPRING_DATASOURCE_PASSWORD=secret `
  -e SPRING_DOCKER_COMPOSE_ENABLED=false `
  investment-service
```

The normal development workflow does not require the backend or frontend to run in containers: PostgreSQL runs in Docker, while Spring Boot and Angular run locally for convenient debugging and fast feedback.

## 10. Design decisions and trade-offs

- **Modular monolith instead of microservices:** the problem is small and has one core workflow. A single deployable service is easier to build, test and explain.
- **Feature/responsibility-oriented packages:** API, application, domain, infrastructure and security responsibilities are visible without introducing a large framework or excessive abstraction.
- **Separate API DTOs from JPA entities:** persistence details are not exposed as the REST contract.
- **EUR as the reference currency:** the required approval count is calculated consistently across application currencies. Fixed rates keep the example deterministic and independent of an external exchange-rate provider.
- **Pessimistic locking for decisions:** this directly protects the critical read-check-update operation for one application. It is simple to reason about for this workload.
- **Transactional outbox with a publisher interface:** event creation is atomic with the final status transition, while the publisher can later be replaced with a message-broker adapter.
- **Mock JWT authentication:** it demonstrates stateless authentication and role checks without spending the limited task scope on user management.
- **Local development remains local:** Compose is used for PostgreSQL; backend and frontend can be launched directly with their normal development tools. The Dockerfile provides a backend image for containerized execution.

## 11. Known limitations and open questions

The following are intentionally simplified or left for a production version:

- Mock users have no passwords and are not backed by a user-management or identity provider.
- The JWT secret is hardcoded and must be moved to secure configuration. There is no token revocation or refresh-token flow.
- Local HTTP is used; production must use HTTPS.
- Exchange rates are fixed demonstration values, not live rates, and only the configured currency pairs can be converted.
- The notification publisher logs events; it does not deliver messages to an external broker or notification service.
- Outbox retry/backoff, dead-letter handling and operational monitoring are not implemented. Polling currently publishes while the database transaction is open.
- Requesters and approvers can both view all applications. Whether requesters should only see their own applications and whether approvers should have broader visibility requires a product decision.
- The mock user model assigns one role per user. Whether a user may act as both requester and approver also requires a product decision.
- The reference categories and cost centers are seeded sample data.
- There is no deployment-specific frontend container or production reverse-proxy configuration.

With more time, I would prioritize externalized secrets and real identity management, HTTPS deployment configuration, explicit visibility rules, a broker-backed notification adapter with robust dispatch/retry handling, and additional end-to-end tests.

## 12. AI usage

I used several AI tools during development: ChatGPT, Claude and GitHub Copilot.

Their contributions were different:

ChatGPT — helped discuss the architecture and high-level implementation plan, and generated the Angular frontend, including the initial screen designs and implementation. I manually tested the frontend, identified and fixed a bug, and refined currency handling by implementing currency-specific formatting with Angular's CurrencyPipe.

Claude — contributed to the architecture discussion, suggested the transactional outbox pattern, and helped implement tests for the outbox functionality.

GitHub Copilot — generated most of the backend unit tests. I found its test-generation assistance particularly useful.

I implemented the backend application logic myself, using AI tools primarily for design discussions, suggestions and testing assistance.

I reviewed and adapted the generated code rather than accepting it blindly. I remain responsible for the complete solution and am prepared to explain its implementation, design decisions and trade-offs during the technical session.
