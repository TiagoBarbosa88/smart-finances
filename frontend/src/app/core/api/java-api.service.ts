import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { AuthTokenStore } from './auth-token.store';
import { Transaction, TransactionStatus } from '@shared/models/transaction.model';
import { Ativo, Investimento, TargetMeta } from '@shared/models/investimentos.model';
import { Convite, ConviteDraft, Usuario, UserRole } from '@shared/models/team.model';
import { environment } from '../../../environments/environment';

export interface JavaAuthResponse {
  access_token: string;
  refresh_token: string;
  user: Usuario;
}

/**
 * Cliente HTTP da API Java (`/api/v1`).
 * Substitui o happy path do Supabase quando `environment.useJavaApi` é true.
 */
@Injectable({ providedIn: 'root' })
export class JavaApiService {
  private readonly http = inject(HttpClient);
  private readonly tokens = inject(AuthTokenStore);
  private readonly base = environment.apiUrl.replace(/\/$/, '');

  isEnabled(): boolean {
    return environment.useJavaApi === true && !!this.base;
  }

  private authHeaders(): HttpHeaders {
    const token = this.tokens.accessToken();
    let headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    if (token) headers = headers.set('Authorization', `Bearer ${token}`);
    return headers;
  }

  // ─── Auth ─────────────────────────────────────────────────────────────────

  async login(email: string, password: string): Promise<JavaAuthResponse> {
    const res = await firstValueFrom(
      this.http.post<JavaAuthResponse>(`${this.base}/auth/login`, { email, password }),
    );
    this.tokens.setTokens(res.access_token, res.refresh_token);
    return res;
  }

  async register(nome: string, email: string, password: string): Promise<JavaAuthResponse> {
    const res = await firstValueFrom(
      this.http.post<JavaAuthResponse>(`${this.base}/auth/register`, {
        nome,
        email,
        password,
      }),
    );
    this.tokens.setTokens(res.access_token, res.refresh_token);
    return res;
  }

  async refresh(): Promise<JavaAuthResponse | null> {
    const refresh = this.tokens.refreshToken();
    if (!refresh) return null;
    const res = await firstValueFrom(
      this.http.post<JavaAuthResponse>(`${this.base}/auth/refresh`, {
        refresh_token: refresh,
      }),
    );
    this.tokens.setTokens(res.access_token, res.refresh_token);
    return res;
  }

  async logout(): Promise<void> {
    const refresh = this.tokens.refreshToken();
    try {
      await firstValueFrom(
        this.http.post(`${this.base}/auth/logout`, { refresh_token: refresh }, {
          headers: this.authHeaders(),
        }),
      );
    } finally {
      this.tokens.clear();
    }
  }

  async me(): Promise<Usuario> {
    return firstValueFrom(
      this.http.get<Usuario>(`${this.base}/auth/me`, { headers: this.authHeaders() }),
    );
  }

  async updateMe(nome: string, _email?: string): Promise<Usuario> {
    return firstValueFrom(
      this.http.put<Usuario>(
        `${this.base}/auth/me`,
        { nome },
        { headers: this.authHeaders() },
      ),
    );
  }

  /** Inicia OAuth Google via redirect Spring Security. */
  signInWithGoogle(): void {
    if (typeof window === 'undefined') return;
    window.location.href = `${this.base.replace(/\/api\/v1$/, '')}/oauth2/authorization/google`;
  }

  /** Persiste tokens vindos do redirect OAuth (`?access_token=&refresh_token=`). */
  acceptOAuthTokens(access: string, refresh: string): void {
    this.tokens.setTokens(access, refresh);
  }

  hasSession(): boolean {
    return !!this.tokens.accessToken();
  }

  // ─── Transactions ─────────────────────────────────────────────────────────

  async fetchTransactions(): Promise<Transaction[]> {
    const rows = await firstValueFrom(
      this.http.get<TransactionDto[]>(`${this.base}/transactions`, {
        headers: this.authHeaders(),
      }),
    );
    return rows.map(mapTransaction);
  }

  async insertTransaction(
    entry: Omit<Transaction, 'id'>,
    userId?: string,
  ): Promise<Transaction> {
    const body = {
      data: entry.data,
      descricao: entry.descricao,
      categoria: entry.categoria,
      valor: entry.valor,
      status: entry.status,
      criado_por: entry.criado_por,
      user_id: userId ?? entry.user_id,
    };
    const row = await firstValueFrom(
      this.http.post<TransactionDto>(`${this.base}/transactions`, body, {
        headers: this.authHeaders(),
      }),
    );
    return mapTransaction(row);
  }

  async updateTransaction(id: number, patch: Partial<Transaction>): Promise<Transaction> {
    const row = await firstValueFrom(
      this.http.put<TransactionDto>(`${this.base}/transactions/${id}`, {
        data: patch.data,
        descricao: patch.descricao,
        categoria: patch.categoria,
        valor: patch.valor,
        status: patch.status,
        criado_por: patch.criado_por,
      }, { headers: this.authHeaders() }),
    );
    return mapTransaction(row);
  }

  async deleteTransaction(id: number): Promise<void> {
    await firstValueFrom(
      this.http.delete(`${this.base}/transactions/${id}`, { headers: this.authHeaders() }),
    );
  }

