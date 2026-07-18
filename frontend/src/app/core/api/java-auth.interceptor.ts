import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { AuthTokenStore } from './auth-token.store';
import { environment } from '../../../environments/environment';

/** Anexa Bearer JWT nas chamadas para a API Java. */
export const javaAuthInterceptor: HttpInterceptorFn = (req, next) => {
  const tokens = inject(AuthTokenStore);
  const api = environment.apiUrl?.replace(/\/$/, '') ?? '';
  const token = tokens.accessToken();

  if (!token || !api || !req.url.startsWith(api)) {
    return next(req);
  }

  return next(
    req.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    }),
  );
};
