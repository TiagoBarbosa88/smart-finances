# Finance Classification

## Requirements

### REQ-FC-001: Receita effective categories

The system SHALL count a transaction as receita in totals (`totalReceitas`, `receitasBreakdown`, saldo) only when `categoria` is one of:

- Salário
- Décimo Terceiro
- Férias
- Bônus
- Renda Extra

Implementation: `isReceitaCategory()` / `RECEITA_EFFECTIVE` in `finance.data.ts`.

#### Scenario: Outros expense not counted as receita

- **GIVEN** a transaction with categoria `Outros` and descricao `Cartão Itaú`
- **WHEN** the dashboard computes `totalReceitas` for the month
- **THEN** that transaction MUST NOT be included in receitas
- **AND** it MUST be included in despesas

#### Scenario: Salário counted as receita

- **GIVEN** a transaction with categoria `Salário` and valor 5115.00
- **WHEN** the dashboard computes `totalReceitas`
- **THEN** the transaction MUST be included

### REQ-FC-002: June 2026 reference total

- **GIVEN** seed/planilha data for June 2026 without extra receitas
- **WHEN** viewing June in the dashboard
- **THEN** total receitas SHOULD approximate R$ 10.097,73 (Tiago + Giselle salários)

### REQ-FC-003: New transaction infer tipo

- **GIVEN** user creates a transaction with categoria `Outros`
- **WHEN** tipo is inferred automatically
- **THEN** tipo MUST default to DESPESA
