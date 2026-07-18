## Context

O frontend Angular usa `SupabaseService` (PostgREST + Auth) e, em paralelo, `HttpClient` contra JSON Server quando Supabase não está configurado. Equipe/WhatsApp passam por `api/` na Vercel com service role. A migração deve preservar o comportamento do app e permitir desenvolvimento 100% local via Docker Desktop.

## Goals / Non-Goals

**Goals**

- API Java Spring Boot 3 (Java 21) com MySQL 8
- Auth: email/senha + Google OAuth + JWT access/refresh
- Autorização server-side (workspace + roles)
- Monorepo `frontend/` + `backend/java-api/` + `backend/whatsapp-adapter/`
- Docker Compose: mysql + java-api + whatsapp-adapter
- Deploy: Vercel (SPA) + Render (API Java e adapter)

**Non-Goals**

- Portar WhatsApp NLP para Java
- Migração automática de produção Supabase → MySQL

## Decisions

### 1. Monorepo layout

```
/
  frontend/                 # Angular 19 (move de src/, package.json Angular, etc.)
  backend/
    java-api/               # Spring Boot
    whatsapp-adapter/       # Node (ex-api/)
  docker-compose.yml
  openspec/
  tasks/orchestrator.md
  docs/
```

Root `package.json` orquestra scripts (`frontend:*`, `docker:*`). Vercel `rootDirectory`/`buildCommand` apontam para `frontend/`.

### 2. Stack Java

| Peça | Escolha |
|------|---------|
| Framework | Spring Boot 3.3+ / Java 21 |
| Persistência | Spring Data JPA + Flyway |
| Security | Spring Security + JWT (jjwt) + OAuth2 Client (Google) |
| Docs | springdoc-openapi |
| Build | Maven; imagem Docker multi-stage `maven:3.9-eclipse-temurin-21` |

### 3. Auth

- `users` table (id UUID, email, password_hash nullable for Google-only, google_sub)
- `profiles` 1:1 com `users` (full_name, role, workspace_id)
- Login → JWT access (15–60 min) + refresh (7d, rotativo em `refresh_tokens`)
- Google: Authorization Code via Spring OAuth2; callback emite JWT da aplicação
- Header: `Authorization: Bearer <accessToken>`
- Service token para WhatsApp adapter: header `X-Service-Token` ou JWT de serviço

### 4. Autorização (substitui RLS)

| Recurso | Leitura | Escrita |
|---------|---------|---------|
| Dados financeiros | próprio `user_id` OU admin do mesmo workspace | admin/editor; editor só próprios |
| profiles | mesmo workspace | self ou admin |
| convites | mesmo workspace | admin |
| whatsapp_* | próprio usuário; adapter com service token |

### 5. API surface `/api/v1`

```
POST /auth/register | /auth/login | /auth/refresh | /auth/logout
GET|PUT /auth/me
GET /oauth2/authorization/google  (Spring)
GET /login/oauth2/code/google

GET|POST /transactions
GET|PUT|DELETE /transactions/{id}
GET|POST /ativos | /investimentos | /target-metas
... CRUD equivalente

GET /team/members
PATCH /team/members/{id}/role
DELETE /team/members/{id}
GET|POST /team/invites
PATCH|DELETE /team/invites/{id}
POST /team/invites/{id}/resend

# Internos (service token) — WhatsApp
POST /internal/whatsapp/transactions
GET|PUT /internal/whatsapp/sessions/{phone}
GET|PUT /internal/whatsapp/links/...
POST /internal/whatsapp/message-log
```

Resposta de erro padrão: `{ "code", "message", "details?" }`.

### 6. WhatsApp adapter

- Move `api/` → `backend/whatsapp-adapter/`
- Express (ou keep Vercel-style handlers wrapped) + cliente HTTP para Java
- Mantém Evolution + OpenAI
- Endpoints públicos `/whatsapp/webhook` e `/whatsapp/link` (proxy auth user JWT → Java se necessário)

### 7. Docker & deploy

**Local:** `docker compose up` → MySQL `:3306`, Java `:8080`, Adapter `:3001`, Angular `ng serve` no host `:4200` com `API_URL=http://localhost:8080/api/v1`.

**Prod:**
- Frontend → Vercel
- java-api → Render Web Service (Docker)
- whatsapp-adapter → Render Web Service
- MySQL → Aiven free / Railway / MySQL gerenciado compatível (documentado em `docs/DEPLOY.md`)

### 8. Seed

Flyway `V2__seed_demo.sql` ou comando `DataSeeder` com as 194 transações (owner fixo UUID de demo). `npm run validate:planilha` adaptado para consultar API ou dump SQL.

## Risks / Trade-offs

| Risco | Mitigação |
|-------|-----------|
| Move Angular quebra paths/Vercel | Checklist de build + update vercel.json |
| Paridade OAuth Google | Documentar Client ID redirect `http://localhost:8080/login/oauth2/code/google` |
| Sem Java no host do dev | Build via Docker |
| Free MySQL instável | Compose local é source of truth; env vars portáveis |
| WhatsApp + Java race | Service token + endpoints internal idempotentes |

## Migration Plan

1. OpenSpec artifacts + orchestrator
2. Scaffold backend + Flyway + compose MySQL
3. Move frontend folder
4. Auth + finance + team APIs
5. Point frontend HttpClient to Java (feature flag `USE_JAVA_API`)
6. Port WhatsApp adapter
7. Docs deploy + validate planilha
8. Remover dependência ativa de Supabase do happy path

## Open Questions

Nenhuma bloqueante — decisões 1C (WhatsApp Node) e 2B (Google na v1) já fechadas.
