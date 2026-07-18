# Smart Finances — guia para agentes de IA

Documento de contexto persistente para Cursor, OpenSpec e assistentes. Complementa `.cursor/rules/`.

## Projeto

- **Nome:** Smart Finances (`my-finances-dash-angular`)
- **Stack (alvo):** monorepo `frontend/` (Angular 19 + Tailwind 4) + `backend/java-api/` (Spring Boot 3 / Java 21 / MySQL) + `backend/whatsapp-adapter/` (Node)
- **Local:** Docker Desktop (`docker compose up`) — ver `docs/JAVA-BACKEND.md`
- **Deploy:** frontend Vercel · API/adapter Render · MySQL gerenciado — ver `docs/DEPLOY.md`
- **Idioma UI:** português (BR). Código e pastas: inglês.

## Comandos de validação

```bash
npm run build              # build produção Angular (frontend/)
npm run validate:planilha  # 194 transações vs planilha 2026
npm run docker:up          # MySQL + Java API + WhatsApp adapter
npm test                   # Karma/Jasmine (frontend)
```

## Arquitetura (resumo)

- `frontend/src/app/@features/` — dashboard, investments, settings, auth
- `frontend/src/app/@core/api/` — `java-api.service`, finance, team, whatsapp (+ legado supabase)
- `backend/java-api/` — Auth JWT/OAuth, finance, team, internal WhatsApp
- `backend/whatsapp-adapter/` — Evolution webhook + OpenAI (chama Java com service token)
- `scripts/planilha-2026-data.mjs` — fonte única da planilha
- `tasks/orchestrator.md` — orquestra tasks da migração Java

Ver `.cursor/rules/architecture.mdc` e `.cursor/rules/design-system.mdc`.

## Regras de negócio críticas

### Receita vs despesa

- Função: `isReceitaCategory()` em `frontend/src/app/features/dashboard/data/finance.data.ts`
- **Receita:** Salário, Décimo Terceiro, Férias, Bônus, Renda Extra
- **`Outros` = despesa** nos totais (Cartão Itaú, Nubank, Meli etc. são Outros/despesa)
- Painel "Composição de Receitas": toggle ao clicar no card Receitas (não visível por padrão)

### Dados e isolamento

- Autorização no Java (workspace + papéis), equivalente ao antigo RLS Supabase
- Seed MySQL: Flyway `V3__seed_planilha_2026.sql` (194 transações) + user demo

### WhatsApp

- Adapter Node → Java internal APIs; Evolution + OpenAI no adapter
- Docs: `docs/JAVA-BACKEND.md`, `docs/WHATSAPP-SETUP.md` (legado Supabase ainda útil para Evolution)

## Git e commits

- **Só commitar quando o usuário pedir**
- Commits separados por feature; ver `docs/COMMITS-GUIDE.md`
- Nunca commitar `.env`, JWT secrets, service tokens, passwords

## OpenSpec (fluxo recomendado)

1. `/opsx:explore` — ideia ou bug confuso
2. `/opsx:propose "descrição"` — gera proposal, specs, design, tasks
3. `/opsx:apply` — implementa a partir de `tasks.md` (ou `tasks/orchestrator.md`)
4. `/opsx:archive` — arquiva change e atualiza specs

Change ativa da migração: `openspec/changes/migrate-supabase-to-java-backend/`.

Guia completo: `docs/OPENSPEC-WORKFLOW.md`

## Prompts precisos (template)

Ao pedir implementação, incluir:

- Comportamento (Given / When / Then)
- Arquivos **permitidos** e **fora de escopo**
- Critério de done (`npm run build`, login demo, valor esperado na planilha)
- Referência `@tasks/orchestrator.md` ou `@openspec/changes/<nome>/tasks.md`