  // ─── Ativos / investimentos / metas ───────────────────────────────────────

  async fetchAtivos(): Promise<Ativo[]> {
    const rows = await firstValueFrom(
      this.http.get<AtivoDto[]>(`${this.base}/ativos`, { headers: this.authHeaders() }),
    );
    return rows.map(mapAtivo);
  }

  async fetchInvestimentos(): Promise<Investimento[]> {
    const rows = await firstValueFrom(
      this.http.get<InvestimentoDto[]>(`${this.base}/investimentos`, {
        headers: this.authHeaders(),
      }),
    );
    return rows.map(mapInvestimento);
  }

  async fetchTargetMetas(): Promise<TargetMeta[]> {
    const rows = await firstValueFrom(
      this.http.get<TargetMetaDto[]>(`${this.base}/target-metas`, {
        headers: this.authHeaders(),
      }),
    );
    return rows.map((r) => ({
      id: r.id,
      tipo: r.tipo as TargetMeta['tipo'],
      targetPercent: Number(r.target_percent),
    }));
  }

  // ─── Team ─────────────────────────────────────────────────────────────────

  async fetchMembers(): Promise<Usuario[]> {
    return firstValueFrom(
      this.http.get<Usuario[]>(`${this.base}/team/members`, { headers: this.authHeaders() }),
    );
  }

  async updateMemberRole(id: string, role: UserRole): Promise<Usuario> {
    return firstValueFrom(
      this.http.patch<Usuario>(
        `${this.base}/team/members/${id}/role`,
        { role },
        { headers: this.authHeaders() },
      ),
    );
  }

  async deleteMember(id: string): Promise<void> {
    await firstValueFrom(
      this.http.delete(`${this.base}/team/members/${id}`, { headers: this.authHeaders() }),
    );
  }

  async fetchInvites(): Promise<Convite[]> {
    const rows = await firstValueFrom(
      this.http.get<ConviteDto[]>(`${this.base}/team/invites`, {
        headers: this.authHeaders(),
      }),
    );
    return rows.map(mapConvite);
  }

  async createInvite(draft: ConviteDraft): Promise<Convite> {
    const row = await firstValueFrom(
      this.http.post<ConviteDto>(
        `${this.base}/team/invites`,
        { nome: draft.nome, email: draft.email, role: draft.role },
        { headers: this.authHeaders() },
      ),
    );
    return mapConvite(row);
  }

  async deleteInvite(id: number): Promise<void> {
    await firstValueFrom(
      this.http.delete(`${this.base}/team/invites/${id}`, { headers: this.authHeaders() }),
    );
  }
}

interface TransactionDto {
  id: number;
  user_id: string;
  data: string;
  descricao: string;
  categoria: string;
  valor: number;
  status: TransactionStatus;
  criado_por: string;
}

interface AtivoDto {
  id: number;
  ticker: string;
  tipo: string;
  setor: string;
  qtd: number;
  preco_medio: number;
  preco_atual: number;
  rentabilidade_pct?: number;
  score?: number;
}

interface InvestimentoDto {
  id: number;
  operacao: string;
  tipo: string;
  ticker: string;
  setor: string;
  data: string;
  quantidade: number;
  preco: number;
  outros_custos: number;
  valor_total: number;
  criado_por: string;
  score?: number;
}

interface TargetMetaDto {
  id: number;
  tipo: string;
  target_percent: number;
}

interface ConviteDto {
  id: number;
  nome: string;
  email: string;
  role: UserRole;
  status: Convite['status'];
  criado_em: string;
  convidado_por: string;
}

function mapTransaction(r: TransactionDto): Transaction {
  return {
    id: r.id,
    data: r.data,
    descricao: r.descricao,
    categoria: r.categoria,
    valor: Number(r.valor),
    status: r.status,
    criado_por: r.criado_por,
    user_id: r.user_id,
  };
}

function mapAtivo(r: AtivoDto): Ativo {
  return {
    id: r.id,
    ticker: r.ticker,
    tipo: r.tipo as Ativo['tipo'],
    setor: r.setor,
    qtd: Number(r.qtd),
    precoMedio: Number(r.preco_medio),
    precoAtual: Number(r.preco_atual),
    rentabilidadePct: r.rentabilidade_pct != null ? Number(r.rentabilidade_pct) : undefined,
    score: r.score,
  };
}

function mapInvestimento(r: InvestimentoDto): Investimento {
  return {
    id: r.id,
    operacao: r.operacao as Investimento['operacao'],
    tipo: r.tipo as Investimento['tipo'],
    ticker: r.ticker,
    setor: r.setor,
    data: r.data,
    quantidade: Number(r.quantidade),
    preco: Number(r.preco),
    outrosCustos: Number(r.outros_custos),
    valorTotal: Number(r.valor_total),
    criado_por: r.criado_por,
    score: r.score,
  };
}

function mapConvite(r: ConviteDto): Convite {
  return {
    id: r.id,
    nome: r.nome,
    email: r.email,
    role: r.role,
    status: r.status,
    criado_em: r.criado_em,
    convidado_por: r.convidado_por,
  };
}
