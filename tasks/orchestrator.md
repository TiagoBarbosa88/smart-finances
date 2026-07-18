# Orquestrador — migrate-supabase-to-java-backend

Ponto único para executar e acompanhar as tasks da change OpenSpec  
[`openspec/changes/migrate-supabase-to-java-backend/tasks.md`](../openspec/changes/migrate-supabase-to-java-backend/tasks.md).

Como usar com o agente: *“Execute a task T-X do orchestrator”* — seguir apenas o bloco da task, marcar status ao concluir.

Legenda de status: `pending` | `in_progress` | `done` | `blocked`

---

## T-1.1 — OpenSpec change

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Criar proposal, design, specs delta e tasks.md |
| **Pré-requisitos** | — |
| **Arquivos permitidos** | `openspec/changes/migrate-supabase-to-java-backend/**` |
| **Comandos** | — |
| **Critério de done** | Arquivos proposal/design/tasks/specs existem |

---

## T-1.2 — Este orquestrador

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Criar `tasks/orchestrator.md` alinhado aos IDs |
| **Pré-requisitos** | T-1.1 |
| **Arquivos permitidos** | `tasks/orchestrator.md` |
| **Critério de done** | Arquivo presente com IDs e critérios |

---

## T-1.3 — AGENTS.md

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Documentar monorepo Java + MySQL |
| **Pré-requisitos** | T-1.1 |
| **Arquivos permitidos** | `AGENTS.md`, `openspec/config.yaml` |
| **Critério de done** | Stack Java/MySQL mencionada |

---

## T-2.1 — Mover Angular para frontend/

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Monorepo `frontend/` com app Angular |
| **Pré-requisitos** | — |
| **Arquivos permitidos** | `frontend/**`, root `package.json`, `vercel.json`, `scripts/sync-environment.mjs` |
| **Comandos** | `cd frontend && npm install && npm run build` |
| **Critério de done** | Build Angular OK |

---

## T-2.2 — Root scripts e Vercel

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Scripts raiz e `vercel.json` apontando para `frontend/` |
| **Pré-requisitos** | T-2.1 |
| **Arquivos permitidos** | `package.json`, `vercel.json`, `scripts/**` |
| **Critério de done** | `npm run build` na raiz delega ao frontend |

---

## T-3.1 — Scaffold Spring Boot

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | API em `backend/java-api` |
| **Pré-requisitos** | — |
| **Arquivos permitidos** | `backend/java-api/**` |
| **Comandos** | `docker build ./backend/java-api` ou `mvnw -DskipTests package` |
| **Critério de done** | Projeto compila |

---

## T-3.2 — Flyway schema

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | `V1__schema.sql` MySQL |
| **Pré-requisitos** | T-3.1 |
| **Arquivos permitidos** | `backend/java-api/src/main/resources/db/migration/**` |
| **Critério de done** | Tabelas users/profiles/transactions/whatsapp_* |

---

## T-3.3 — Auth JWT + Google

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | register/login/refresh + OAuth Google opcional |
| **Pré-requisitos** | T-3.2 |
| **Arquivos permitidos** | `backend/java-api/src/main/java/com/smartfinances/auth/**`, `security/**`, `config/**` |
| **Critério de done** | `POST /api/v1/auth/login` documentado no OpenAPI |

---

## T-3.4 — CRUD financeiro

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | transactions/ativos/investimentos/target-metas |
| **Pré-requisitos** | T-3.3 |
| **Arquivos permitidos** | `backend/java-api/src/main/java/com/smartfinances/finance/**` |
| **Critério de done** | Endpoints `/api/v1/transactions` etc. |

---

## T-3.5 — Team/invites

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | members + convites workspace-scoped |
| **Pré-requisitos** | T-3.3 |
| **Arquivos permitidos** | `backend/java-api/src/main/java/com/smartfinances/team/**` |
| **Critério de done** | `GET /api/v1/team/members` |

---

