/**
 * Gera Flyway V3 com as 194 transações da planilha 2026 (MySQL).
 *
 * Uso (raiz do monorepo):
 *   node scripts/generate-mysql-seed.mjs
 */
import { writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { DESPESAS, RECEITAS } from './planilha-2026-data.mjs';

const __dirname = dirname(fileURLToPath(import.meta.url));
const root = join(__dirname, '..');
const OWNER = '50b94089-79f2-4a42-893d-be8fe26c26df';
const YEAR = 2026;
const CREATOR = 'Importação Excel';
const outPath = join(
  root,
  'backend/java-api/src/main/resources/db/migration/V3__seed_planilha_2026.sql',
);

function lastDayOfMonth(month) {
  return new Date(YEAR, month, 0).getDate();
}

function dateIso(month, day) {
  const safeDay = Math.min(day, lastDayOfMonth(month));
  return `${YEAR}-${String(month).padStart(2, '0')}-${String(safeDay).padStart(2, '0')}`;
}

function statusFromMark(mark) {
  return mark === 'x' ? 'pendente' : 'pago';
}

function sqlStr(value) {
  return `'${String(value ?? '').replace(/'/g, "''")}'`;
}

const rows = [];

for (const row of DESPESAS) {
  row.values.forEach((value, i) => {
    if (value == null || value <= 0) return;
    const mark = row.marks[i] ?? 'ok';
    rows.push({
      data: dateIso(i + 1, row.day),
      descricao: row.descricao,
      categoria: row.categoria,
      valor: value,
      status: statusFromMark(mark),
    });
  });
}

for (const row of RECEITAS) {
  row.values.forEach((valor, i) => {
    if (!valor || valor <= 0) return;
    const month = i + 1;
    rows.push({
      data: dateIso(month, lastDayOfMonth(month)),
      descricao: row.descricao,
      categoria: row.categoria,
      valor,
      status: 'pago',
    });
  });
}

rows.sort((a, b) => a.data.localeCompare(b.data) || a.descricao.localeCompare(b.descricao));

const lines = [
  '-- Seed planilha 2026 — gerado por scripts/generate-mysql-seed.mjs',
  `-- Total: ${rows.length} transações para user ${OWNER}`,
  '-- Remove samples da V2 e reinsere o dataset completo',
  `DELETE FROM transactions WHERE user_id = '${OWNER}';`,
  '',
  'INSERT INTO transactions (user_id, data, descricao, categoria, valor, status, criado_por) VALUES',
];

const values = rows.map(
  (r, idx) =>
    `('${OWNER}', '${r.data}', ${sqlStr(r.descricao)}, ${sqlStr(r.categoria)}, ${Number(r.valor).toFixed(2)}, '${r.status}', ${sqlStr(CREATOR)})${idx === rows.length - 1 ? ';' : ','}`,
);

writeFileSync(outPath, [...lines, ...values, ''].join('\n'), 'utf8');
console.log(`✓ ${outPath} — ${rows.length} transações`);
