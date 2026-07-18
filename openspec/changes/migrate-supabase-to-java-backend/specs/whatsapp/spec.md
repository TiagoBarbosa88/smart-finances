## MODIFIED Requirements

### Requirement: WhatsApp persistence via Java API

The WhatsApp adapter SHALL persist sessions, links, message logs, and confirmed transactions through the Java API using a service token, instead of Supabase service-role clients.

#### Scenario: Confirmed expense creates transaction

- **WHEN** a linked WhatsApp user confirms a draft expense
- **THEN** the adapter calls `POST /api/v1/internal/whatsapp/transactions` and the Java API inserts a `transactions` row with `status` `pago` and `criado_por` from the profile name (or `WhatsApp`)

#### Scenario: Webhook without service backend

- **WHEN** the Java API is unreachable
- **THEN** the adapter returns an error response and does not claim success for persistence

### Requirement: Link endpoints remain available

Admins SHALL continue to obtain WhatsApp link codes via authenticated endpoints; the adapter may proxy to Java or implement link issuance against Java internal APIs.

#### Scenario: Generate link code

- **WHEN** an admin calls the link endpoint with a valid user JWT
- **THEN** a 6-digit code with expiry is returned and stored via the Java API
