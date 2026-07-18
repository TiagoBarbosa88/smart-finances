# WhatsApp Integration

## Requirements

### REQ-WA-001: Admin link flow

An admin SHALL generate a 6-digit link code from Settings → WhatsApp.

#### Scenario: Link via code

- **GIVEN** admin generated a valid code
- **WHEN** user sends the code from WhatsApp to the Evolution instance
- **THEN** phone MUST link to admin profile
- **AND** bot MUST confirm linkage

### REQ-WA-002: Transaction parse and confirm

#### Scenario: Text expense with confirmation

- **GIVEN** phone is linked
- **WHEN** user sends `gastei 250 no mercado`
- **THEN** bot MUST reply with preview (valor, categoria, descricao)
- **WHEN** user replies `SIM`
- **THEN** transaction MUST be inserted in Supabase
- **AND** appear in dashboard for linked user workspace

### REQ-WA-003: Commands without LLM

Commands `sim`, `não`, `cancelar`, `saldo`, `ajuda` SHALL NOT invoke OpenAI chat parser.

### REQ-WA-004: Infrastructure

- Migration: `docs/migrations/004-whatsapp-sessions.sql`
- Webhook: `POST /api/whatsapp/webhook` with `WHATSAPP_WEBHOOK_SECRET`
- Validation: `npm run validate:whatsapp`
- Setup guide: `docs/WHATSAPP-SETUP.md`, checklist: `docs/WHATSAPP-CHECKLIST.md`

### REQ-WA-005: Orchestrator states

Session states: `idle`, `awaiting_confirm`, `awaiting_link_code`, `linking`.

Draft JSON stored in `whatsapp_sessions` until confirm or cancel.
