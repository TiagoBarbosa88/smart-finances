# Java Backend — Smart Finances

## Visão geral

API Spring Boot 3 / Java 21 + MySQL 8 substituindo Supabase Auth/PostgREST.

| Serviço | Pasta | Porta local |
|---------|-------|-------------|
| Java API | `backend/java-api/` | `8080` |
| WhatsApp adapter | `backend/whatsapp-adapter/` | `3001` |
| MySQL | Docker | `3306` |
| Angular | `frontend/` | `4200` |

## Subir com Docker Desktop

Na raiz do monorepo:

```bash
cp .env.example .env
# Ajuste JWT_SECRET e SERVICE_TOKEN
docker compose up -d --build
```

Healthchecks:

- http://localhost:8080/actuator/health
- http://localhost:3001/health
- Swagger: http://localhost:8080/swagger-ui.html

## Frontend

```bash
npm run frontend:install
# .env na raiz:
# API_URL=http://localhost:8080/api/v1
# USE_JAVA_API=true
# BYPASS_AUTH=false
npm run env:sync
npm run dev
```

Login demo (seed Flyway):

- e-mail: `demo@smartfinances.local`
- senha: `Demo@123`
- 194 transações da planilha 2026 (migration `V3__seed_planilha_2026.sql`)

## Google OAuth

1. Crie OAuth Client (Web) no Google Cloud
2. Authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
3. Defina `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET` no `.env` / compose
4. Frontend callback: `http://localhost:4200/oauth/callback`

Sem Client ID, o OAuth fica desabilitado; email/senha continua disponível.

## Seed planilha

```bash
node scripts/generate-mysql-seed.mjs
```

Regenera `backend/java-api/src/main/resources/db/migration/V3__seed_planilha_2026.sql`.

## WhatsApp

O adaptador Node chama a Java API com header `X-Service-Token` (= `SERVICE_TOKEN`).

Webhook Evolution → `http://localhost:3001/whatsapp/webhook`  
Link UI → `http://localhost:3001/whatsapp/link` (Bearer JWT do usuário)

## Build API sem Java local

```bash
docker build -t smart-finances-api ./backend/java-api
```

Ou com Maven Wrapper (se JDK 21 instalado):

```bash
cd backend/java-api
./mvnw -DskipTests package
```
