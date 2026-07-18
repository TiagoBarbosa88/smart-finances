# OpenSpec — fluxo no Smart Finances

OpenSpec alinha humano e IA **antes** de codar. Artefatos ficam no repositório (`openspec/`), não só no chat.

## Setup (já feito neste repo)

```bash
npx @fission-ai/openspec@latest init   # já executado
```

Arquivos gerados:

- `openspec/config.yaml` — contexto do projeto
- `AGENTS.md` — regras persistentes para agentes
- `.cursor/commands/opsx-*.md` — slash commands no Cursor
- `.cursor/skills/openspec-*` — skills do agente

Reinicie o Cursor para carregar `/opsx:*`.

## Comandos no chat

| Comando | Uso |
|---------|-----|
| `/opsx:explore` | Brainstorm, comparar opções, investigar bug |
| `/opsx:propose "texto"` | Cria change + proposal + specs + design + tasks |
| `/opsx:apply` | Implementa tasks da change ativa |
| `/opsx:archive` | Move change para archive e atualiza `openspec/specs/` |
| `/opsx:sync` | Sincroniza specs quando necessário |

## Exemplo de propose bem escrito

```
/opsx:propose "Corrigir import planilha: lançamentos Cartão/Nubank/Meli
permanecem categoria Outros mas sempre DESPESA. Atualizar import-planilha-2026.mjs
e validate:planilha. Fora de escopo: WhatsApp."

Done: npm run validate:planilha OK, junho receitas = 10097.73
```

## Onde ficam os arquivos

```
openspec/
  config.yaml
  specs/                    ← specs vivas (fonte de verdade)
    finance-classification/
    dashboard/
    whatsapp/
  changes/
    baseline-smart-finances/  ← documentação retroativa
    archive/                 ← changes concluídas
```

## Relação com outras docs

| Ferramenta | Papel |
|------------|-------|
| `AGENTS.md` | Stack, testes, regras de negócio |
| `.cursor/rules/*.mdc` | Sempre ativas (design, arquitetura) |
| `docs/ORCHESTRATOR.md` | Legado T0–Tn; preferir OpenSpec para features novas |
| Plan mode Cursor | Similar a propose; OpenSpec persiste no git |

## Baseline documentada

A change `baseline-smart-finances` registra decisões já implementadas:

- Classificação receita (`RECEITA_EFFECTIVE`, Outros = despesa)
- Toggle composição de receitas
- Ordenação da tabela
- WhatsApp + orquestrador

Após revisar, rode `/opsx:archive` nessa change para promover specs ao diretório principal.
