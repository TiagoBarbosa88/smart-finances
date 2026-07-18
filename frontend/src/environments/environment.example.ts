/**
 * Fallback estático — o fluxo recomendado é `.env` → `npm run env:sync`.
 * Veja `.env.example` na raiz do monorepo.
 */
export const environment = {
  production: false,
  bypassAuth: true,
  useJavaApi: true,
  supabase: {
    url:            'https://SEU_PROJECT_ID.supabase.co',
    publishableKey: 'sb_publishable_SUA_CHAVE_AQUI',
    jwksUrl:        'https://SEU_PROJECT_ID.supabase.co/auth/v1/.well-known/jwks.json',
  },
  apiUrl: 'http://localhost:8080/api/v1',
  brapi: {
    apiRoot: 'https://brapi.dev/api',
    baseUrl: 'https://brapi.dev/api/v2/stocks',
    token:   'SUA_CHAVE_BRAPI_AQUI',
  },
};
