/**
 * Cliente HTTP da API Java (service token) para o adaptador WhatsApp.
 */
const BASE = (process.env.JAVA_API_BASE_URL || 'http://localhost:8080/api/v1').replace(/\/$/, '');
const SERVICE_TOKEN = process.env.SERVICE_TOKEN || '';

async function request(method, path, body) {
  const headers = {
    'Content-Type': 'application/json',
    'X-Service-Token': SERVICE_TOKEN,
  };
  const res = await fetch(`${BASE}${path}`, {
    method,
    headers,
    body: body != null ? JSON.stringify(body) : undefined,
  });
  if (res.status === 204) return null;
  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = text;
  }
  if (!res.ok) {
    const err = new Error(data?.message || data?.error || `Java API ${res.status}`);
    err.status = res.status;
    err.data = data;
    throw err;
  }
  return data;
}

async function getMe(userJwt) {
  const res = await fetch(`${BASE}/auth/me`, {
    headers: { Authorization: `Bearer ${userJwt}` },
  });
  if (!res.ok) return null;
  return res.json();
}

module.exports = {
  BASE,
  getMe,
  logMessage: (phone_e164, direction, body) =>
    request('POST', '/internal/whatsapp/message-log', { phone_e164, direction, body }),

  getSession: (phone) =>
    request('GET', `/internal/whatsapp/sessions/${encodeURIComponent(phone)}`).catch((e) => {
      if (e.status === 404) return null;
      throw e;
    }),

  upsertSession: (phone, payload) =>
    request('PUT', `/internal/whatsapp/sessions/${encodeURIComponent(phone)}`, payload),

  deleteSession: (phone) =>
    request('DELETE', `/internal/whatsapp/sessions/${encodeURIComponent(phone)}`),

  getLinkByPhone: (phone) =>
    request('GET', `/internal/whatsapp/links?phone=${encodeURIComponent(phone)}`).catch((e) => {
      if (e.status === 404) return null;
      throw e;
    }),

  getLinkByUser: (userId) =>
    request('GET', `/internal/whatsapp/links?userId=${encodeURIComponent(userId)}`).catch((e) => {
      if (e.status === 404) return null;
      throw e;
    }),

  getLinkByCode: (code) =>
    request('GET', `/internal/whatsapp/links?code=${encodeURIComponent(code)}`).catch((e) => {
      if (e.status === 404) return null;
      throw e;
    }),

  upsertLink: (payload) => request('PUT', '/internal/whatsapp/links', payload),

  deleteLinkByUser: (userId) =>
    request('DELETE', `/internal/whatsapp/links?userId=${encodeURIComponent(userId)}`),

  getProfile: (userId) =>
    request('GET', `/internal/whatsapp/profiles/${encodeURIComponent(userId)}`).catch((e) => {
      if (e.status === 404) return null;
      throw e;
    }),

  createTransaction: (payload) => request('POST', '/internal/whatsapp/transactions', payload),

  listTransactions: (userId, from, to) =>
    request(
      'GET',
      `/internal/whatsapp/transactions?userId=${encodeURIComponent(userId)}&from=${from}&to=${to}`,
    ),
};
