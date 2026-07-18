import { Injectable, signal } from '@angular/core';

const ACCESS_KEY = 'sf_access_token';
const REFRESH_KEY = 'sf_refresh_token';

@Injectable({ providedIn: 'root' })
export class AuthTokenStore {
  readonly accessToken = signal<string | null>(this.read(ACCESS_KEY));
  readonly refreshToken = signal<string | null>(this.read(REFRESH_KEY));

  setTokens(access: string | null, refresh: string | null): void {
    this.write(ACCESS_KEY, access);
    this.write(REFRESH_KEY, refresh);
    this.accessToken.set(access);
    this.refreshToken.set(refresh);
  }

  clear(): void {
    this.setTokens(null, null);
  }

  private read(key: string): string | null {
    if (typeof localStorage === 'undefined') return null;
    return localStorage.getItem(key);
  }

  private write(key: string, value: string | null): void {
    if (typeof localStorage === 'undefined') return;
    if (value == null) localStorage.removeItem(key);
    else localStorage.setItem(key, value);
  }
}
