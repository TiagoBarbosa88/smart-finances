## Why

O backend atual depende do Supabase (Auth + Postgres + RLS) e de funções serverless na Vercel. Isso acopla o produto a um provedor BaaS, dificulta rodar tudo localmente e limita o controle sobre autenticação, autorização e deploy. Queremos um backend próprio em Java + MySQL, com Docker Desktop no desenvolvimento e caminho claro para deploy gratuito (Vercel frontend + Render API).

## What Changes

- Reorganizar o repositório em monorepo: `frontend/` (Angular) e `backend/` (Java API + adaptador WhatsApp Node).
- Substituir Supabase Auth/PostgREST por Spring Boot 3 + JWT + Google OAuth + MySQL (Flyway).
- Replicar autorização equivalente ao RLS (workspace, papéis `admin`/`editor`/`leitor`).
- Manter WhatsApp em Node (`backend/whatsapp-adapter/`) chamando a API Java com service token (opção 1C).
- Incluir email/senha + Google OAuth na v1 (opção 2B).
- Adicionar `docker-compose.yml` local e documentação de deploy.
- Criar `tasks/orchestrator.md` para orquestrar a execução das tasks SDD.

## Capabilities

### New Capabilities

- `backend-api`: contratos REST `/api/v1`, auth JWT/OAuth, health, erros padronizados
- `finance-data`: CRUD transações/ativos/investimentos/metas + regra receita/despesa
- `team-workspace`: usuários, perfis, papéis, workspace, convites

### Modified Capabilities

- `whatsapp`: deixa de usar Supabase Admin; passa a persistir via Java API; webhook permanece no adaptador Node

## Impact

- Estrutura do repo (`frontend/`, `backend/`)
- `src/app/core/api/*` e `src/app/core/auth/*` (após move: sob `frontend/`)
- Remoção gradual da dependência `@supabase/supabase-js` no fluxo principal
- `api/` Vercel serverless → `backend/whatsapp-adapter/` (+ endpoints de equipe na Java API)
- `docs/`, `.env.example`, `vercel.json`, scripts de validação
- OpenSpec specs vivas após archive

## Non-goals

- Reescrever o parser WhatsApp/Evolution/OpenAI em Java nesta change
- Migrar dados de produção Supabase automaticamente (seed local + guia manual)
- Trocar Brapi (continua no frontend)
- Commit automático (só quando o usuário pedir)

## Arquivos permitidos (implementação)

- `frontend/**` (após reorganização)
- `backend/java-api/**`
- `backend/whatsapp-adapter/**`
- `docker-compose.yml`, `docker/**`
- `openspec/changes/migrate-supabase-to-java-backend/**`
- `tasks/orchestrator.md`
- `docs/JAVA-BACKEND.md`, `docs/DEPLOY.md`
- `.env.example`, `AGENTS.md`, `README.md`, `vercel.json`, root `package.json`

## Fora de escopo

- Alterar regras de `isReceitaCategory()` / `Outros` = despesa
- Refatorações cosméticas no dashboard não relacionadas à troca de backend
