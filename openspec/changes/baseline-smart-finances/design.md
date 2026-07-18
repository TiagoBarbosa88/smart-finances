## Overview

Baseline documenta decisões já no código. Implementação concluída; esta change serve de referência para `/opsx:apply` futuro e `/opsx:archive`.

## Finance classification

- `isReceitaCategory()` em `src/app/features/dashboard/data/finance.data.ts`
- `RECEITA_EFFECTIVE`: Salário, Décimo Terceiro, Férias, Bônus, Renda Extra
- `Outros` permanece em `CATEGORIAS.RECEITA` para formulário manual, mas **não** entra em `totalReceitas`
- `inferTipo('Outros')` → DESPESA no dialog de lançamento

## Dashboard

- `showReceitasAudit` signal — toggle no card Receitas
- `receitas-chart` — donut + lista auditável (`receitasBreakdown`)
- `transactions-table` — sort em Data, Descrição, Categoria, Status, Quem lançou, Valor

## WhatsApp

- Serverless: `api/whatsapp/webhook.js`, `api/whatsapp/link.js`
- Orquestrador: `api/_lib/whatsapp-orchestrator.js` (sessões, regex → LLM, SIM/NÃO)
- DB: `docs/migrations/004-whatsapp-sessions.sql`
- UI: Settings → WhatsApp (admin)
- Infra: `docker/evolution-api/`, `docs/WHATSAPP-CHECKLIST.md`

## Validation scripts

- `npm run validate:planilha` — dados 2026
- `npm run validate:whatsapp` — env obrigatórias
