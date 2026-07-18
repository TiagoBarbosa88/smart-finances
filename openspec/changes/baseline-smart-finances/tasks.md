## 1. Setup OpenSpec

- [x] `openspec init` executado
- [x] `AGENTS.md` com stack e regras
- [x] `docs/OPENSPEC-WORKFLOW.md` criado
- [x] `openspec/config.yaml` com contexto Smart Finances

## 2. Baseline specs

- [x] `openspec/specs/finance-classification/spec.md`
- [x] `openspec/specs/dashboard/spec.md`
- [x] `openspec/specs/whatsapp/spec.md`

## 3. WhatsApp infra (manual — usuário)

- [ ] Migration 004 no Supabase
- [ ] Env vars no Vercel (`npm run validate:whatsapp` OK)
- [ ] Docker Evolution + QR
- [ ] Teste: `gastei 50 no mercado` → SIM → lançamento no dashboard

Ver `docs/WHATSAPP-CHECKLIST.md`.

## 4. Archive

- [ ] Revisar specs
- [ ] Rodar `/opsx:archive` na change `baseline-smart-finances`
