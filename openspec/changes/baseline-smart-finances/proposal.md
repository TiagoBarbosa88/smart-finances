## Why

O Smart Finances acumulou features importantes (WhatsApp, auditoria de receitas, ordenação) sem specs versionadas. Isso gera prompts vagos, regressões (ex.: `Outros` contado como receita) e perda de contexto entre sessões do Cursor.

## What Changes

Documentar retroativamente as capacidades já implementadas como baseline OpenSpec:

- Classificação financeira receita/despesa (`RECEITA_EFFECTIVE`)
- Dashboard: composição de receitas (toggle), ordenação de tabela
- WhatsApp: webhook, orquestrador, UI de vínculo, migration 004
- Tooling: `validate:whatsapp`, checklists de infra

Nenhum código novo obrigatório — foco em specs e processo.

## Capabilities

### New Capabilities

- `finance-classification`: regras receita vs despesa e totais do dashboard
- `dashboard`: composição de receitas, ordenação da tabela de lançamentos
- `whatsapp`: bot via Evolution API, orquestrador, vínculo admin

### Modified Capabilities

- (nenhuma — baseline inicial)

## Impact

- `openspec/specs/` — specs vivas
- `AGENTS.md`, `docs/OPENSPEC-WORKFLOW.md`
- Referências cruzadas com `docs/WHATSAPP-SETUP.md`, `finance.data.ts`

## Non-goals

- Configurar Vercel/Evolution no lugar do usuário
- Substituir `.cursor/rules/` existentes
