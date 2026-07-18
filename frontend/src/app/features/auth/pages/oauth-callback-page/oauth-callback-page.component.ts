import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { APP_HOME } from '@core/auth/guards/auth.guard';
import { AuthService } from '@core/auth/services/auth.service';
import { FinanceService } from '@core/api/finance.service';
import { JavaApiService } from '@core/api/java-api.service';

/**
 * Callback OAuth2 da API Java — recebe `accessToken` e `refreshToken` na query string.
 */
@Component({
  selector: 'app-oauth-callback-page',
  standalone: true,
  template: `
    <div class="flex min-h-screen flex-col items-center justify-center gap-4 p-6 text-center">
      @if (error()) {
        <p class="text-destructive text-sm">{{ error() }}</p>
        <a href="/" class="text-primary text-sm underline">Voltar ao login</a>
      } @else {
        <svg class="text-primary h-10 w-10 animate-spin" viewBox="0 0 24 24" fill="none"
             stroke="currentColor" stroke-width="2.5" stroke-linecap="round">
          <path d="M21 12a9 9 0 1 1-6.219-8.56"/>
        </svg>
        <p class="text-sm text-muted-foreground">Concluindo login…</p>
      }
    </div>
  `,
})
export class OAuthCallbackPageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly javaApi = inject(JavaApiService);
  private readonly auth = inject(AuthService);
  private readonly finance = inject(FinanceService);

  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    void this.handleCallback();
  }

  private async handleCallback(): Promise<void> {
    const accessToken = this.route.snapshot.queryParamMap.get('accessToken');
    const refreshToken = this.route.snapshot.queryParamMap.get('refreshToken');

    if (!accessToken || !refreshToken) {
      this.error.set('Link de autenticação inválido ou expirado.');
      return;
    }

    try {
      this.javaApi.acceptOAuthTokens(accessToken, refreshToken);
      await this.auth.refreshProfileFromJava();
      this.finance.loadTransactions();
      this.finance.loadCarteiraAtivos();
      this.finance.loadInvestimentos();
      await this.router.navigateByUrl(APP_HOME);
    } catch (err) {
      console.error('[OAuthCallback] handleCallback:', err);
      this.error.set('Não foi possível concluir o login. Tente novamente.');
    }
  }
}
