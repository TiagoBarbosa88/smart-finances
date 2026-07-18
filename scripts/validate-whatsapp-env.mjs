#!/usr/bin/env node
/**
 * Valida variáveis necessárias para WhatsApp (Vercel + Evolution).
 * Uso: npm run validate:whatsapp
 * Lê process.env ou .env na raiz (sem expor valores).
 */

import { readFileSync, existsSync } from 'node:fs';
import { resolve } from 'node:path';

const ROOT = resolve(import.meta.dirname, '..');
const ENV_FILE = resolve(ROOT, '.env');

function loadDotEnv() {
  if (!existsSync(ENV_FILE)) return;
  const text = readFileSync(ENV_FILE, 'utf8');
  for (const line of text.split('\n')) {
    const trimmed = line.trim();
    if (!trimmed || trimmed.startsWith('#')) continue;
    const eq = trimmed.indexOf('=');
    if (eq <= 0) continue;
    const key = trimmed.slice(0, eq).trim();
    const val = trimmed.slice(eq + 1).trim();
    if (!process.env[key]) process.env[key] = val;
  }
}

loadDotEnv();

const REQUIRED = [
  { key: 'SUPABASE_SERVICE_ROLE_KEY', alt: ['SUPABASE_SECRET_KEY'] },
  { key: 'OPENAI_API_KEY' },
  { key: 'EVOLUTION_API_URL' },
  { key: 'EVOLUTION_API_KEY', alt: ['AUTHENTICATION_API_KEY'] },
  { key: 'EVOLUTION_INSTANCE_NAME', default: 'smart-finances' },
  { key: 'WHATSAPP_WEBHOOK_SECRET' },
];

const RECOMMENDED = [
  { key: 'NEXT_PUBLIC_SUPABASE_URL', alt: ['SUPABASE_URL'] },
  { key: 'NEXT_PUBLIC_SUPABASE_ANON_KEY', alt: ['SUPABASE_ANON_KEY'] },
  { key: 'OPENAI_MODEL', default: 'gpt-4o-mini' },
];

function hasKey(spec) {
  if (process.env[spec.key]?.trim()) return true;
  for (const alt of spec.alt ?? []) {
    if (process.env[alt]?.trim()) return true;
  }
  if (spec.default) return true;
  return false;
}

let failed = 0;

console.log('=== WhatsApp — validação de ambiente ===\n');

for (const spec of REQUIRED) {
  if (hasKey(spec)) {
    console.log(`OK  ${spec.key}`);
  } else {
    console.log(`FALTA  ${spec.key}${spec.alt ? ` (ou ${spec.alt.join(', ')})` : ''}`);
    failed += 1;
  }
}

console.log('\n--- Recomendadas (Vercel / Supabase) ---\n');

for (const spec of RECOMMENDED) {
  if (hasKey(spec)) {
    console.log(`OK  ${spec.key}`);
  } else {
    console.log(`AVISO  ${spec.key}${spec.default ? ` (default: ${spec.default})` : ''}`);
  }
}

console.log('\n--- Infra manual ---');
console.log('1. SQL: docs/migrations/004-whatsapp-sessions.sql no Supabase');
console.log('2. Docker: cd docker/evolution-api && docker compose up -d');
console.log('3. Vercel: redeploy após env vars');
console.log('4. App: Configurações → WhatsApp → Gerar código');
console.log('\nGuia: docs/WHATSAPP-SETUP.md | Checklist: docs/WHATSAPP-CHECKLIST.md\n');

if (failed > 0) {
  console.log(`Resultado: ${failed} variável(is) obrigatória(s) ausente(s).`);
  process.exit(1);
}

console.log('Resultado: variáveis obrigatórias presentes (local/.env ou env do shell).');
