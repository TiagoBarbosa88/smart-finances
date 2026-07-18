## 1. SDD e orquestração

- [x] 1.1 Criar change OpenSpec com proposal, design, specs delta e este `tasks.md`
- [x] 1.2 Criar `tasks/orchestrator.md` alinhado aos IDs abaixo
- [x] 1.3 Atualizar `AGENTS.md` com stack Java + MySQL + monorepo

## 2. Monorepo

- [x] 2.1 Mover app Angular para `frontend/` (src, public, angular.json, tsconfigs, package.json Angular)
- [x] 2.2 Ajustar root scripts, `vercel.json`, paths e `scripts/sync-environment.mjs`
- [x] 2.3 Critério: `cd frontend && npm run build` OK

## 3. Backend Java + MySQL

- [x] 3.1 Scaffold Spring Boot (`backend/java-api`) com Security, JPA, Flyway, OpenAPI
- [x] 3.2 Migrations Flyway: users, profiles, transactions, ativos, investimentos, target_metas, convites, whatsapp_*, refresh_tokens
- [x] 3.3 Auth: register/login/refresh + Google OAuth + JWT
- [x] 3.4 CRUD financeiro + autorização workspace/roles
- [x] 3.5 Team/invites endpoints
- [x] 3.6 Endpoints internos WhatsApp (service token)
- [x] 3.7 Seed demo (194 transações) + health `/actuator/health`
- [x] 3.8 Critério: `docker compose up java-api mysql` sobe e `/api/v1/auth/login` responde

## 4. Frontend → REST Java

- [x] 4.1 `ApiClient` + auth interceptor Bearer
- [x] 4.2 Substituir happy path Supabase por `/api/v1` (auth, finance, team)
- [x] 4.3 Env: `API_URL=http://localhost:8080/api/v1`
- [x] 4.4 Critério: login email + listagem de transações contra Java local

## 5. WhatsApp adapter

- [x] 5.1 Mover `api/` → `backend/whatsapp-adapter/`
- [x] 5.2 Trocar Supabase Admin por cliente HTTP Java
- [x] 5.3 Critério: webhook mock cria transação via API

## 6. Docker e deploy

- [x] 6.1 `docker-compose.yml` (mysql, java-api, whatsapp-adapter)
- [x] 6.2 `docs/DEPLOY.md` (Vercel + Render + MySQL externo)
- [x] 6.3 `docs/JAVA-BACKEND.md` (dev local)
- [x] 6.4 Critério: compose healthchecks verdes; docs revisados
