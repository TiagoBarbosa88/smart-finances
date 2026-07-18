## ADDED Requirements

### Requirement: REST API base path and versioning

The system SHALL expose application REST endpoints under `/api/v1` and health under `/actuator/health`.

#### Scenario: Health check

- **WHEN** a client calls `GET /actuator/health`
- **THEN** the response status is 200 and body indicates the application is up when MySQL is reachable

### Requirement: JWT authentication

The system SHALL authenticate users with email/password and Google OAuth, issuing JWT access tokens and refresh tokens.

#### Scenario: Email login

- **WHEN** a client posts valid `{ email, password }` to `POST /api/v1/auth/login`
- **THEN** the response includes `accessToken`, `refreshToken`, and `user` with `{ id, nome, email, role }`

#### Scenario: Protected route without token

- **WHEN** a client calls a protected endpoint without `Authorization: Bearer`
- **THEN** the response status is 401 with a standard error body `{ code, message }`

#### Scenario: Google OAuth

- **WHEN** a user completes Google OAuth via the configured Spring Security endpoints
- **THEN** the system creates or links a user and redirects the frontend with application JWT credentials

### Requirement: Role-based authorization

The system SHALL enforce roles `admin`, `editor`, and `leitor` and workspace isolation equivalent to the previous RLS rules.

#### Scenario: Editor creates own transaction

- **WHEN** an authenticated editor posts a transaction for their own `user_id`
- **THEN** the transaction is created with status 201

#### Scenario: Leitor cannot create transaction

- **WHEN** an authenticated leitor posts a transaction
- **THEN** the response status is 403
