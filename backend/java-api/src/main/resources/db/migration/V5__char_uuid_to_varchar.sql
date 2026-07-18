-- Align UUID CHAR(36) columns with Hibernate validate (expects VARCHAR(36) for String length=36)

-- Drop FKs that reference CHAR(36) PKs/columns before altering, then recreate.

ALTER TABLE profiles DROP FOREIGN KEY fk_profiles_user;
ALTER TABLE profiles DROP FOREIGN KEY fk_profiles_workspace;
ALTER TABLE refresh_tokens DROP FOREIGN KEY fk_refresh_tokens_user;
ALTER TABLE transactions DROP FOREIGN KEY fk_transactions_user;
ALTER TABLE ativos DROP FOREIGN KEY fk_ativos_user;
ALTER TABLE investimentos DROP FOREIGN KEY fk_investimentos_user;
ALTER TABLE target_metas DROP FOREIGN KEY fk_target_metas_user;
ALTER TABLE convites DROP FOREIGN KEY fk_convites_invited_by;
ALTER TABLE whatsapp_links DROP FOREIGN KEY fk_whatsapp_links_user;
ALTER TABLE whatsapp_links DROP FOREIGN KEY fk_whatsapp_links_workspace;
ALTER TABLE whatsapp_sessions DROP FOREIGN KEY fk_whatsapp_sessions_user;

ALTER TABLE users
    MODIFY COLUMN id VARCHAR(36) NOT NULL;

ALTER TABLE profiles
    MODIFY COLUMN id VARCHAR(36) NOT NULL,
    MODIFY COLUMN workspace_id VARCHAR(36) NOT NULL;

ALTER TABLE refresh_tokens
    MODIFY COLUMN user_id VARCHAR(36) NOT NULL;

ALTER TABLE transactions
    MODIFY COLUMN user_id VARCHAR(36) NOT NULL;

ALTER TABLE ativos
    MODIFY COLUMN user_id VARCHAR(36) NOT NULL;

ALTER TABLE investimentos
    MODIFY COLUMN user_id VARCHAR(36) NOT NULL;

ALTER TABLE target_metas
    MODIFY COLUMN user_id VARCHAR(36) NOT NULL;

ALTER TABLE convites
    MODIFY COLUMN invited_by VARCHAR(36) NULL;

ALTER TABLE whatsapp_links
    MODIFY COLUMN id VARCHAR(36) NOT NULL,
    MODIFY COLUMN user_id VARCHAR(36) NOT NULL,
    MODIFY COLUMN workspace_id VARCHAR(36) NOT NULL;

ALTER TABLE whatsapp_sessions
    MODIFY COLUMN user_id VARCHAR(36) NULL;

ALTER TABLE profiles
    ADD CONSTRAINT fk_profiles_user FOREIGN KEY (id) REFERENCES users (id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_profiles_workspace FOREIGN KEY (workspace_id) REFERENCES profiles (id);

ALTER TABLE refresh_tokens
    ADD CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE;

ALTER TABLE transactions
    ADD CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE;

ALTER TABLE ativos
    ADD CONSTRAINT fk_ativos_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE;

ALTER TABLE investimentos
    ADD CONSTRAINT fk_investimentos_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE;

ALTER TABLE target_metas
    ADD CONSTRAINT fk_target_metas_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE;

ALTER TABLE convites
    ADD CONSTRAINT fk_convites_invited_by FOREIGN KEY (invited_by) REFERENCES profiles (id) ON DELETE SET NULL;

ALTER TABLE whatsapp_links
    ADD CONSTRAINT fk_whatsapp_links_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_whatsapp_links_workspace FOREIGN KEY (workspace_id) REFERENCES profiles (id) ON DELETE CASCADE;

ALTER TABLE whatsapp_sessions
    ADD CONSTRAINT fk_whatsapp_sessions_user FOREIGN KEY (user_id) REFERENCES profiles (id) ON DELETE SET NULL;
