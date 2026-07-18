# Legado — Vercel serverless

Esta pasta (`api/`) era o backend serverless na Vercel (convites + WhatsApp).

**Migração:** o código ativo está em:

- Equipe/convites → `backend/java-api` (`/api/v1/team/**`)
- WhatsApp → `backend/whatsapp-adapter/`

Não adicione novos endpoints aqui. O `vercel.json` do monorepo não roteia mais `/api/*` para esta pasta.
