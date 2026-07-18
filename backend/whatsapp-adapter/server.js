const express = require('express');
const cors = require('cors');

const webhook = require('./whatsapp/webhook');
const link = require('./whatsapp/link');

const app = express();
const port = Number(process.env.PORT || 3001);

app.use(cors({ origin: true, credentials: true }));
app.use(express.json({ limit: '5mb' }));

app.get('/health', (_req, res) => {
  res.json({ ok: true, service: 'whatsapp-adapter' });
});

app.all('/whatsapp/webhook', (req, res) => webhook(req, res));
app.all('/whatsapp/link', (req, res) => link(req, res));
// Compatibilidade com paths antigos /api/whatsapp/*
app.all('/api/whatsapp/webhook', (req, res) => webhook(req, res));
app.all('/api/whatsapp/link', (req, res) => link(req, res));

app.listen(port, () => {
  console.log(`[whatsapp-adapter] listening on :${port}`);
});
