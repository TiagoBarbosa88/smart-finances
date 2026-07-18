## ADDED Requirements

### Requirement: Transactions CRUD via Java API

The system SHALL persist transactions in MySQL and expose CRUD under `/api/v1/transactions` with fields `data`, `descricao`, `categoria`, `valor`, `status`, `criado_por`, `user_id`.

#### Scenario: List own transactions

- **WHEN** an authenticated user calls `GET /api/v1/transactions`
- **THEN** only transactions belonging to that user (or workspace admin scope as designed) are returned

#### Scenario: Create transaction

- **WHEN** an editor or admin posts a valid transaction body
- **THEN** the API returns 201 with the persisted entity including numeric `id`

### Requirement: Receita vs despesa classification unchanged

The system SHALL preserve the frontend classification rule: receitas are only `Salário`, `Décimo Terceiro`, `Férias`, `Bônus`, `Renda Extra`; category `Outros` remains an expense in totals.

#### Scenario: Outros is expense

- **WHEN** a transaction with categoria `Outros` is stored and displayed in dashboard totals
- **THEN** it is counted as despesa, not receita

### Requirement: Investments and metas

The system SHALL support CRUD for `ativos`, `investimentos`, and `target_metas` scoped by `user_id`.

#### Scenario: Upsert target meta

- **WHEN** a user upserts a target percent for tipo `Ações`
- **THEN** the unique key `(user_id, tipo)` is respected and the value is between 0 and 100

### Requirement: Seed parity with planilha 2026

The local seed SHALL include 194 transactions matching `scripts/planilha-2026-data.mjs` for the demo owner.

#### Scenario: Validate planilha

- **WHEN** `npm run validate:planilha` runs against the seeded dataset
- **THEN** it reports 100% match for the 194 rows
