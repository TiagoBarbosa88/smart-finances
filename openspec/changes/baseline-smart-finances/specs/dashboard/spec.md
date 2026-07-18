# Dashboard

## Requirements

### REQ-DB-001: Receitas audit panel toggle

The composição de receitas panel SHALL be hidden by default.

#### Scenario: Toggle on Receitas card click

- **GIVEN** the dashboard is loaded
- **WHEN** the user clicks the Receitas summary card once
- **THEN** the receitas audit panel MUST appear
- **WHEN** the user clicks the Receitas card again
- **THEN** the panel MUST hide

### REQ-DB-002: Receitas audit content

When visible, the panel SHALL show:

- Donut chart grouped by receita categoria
- List of each receita transaction (descricao, categoria, valor, data)
- Footer total equal to `totalReceitas()`

### REQ-DB-003: Table column sorting

The transactions table SHALL support sorting on: Data, Descrição, Categoria, Status, Quem lançou, Valor.

#### Scenario: Default sort

- **WHEN** the table loads
- **THEN** default sort MUST be Data descending

#### Scenario: Mobile sort

- **WHEN** on mobile viewport
- **THEN** a sort selector MUST be available with the same sort logic