## T-3.6 — Internal WhatsApp

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Endpoints `/api/v1/internal/whatsapp/**` + service token |
| **Pré-requisitos** | T-3.4 |
| **Arquivos permitidos** | `backend/java-api/src/main/java/com/smartfinances/whatsapp/**` |
| **Critério de done** | Header `X-Service-Token` obrigatório |

---

## T-3.7 — Seed 194 + health

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Demo user + V3 planilha 194 txs + actuator |
| **Pré-requisitos** | T-3.2 |
| **Arquivos permitidos** | `V2__seed_demo.sql`, `V3__seed_planilha_2026.sql`, `scripts/generate-mysql-seed.mjs` |
| **Comandos** | `node scripts/generate-mysql-seed.mjs` |
| **Critério de done** | V3 com 194 linhas; health endpoint |

---

## T-3.8 — Compose sobe API

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | `docker compose up` com mysql + java-api saudáveis |
| **Pré-requisitos** | T-3.1–T-3.7, T-6.1 |
| **Comandos** | `docker compose up -d --build` → login demo |
| **Critério de done** | `POST /api/v1/auth/login` com `demo@smartfinances.local` / `Demo@123` → 200 |

---

## T-4.1 — ApiClient + interceptor

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | `JavaApiService`, `AuthTokenStore`, interceptor Bearer |
| **Pré-requisitos** | T-2.1 |
| **Arquivos permitidos** | `frontend/src/app/core/api/java-*.ts`, `auth-token.store.ts`, `app.config.ts` |
| **Critério de done** | Build frontend OK |

---

## T-4.2 — Happy path REST

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Auth/finance/team usam Java quando `useJavaApi` |
| **Pré-requisitos** | T-4.1, T-3.4 |
| **Arquivos permitidos** | `frontend/src/app/core/**`, `features/auth/**` |
| **Critério de done** | Login + listagem contra API local (com T-3.8) |

---

## T-4.3 — Env API_URL

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | `.env.example` e sync com `API_URL` Java |
| **Pré-requisitos** | T-2.2 |
| **Arquivos permitidos** | `.env.example`, `scripts/sync-environment.mjs`, `environment.example.ts` |
| **Critério de done** | Default `http://localhost:8080/api/v1` |

---

## T-5.1 — Mover api → whatsapp-adapter

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Código em `backend/whatsapp-adapter/` |
| **Pré-requisitos** | — |
| **Arquivos permitidos** | `backend/whatsapp-adapter/**`, `api/README.md` |
| **Critério de done** | Express server + Dockerfile |

---

## T-5.2 — Adapter → Java HTTP

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | Sem Supabase Admin; `java-api-client.js` |
| **Pré-requisitos** | T-3.6, T-5.1 |
| **Arquivos permitidos** | `backend/whatsapp-adapter/_lib/**`, `whatsapp/**` |
| **Critério de done** | Orchestrator chama `/internal/whatsapp/*` |

---

## T-6.1 — docker-compose.yml

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | mysql + java-api + whatsapp-adapter |
| **Pré-requisitos** | T-3.1, T-5.1 |
| **Arquivos permitidos** | `docker-compose.yml` |
| **Critério de done** | Arquivo na raiz com healthchecks |

---

## T-6.2 — Docs deploy

| Campo | Valor |
|-------|--------|
| **Status** | done |
| **Objetivo** | `docs/DEPLOY.md` + `docs/JAVA-BACKEND.md` |
| **Pré-requisitos** | T-6.1 |
| **Arquivos permitidos** | `docs/DEPLOY.md`, `docs/JAVA-BACKEND.md` |
| **Critério de done** | Vercel + Render documentados |

---

## Ordem sugerida para retomar

1. ~~`T-3.8` — validar `docker compose up` e login demo~~ ✅
2. ~~Smoke test API (login + 194 txs) + webhook mock no adapter~~ ✅
3. Opcional: smoke UI Angular (`useJavaApi`) contra `:8080`
4. Limpar resíduos Supabase (frontend dual-path + `convite.js`/`membro.js`/`invite-user.js`)
5. Archive OpenSpec change quando estável
