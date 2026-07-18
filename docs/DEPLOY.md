# Deploy — Smart Finances (gratuito / low-cost)

Arquitetura alvo:

| Peça | Onde |
|------|------|
| Frontend Angular (SPA) | **Vercel** |
| Java API (Spring Boot) | **Render** Web Service (Docker) |
| WhatsApp adapter (Node) | **Render** Web Service (Docker) |
| MySQL | **Aiven** free / **Railway** trial / MySQL gerenciado compatível |

Vercel **não** hospeda Java. O frontend só consome `API_URL` apontando para a API no Render.

## 1. Banco MySQL

1. Crie um MySQL 8 (ex.: Aiven free tier)
2. Anote host, porta, database, user, password
3. Libere conexões do Render (IP / SSL conforme provedor)

Flyway aplica `V1`–`V3` no startup da API.

## 2. Java API no Render

1. New → Web Service → conecte o repo
2. Runtime: **Docker**
3. Dockerfile path: `backend/java-api/Dockerfile`
4. Env vars:

```
MYSQL_HOST=...
MYSQL_PORT=3306
MYSQL_DATABASE=smart_finances
MYSQL_USER=...
MYSQL_PASSWORD=...
JWT_SECRET=<32+ chars>
SERVICE_TOKEN=<shared with adapter>
APP_CORS_ORIGINS=https://SEU-APP.vercel.app
OAUTH_SUCCESS_REDIRECT=https://SEU-APP.vercel.app/oauth/callback
GOOGLE_CLIENT_ID=...
GOOGLE_CLIENT_SECRET=...
```

5. Health check path: `/actuator/health`

URL exemplo: `https://smart-finances-api.onrender.com`

## 3. WhatsApp adapter no Render

1. Novo Web Service Docker
2. Dockerfile: `backend/whatsapp-adapter/Dockerfile`
3. Env:

```
JAVA_API_BASE_URL=https://smart-finances-api.onrender.com/api/v1
SERVICE_TOKEN=<mesmo da API>
OPENAI_API_KEY=...
EVOLUTION_API_URL=...
EVOLUTION_API_KEY=...
EVOLUTION_INSTANCE_NAME=smart-finances
WHATSAPP_WEBHOOK_SECRET=...
PORT=3001
```

Configure o webhook Evolution para `https://SEU-ADAPTER.onrender.com/whatsapp/webhook`.

## 4. Frontend na Vercel

1. Root do projeto (monorepo) — `vercel.json` já aponta `frontend/`
2. Env:

```
API_URL=https://smart-finances-api.onrender.com/api/v1
USE_JAVA_API=true
BYPASS_AUTH=false
BRAPI_TOKEN=...
```

3. Google OAuth: adicione redirect prod `https://smart-finances-api.onrender.com/login/oauth2/code/google` e Site URL do frontend.

## 5. Observações free tier

- Render free dorme após inatividade — cold start ~30–60s
- Não use secrets no frontend; `SERVICE_TOKEN` e DB só no Render
- Plano gratuito de MySQL pode expirar — mantenha `docker compose` como fonte de verdade local

## Checklist pós-deploy

- [ ] `GET /actuator/health` 200
- [ ] Login `demo@smartfinances.local` / `Demo@123` (ou usuário real)
- [ ] Listagem de transações no painel
- [ ] OAuth Google (se configurado)
- [ ] Webhook WhatsApp (opcional)
