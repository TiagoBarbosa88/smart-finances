-- Smart Finances — MySQL 8 schema (replaces Supabase)

CREATE TABLE users (
    id            CHAR(36)     NOT NULL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NULL,
    google_sub    VARCHAR(255) NULL,
    created_at    TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at    TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    UNIQUE KEY uk_users_email (email),
    UNIQUE KEY uk_users_google_sub (google_sub)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE profiles (
    id           CHAR(36)     NOT NULL PRIMARY KEY,
    full_name    VARCHAR(255) NOT NULL,
    email        VARCHAR(255) NOT NULL,
    role         ENUM('admin', 'editor', 'leitor') NOT NULL DEFAULT 'leitor',
    workspace_id CHAR(36)     NOT NULL,
    created_at   TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at   TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    UNIQUE KEY uk_profiles_email (email),
    KEY idx_profiles_workspace (workspace_id),
    CONSTRAINT fk_profiles_user FOREIGN KEY (id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_profiles_workspace FOREIGN KEY (workspace_id) REFERENCES profiles (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE refresh_tokens (
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id    CHAR(36)     NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP(3) NOT NULL,
    revoked_at TIMESTAMP(3) NULL,
    UNIQUE KEY uk_refresh_tokens_hash (token_hash),
    KEY idx_refresh_tokens_user (user_id),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE transactions (
    id          BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id     CHAR(36)       NOT NULL,
    data        DATE           NOT NULL,
    descricao   VARCHAR(500)   NOT NULL,
    categoria   VARCHAR(100)   NOT NULL,
    valor       DECIMAL(14, 2) NOT NULL,
    status      ENUM('pago', 'pendente') NOT NULL,
    criado_por  VARCHAR(255)   NOT NULL,
    created_at  TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at  TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    KEY idx_transactions_user_data (user_id, data),
    CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_transactions_valor CHECK (valor >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ativos (
    id                BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id           CHAR(36)       NOT NULL,
    ticker            VARCHAR(32)    NOT NULL,
    tipo              ENUM('Ações', 'FIIs', 'ETFs', 'Tesouro Direto') NOT NULL,
    setor             VARCHAR(255)   NOT NULL DEFAULT '',
    qtd               DECIMAL(18, 6) NOT NULL DEFAULT 0,
    preco_medio       DECIMAL(14, 4) NOT NULL DEFAULT 0,
    preco_atual       DECIMAL(14, 4) NOT NULL DEFAULT 0,
    rentabilidade_pct DECIMAL(8, 2)  NULL,
    score             SMALLINT       NULL,
    created_at        TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at        TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    UNIQUE KEY uk_ativos_user_ticker (user_id, ticker),
    CONSTRAINT fk_ativos_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_ativos_score CHECK (score IS NULL OR (score >= 0 AND score <= 10))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE investimentos (
    id            BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id       CHAR(36)       NOT NULL,
    operacao      ENUM('compra', 'venda') NOT NULL,
    tipo          VARCHAR(64)    NOT NULL,
    ticker        VARCHAR(32)    NOT NULL,
    setor         VARCHAR(255)   NOT NULL DEFAULT '',
    data          DATE           NOT NULL,
    quantidade    DECIMAL(18, 6) NOT NULL,
    preco         DECIMAL(14, 4) NOT NULL,
    outros_custos DECIMAL(14, 2) NOT NULL DEFAULT 0,
    valor_total   DECIMAL(14, 2) NOT NULL,
    score         SMALLINT       NULL,
    criado_por    VARCHAR(255)   NOT NULL,
    created_at    TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    KEY idx_investimentos_user (user_id),
    CONSTRAINT fk_investimentos_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_investimentos_score CHECK (score IS NULL OR (score >= 0 AND score <= 10))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE target_metas (
    id             BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id        CHAR(36)       NOT NULL,
    tipo           VARCHAR(64)    NOT NULL,
    target_percent DECIMAL(5, 2)  NOT NULL,
    updated_at     TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    UNIQUE KEY uk_target_metas_user_tipo (user_id, tipo),
    CONSTRAINT fk_target_metas_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE,
    CONSTRAINT chk_target_metas_percent CHECK (target_percent >= 0 AND target_percent <= 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE convites (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(255) NULL,
    email         VARCHAR(255) NOT NULL,
    role          ENUM('admin', 'editor', 'leitor') NOT NULL DEFAULT 'leitor',
    status        ENUM('pendente', 'aceito', 'expirado') NOT NULL,
    criado_em     TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    convidado_por VARCHAR(255) NOT NULL,
    invited_by    CHAR(36)     NULL,
    KEY idx_convites_email (email),
    KEY idx_convites_invited_by (invited_by),
    CONSTRAINT fk_convites_invited_by FOREIGN KEY (invited_by) REFERENCES profiles (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE whatsapp_links (
    id                   CHAR(36)     NOT NULL PRIMARY KEY,
    user_id              CHAR(36)     NOT NULL,
    workspace_id         CHAR(36)     NOT NULL,
    phone_e164           VARCHAR(32)  NULL,
    link_code            VARCHAR(32)  NULL,
    link_code_expires_at TIMESTAMP(3) NULL,
    verified_at          TIMESTAMP(3) NULL,
    created_at           TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at           TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    UNIQUE KEY uk_whatsapp_links_phone (phone_e164),
    UNIQUE KEY uk_whatsapp_links_user (user_id),
    KEY idx_whatsapp_links_workspace (workspace_id),
    CONSTRAINT fk_whatsapp_links_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_whatsapp_links_workspace FOREIGN KEY (workspace_id) REFERENCES profiles (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE whatsapp_sessions (
    phone_e164 VARCHAR(32)  NOT NULL PRIMARY KEY,
    user_id    CHAR(36)     NULL,
    state      ENUM('idle', 'awaiting_confirm', 'awaiting_link_code', 'linking') NOT NULL DEFAULT 'idle',
    draft      JSON         NULL,
    expires_at TIMESTAMP(3) NOT NULL,
    updated_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    KEY idx_whatsapp_sessions_user (user_id),
    KEY idx_whatsapp_sessions_expires (expires_at),
    CONSTRAINT fk_whatsapp_sessions_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE whatsapp_message_log (
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    phone_e164 VARCHAR(32)  NOT NULL,
    direction  ENUM('in', 'out') NOT NULL,
    body       TEXT         NOT NULL,
    created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    KEY idx_whatsapp_log_phone (phone_e164, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
