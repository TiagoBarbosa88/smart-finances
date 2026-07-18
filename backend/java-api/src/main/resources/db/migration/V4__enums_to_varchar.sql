-- Align MySQL ENUM columns with Hibernate validate (expects VARCHAR for @Enumerated STRING / String fields)

ALTER TABLE profiles
    MODIFY COLUMN role VARCHAR(16) NOT NULL DEFAULT 'leitor';

ALTER TABLE transactions
    MODIFY COLUMN status VARCHAR(16) NOT NULL;

ALTER TABLE ativos
    MODIFY COLUMN tipo VARCHAR(32) NOT NULL;

ALTER TABLE investimentos
    MODIFY COLUMN operacao VARCHAR(16) NOT NULL;

ALTER TABLE convites
    MODIFY COLUMN role VARCHAR(16) NOT NULL DEFAULT 'leitor',
    MODIFY COLUMN status VARCHAR(16) NOT NULL;

ALTER TABLE whatsapp_sessions
    MODIFY COLUMN state VARCHAR(32) NOT NULL DEFAULT 'idle';

ALTER TABLE whatsapp_message_log
    MODIFY COLUMN direction VARCHAR(8) NOT NULL;
