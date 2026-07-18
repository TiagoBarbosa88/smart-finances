-- Demo seed user — password: Demo@123
-- BCrypt hash (cost 10): $2a$10$v7o1jmX1hd.GX8y6cwcuB.aKTGiqRFDmSngthXPEe2RlfkugbwtvG

INSERT INTO users (id, email, password_hash, google_sub, created_at, updated_at)
VALUES (
    '50b94089-79f2-4a42-893d-be8fe26c26df',
    'demo@smartfinances.local',
    '$2a$10$v7o1jmX1hd.GX8y6cwcuB.aKTGiqRFDmSngthXPEe2RlfkugbwtvG',
    NULL,
    CURRENT_TIMESTAMP(3),
    CURRENT_TIMESTAMP(3)
);

INSERT INTO profiles (id, full_name, email, role, workspace_id, created_at, updated_at)
VALUES (
    '50b94089-79f2-4a42-893d-be8fe26c26df',
    'Demo Admin',
    'demo@smartfinances.local',
    'admin',
    '50b94089-79f2-4a42-893d-be8fe26c26df',
    CURRENT_TIMESTAMP(3),
    CURRENT_TIMESTAMP(3)
);

INSERT INTO target_metas (user_id, tipo, target_percent, updated_at)
VALUES
    ('50b94089-79f2-4a42-893d-be8fe26c26df', 'Ações', 50.00, CURRENT_TIMESTAMP(3)),
    ('50b94089-79f2-4a42-893d-be8fe26c26df', 'FIIs', 25.00, CURRENT_TIMESTAMP(3)),
    ('50b94089-79f2-4a42-893d-be8fe26c26df', 'ETFs', 25.00, CURRENT_TIMESTAMP(3)),
    ('50b94089-79f2-4a42-893d-be8fe26c26df', 'Tesouro Direto', 0.00, CURRENT_TIMESTAMP(3));

INSERT INTO transactions (user_id, data, descricao, categoria, valor, status, criado_por)
VALUES
    ('50b94089-79f2-4a42-893d-be8fe26c26df', '2026-01-31', 'Salário Tiago', 'Salário', 2393.00, 'pago', 'Seed Demo'),
    ('50b94089-79f2-4a42-893d-be8fe26c26df', '2026-01-31', 'Salário Giselle', 'Salário', 4800.00, 'pago', 'Seed Demo'),
    ('50b94089-79f2-4a42-893d-be8fe26c26df', '2026-01-27', 'Cartão Itaú', 'Outros', 3654.14, 'pago', 'Seed Demo'),
    ('50b94089-79f2-4a42-893d-be8fe26c26df', '2026-01-05', 'Garagem', 'Transporte', 170.00, 'pago', 'Seed Demo'),
    ('50b94089-79f2-4a42-893d-be8fe26c26df', '2026-08-01', 'Nubank Giselle', 'Outros', 403.33, 'pendente', 'Seed Demo');
