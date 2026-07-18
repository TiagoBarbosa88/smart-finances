const { parseTransactionText } = require('./regex-parser');
const { parseWithOpenAI } = require('./transaction-parser');
const { transcribeAudio } = require('./transcribe-audio');
const { sendTextMessage } = require('./evolution-client');
const javaApi = require('./java-api-client');

const SESSION_TTL_MS = 30 * 60 * 1000;

function normalizePhone(raw) {
  const digits = String(raw || '').replace(/\D/g, '');
  if (!digits) return '';
  if (digits.startsWith('55') && digits.length >= 12) return `+${digits}`;
  if (digits.length >= 10 && digits.length <= 11) return `+55${digits}`;
  return digits.startsWith('+') ? raw : `+${digits}`;
}

function formatCurrency(value) {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value);
}

function isAffirmative(text) {
  return /^(sim|s|confirmo|confirmar|ok|pode|salvar|yes)$/i.test(String(text || '').trim());
}

function isNegative(text) {
  return /^(nao|não|n|cancelar|cancela|stop|pare)$/i.test(String(text || '').trim());
}

function isHelp(text) {
  return /^(ajuda|help|\?)$/i.test(String(text || '').trim());
}

function isBalance(text) {
  return /^(saldo|resumo|extrato)$/i.test(String(text || '').trim());
}

async function logMessage(phone, direction, body) {
  await javaApi.logMessage(phone, direction, String(body).slice(0, 4000));
}

async function reply(phone, text) {
  await logMessage(phone, 'out', text);
  await sendTextMessage(phone, text);
  return text;
}

async function getSession(phone) {
  const data = await javaApi.getSession(phone);
  if (!data) return null;
  const expires = data.expires_at || data.expiresAt;
  if (expires && new Date(expires).getTime() < Date.now()) {
    await javaApi.deleteSession(phone);
    return null;
  }
  return {
    phone_e164: data.phone_e164 || data.phoneE164,
    user_id: data.user_id || data.userId,
    state: data.state,
    draft: typeof data.draft === 'string' && data.draft ? JSON.parse(data.draft) : data.draft,
    expires_at: expires,
  };
}

async function saveSession(phone, patch) {
  const expiresAt = new Date(Date.now() + SESSION_TTL_MS).toISOString();
  await javaApi.upsertSession(phone, {
    user_id: patch.user_id ?? null,
    state: patch.state || 'idle',
    draft: patch.draft != null ? JSON.stringify(patch.draft) : null,
    expires_at: expiresAt,
  });
}

async function clearSession(phone) {
  await javaApi.deleteSession(phone);
}

async function getVerifiedLink(phone) {
  const link = await javaApi.getLinkByPhone(phone);
  if (!link) return null;
  const verifiedAt = link.verified_at || link.verifiedAt;
  if (!verifiedAt) return null;
  const userId = link.user_id || link.userId;
  const profile = await javaApi.getProfile(userId);
  return {
    ...link,
    user_id: userId,
    profiles: profile
      ? { full_name: profile.full_name || profile.fullName, email: profile.email }
      : null,
  };
}

async function getPendingLinkByCode(code) {
  return javaApi.getLinkByCode(code);
}

function draftPreview(draft) {
  const tipoLabel = draft.tipo === 'receita' ? 'Receita' : 'Despesa';
  return (
    `${tipoLabel} ${formatCurrency(draft.valor)}\n` +
    `${draft.descricao} (${draft.categoria})\n` +
    `Data: ${draft.data} · Status: ${draft.status}\n\n` +
    `Salvar? Responda SIM ou NÃO.`
  );
}

async function parseMessage(text) {
  const regexResult = parseTransactionText(text);
  if (regexResult) return regexResult;
  return parseWithOpenAI(text);
}

async function insertTransaction(link, draft) {
  const criadoPor = link.profiles?.full_name || 'WhatsApp';
  const saved = await javaApi.createTransaction({
    user_id: link.user_id,
    transaction: {
      data: draft.data,
      descricao: draft.descricao,
      categoria: draft.categoria,
      valor: draft.valor,
      status: draft.status,
      criado_por: criadoPor,
    },
  });
  return { id: saved.id };
}

async function monthSummary(userId) {
  const now = new Date();
  const start = new Date(now.getFullYear(), now.getMonth(), 1).toISOString().slice(0, 10);
  const end = new Date(now.getFullYear(), now.getMonth() + 1, 0).toISOString().slice(0, 10);
  const data = await javaApi.listTransactions(userId, start, end);

  const receitaCats = ['Salário', 'Décimo Terceiro', 'Férias', 'Bônus', 'Renda Extra'];
  let receitas = 0;
  let despesas = 0;

  for (const row of data || []) {
    if (receitaCats.includes(row.categoria)) receitas += Number(row.valor);
    else despesas += Number(row.valor);
  }

  return { receitas, despesas, saldo: receitas - despesas };
}

