# WhatsApp — checklist de ativação

Marque cada passo antes de testar no celular.

## Supabase

- [ ] Migration [`004-whatsapp-sessions.sql`](migrations/004-whatsapp-sessions.sql) executada no SQL Editor
- [ ] Tabelas existem: `whatsapp_links`, `whatsapp_sessions`, `whatsapp_message_log`

```sql
SELECT table_name FROM information_schema.tables
WHERE table_schema = 'public' AND table_name LIKE 'whatsapp%';
```

## Vercel (Production + Preview)

- [ ] `SUPABASE_SERVICE_ROLE_KEY`
- [ ] `OPENAI_API_KEY`
- [ ] `EVOLUTION_API_URL` (URL pública do seu servidor Evolution)
- [ ] `EVOLUTION_API_KEY`
- [ ] `EVOLUTION_INSTANCE_NAME` = `smart-finances`
- [ ] `WHATSAPP_WEBHOOK_SECRET` (string aleatória longa)
- [ ] Redeploy após salvar env vars

Validar localmente (com `.env` preenchido):

```bash
npm run validate:whatsapp
```

## Evolution API (Docker)

- [ ] `cd docker/evolution-api && cp .env.example .env` — editar chaves
- [ ] `docker compose up -d`
- [ ] Instância `smart-finances` criada e QR escaneado (WhatsApp conectado)
- [ ] Webhook aponta para `https://smart-finances-psi.vercel.app/api/whatsapp/webhook?secret=SEU_SECRET`

Detalhes: [`WHATSAPP-SETUP.md`](WHATSAPP-SETUP.md)

## App (admin)

- [ ] Login como admin
- [ ] **Configurações → WhatsApp → Gerar código**
- [ ] Enviar os 6 dígitos no WhatsApp conectado à instância
- [ ] Status mostra **Vinculado**

## Teste end-to-end

1. Envie: `gastei 50 no mercado`
2. Bot responde preview com valor e categoria
3. Envie: `SIM`
4. Bot confirma com `#id`
5. Abra o dashboard no mês atual — lançamento aparece

Comandos úteis: `ajuda`, `saldo`, `cancelar`, `não`.

## Teste do webhook (opcional)

Simula POST local (substitua `SECRET`):

```bash
curl -X POST "http://localhost:3000/api/whatsapp/webhook?secret=SECRET" \
  -H "Content-Type: application/json" \
  -d '{
    "event": "messages.upsert",
    "data": {
      "key": { "remoteJid": "5511999999999@s.whatsapp.net", "fromMe": false },
      "message": { "conversation": "ajuda" }
    }
  }'
```

Em produção use a URL Vercel. Evolution precisa alcançar HTTPS público.

## Troubleshooting rápido

| Sintoma | Ação |
|---------|------|
| Código inválido | Gerar novo código (expira em 30 min) |
| Webhook 401 | Conferir `WHATSAPP_WEBHOOK_SECRET` na URL ou header |
| Sem resposta | Evolution offline ou URL inacessível |
| Lançamento não aparece | Conferir `user_id` do vínculo e mês no dashboard |
