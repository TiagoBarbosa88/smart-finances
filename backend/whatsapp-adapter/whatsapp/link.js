/**
 * /whatsapp/link — vínculo admin (JWT usuário → Java /auth/me + service token)
 */
const { readBody } = require('../_lib/body');
const { consumeRateLimit } = require('../_lib/rate-limit');
const { normalizePhone, SESSION_TTL_MS } = require('../_lib/whatsapp-orchestrator');
const javaApi = require('../_lib/java-api-client');

function randomCode() {
  return String(Math.floor(100000 + Math.random() * 900000));
}

module.exports = async (req, res) => {
  if (req.method === 'OPTIONS') {
    res.setHeader('Access-Control-Allow-Methods', 'POST, GET, DELETE, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Authorization, Content-Type');
    return res.status(204).end();
  }

  try {
    const authHeader = req.headers.authorization || '';
    const token = authHeader.replace(/^Bearer\s+/i, '');
    if (!token) {
      return res.status(401).json({ error: 'Não autenticado.' });
    }

    const me = await javaApi.getMe(token);
    if (!me) {
      return res.status(401).json({ error: 'Sessão inválida. Faça login novamente.' });
    }

    if (me.role !== 'admin') {
      return res.status(403).json({ error: 'Apenas administradores podem vincular WhatsApp.' });
    }

    const userId = me.id;
    const profile = await javaApi.getProfile(userId);

    if (req.method === 'GET') {
      const link = await javaApi.getLinkByUser(userId);
      const verifiedAt = link?.verified_at || link?.verifiedAt;
      const phone = link?.phone_e164 || link?.phoneE164 || null;
      const expires = link?.link_code_expires_at || link?.linkCodeExpiresAt;
      return res.status(200).json({
        linked: Boolean(verifiedAt && phone),
        phone,
        pendingCode: expires ? new Date(expires).getTime() > Date.now() : false,
      });
    }

    if (req.method === 'DELETE') {
      await javaApi.deleteLinkByUser(userId);
      return res.status(200).json({ ok: true, message: 'WhatsApp desvinculado.' });
    }

    if (req.method !== 'POST') {
      return res.status(405).json({ error: 'Method not allowed' });
    }

    const rate = consumeRateLimit(`whatsapp-link:${userId}`, { limit: 5, windowMs: 120_000 });
    if (!rate.allowed) {
      return res.status(429).json({
        error: `Aguarde ${rate.retryAfterSec} segundos antes de gerar outro código.`,
      });
    }

    const body = readBody(req);
    const phoneInput = body.phone ? normalizePhone(body.phone) : null;
    const code = randomCode();
    const expiresAt = new Date(Date.now() + SESSION_TTL_MS).toISOString();
    const workspaceId = profile?.workspace_id || userId;
    const existing = await javaApi.getLinkByUser(userId);
    const existingPhone = existing?.phone_e164 || existing?.phoneE164;

    await javaApi.upsertLink({
      user_id: userId,
      workspace_id: workspaceId,
      phone_e164: existingPhone && body.keepPhone ? existingPhone : phoneInput,
      link_code: code,
      link_code_expires_at: expiresAt,
      verified_at: null,
    });

    return res.status(200).json({
      code,
      expiresAt,
      message: 'Envie este código no WhatsApp do bot para vincular.',
    });
  } catch (err) {
    console.error('[whatsapp/link]', err);
    return res.status(500).json({ error: err.message || 'Erro ao gerenciar vínculo WhatsApp.' });
  }
};