/**
 * Orquestrador principal — processa uma mensagem inbound via Java API.
 */
async function handleInboundMessage({ phoneRaw, text, audioUrl }) {
  const phone = normalizePhone(phoneRaw);
  if (!phone) {
    return { ok: false, error: 'Telefone inválido.' };
  }

  let messageText = String(text || '').trim();

  if (!messageText && audioUrl) {
    try {
      messageText = await transcribeAudio(audioUrl);
    } catch (err) {
      console.error('[orchestrator] whisper:', err);
      return reply(phone, 'Não consegui entender o áudio. Tente enviar texto.');
    }
  }

  if (!messageText) {
    return reply(phone, 'Envie um lançamento. Ex.: "gastei 250 no mercado".');
  }

  await logMessage(phone, 'in', messageText);

  const link = await getVerifiedLink(phone);
  const session = await getSession(phone);

  if (isHelp(messageText)) {
    return reply(
      phone,
      'Comandos:\n' +
        '• gastei 250 no mercado\n' +
        '• recebi 5000 salário\n' +
        '• saldo — resumo do mês\n' +
        '• cancelar — descarta rascunho\n' +
        '• ajuda — esta mensagem',
    );
  }

  if (isNegative(messageText) && session?.state === 'awaiting_confirm') {
    await clearSession(phone);
    return reply(phone, 'Lançamento cancelado.');
  }

  if (session?.state === 'awaiting_confirm') {
    if (isAffirmative(messageText)) {
      if (!link) {
        await clearSession(phone);
        return reply(phone, 'Conta não vinculada. Gere um código em Configurações.');
      }

      try {
        const saved = await insertTransaction(link, session.draft);
        await clearSession(phone);
        return reply(
          phone,
          `Salvo (#${saved.id})! ${formatCurrency(session.draft.valor)} — ${session.draft.descricao}`,
        );
      } catch (err) {
        console.error('[orchestrator] insert:', err);
        await clearSession(phone);
        return reply(phone, 'Erro ao salvar. Tente novamente pelo app.');
      }
    }

    return reply(phone, 'Responda SIM para confirmar ou NÃO para cancelar.');
  }

  if (!link) {
    const code = messageText.replace(/\D/g, '').slice(0, 6);
    if (code.length !== 6) {
      await saveSession(phone, {
        user_id: null,
        state: 'awaiting_link_code',
        draft: null,
      });
      return reply(
        phone,
        'Número não vinculado. Abra Configurações no app, gere um código de 6 dígitos e envie aqui.',
      );
    }

    const pending = await getPendingLinkByCode(code);
    if (!pending) {
      return reply(phone, 'Código inválido ou expirado. Gere um novo código no app.');
    }

    const userId = pending.user_id || pending.userId;
    await javaApi.upsertLink({
      user_id: userId,
      workspace_id: pending.workspace_id || pending.workspaceId || userId,
      phone_e164: phone,
      link_code: null,
      link_code_expires_at: null,
      verified_at: new Date().toISOString(),
    });

    await saveSession(phone, {
      user_id: userId,
      state: 'idle',
      draft: null,
    });

    return reply(phone, 'WhatsApp vinculado! Envie lançamentos. Ex.: "gastei 120 na farmácia".');
  }

  if (isBalance(messageText)) {
    const summary = await monthSummary(link.user_id);
    return reply(
      phone,
      `Resumo do mês:\nReceitas: ${formatCurrency(summary.receitas)}\n` +
        `Despesas: ${formatCurrency(summary.despesas)}\n` +
        `Saldo: ${formatCurrency(summary.saldo)}`,
    );
  }

  if (isNegative(messageText)) {
    await clearSession(phone);
    return reply(phone, 'Ok, nada foi salvo.');
  }

  try {
    const draft = await parseMessage(messageText);
    await saveSession(phone, {
      user_id: link.user_id,
      state: 'awaiting_confirm',
      draft,
    });
    return reply(phone, draftPreview(draft));
  } catch (err) {
    console.error('[orchestrator] parse:', err);
    return reply(
      phone,
      'Não entendi. Ex.: "gastei 250 no mercado" ou "recebi 5000 salário".',
    );
  }
}

module.exports = {
  handleInboundMessage,
  normalizePhone,
  SESSION_TTL_MS,
};
