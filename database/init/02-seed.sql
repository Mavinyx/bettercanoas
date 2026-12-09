-- ==========================================
-- SEED INICIAL - TRASHBUSTERS (CANOAS/RS)
-- ==========================================

-- 1. Inserir Papéis (Roles) dos Usuários
INSERT INTO papel (nome) VALUES
     ('ROLE_ADMIN'),
     ('ROLE_PLAYER'),
     ('ROLE_INSPECTOR')
ON CONFLICT (nome) DO NOTHING;

-- 2. Usuário administrador inicial
INSERT INTO usuario (login, senha, nome, xp)
VALUES (
    'teste',
    '$2b$10$1To17ygqbNjodkfAC01Yx.o58PljAEvXDCrRd79fRARd1rV/gM1eC',
    'Teste da Silva',
    0
)
ON CONFLICT (login) DO NOTHING;

INSERT INTO papel_usuario (papel_id, usuario_id)
SELECT p.id, u.id
FROM papel p
CROSS JOIN usuario u
WHERE p.nome = 'ROLE_ADMIN'
  AND u.login = 'teste'
ON CONFLICT (papel_id, usuario_id) DO NOTHING;

-- 2b. Usuário inspetor inicial para testes locais
INSERT INTO usuario (login, senha, nome, xp)
VALUES (
    'inspetor',
    '$2b$10$1To17ygqbNjodkfAC01Yx.o58PljAEvXDCrRd79fRARd1rV/gM1eC',
    'Inspetor Canoas',
    0
)
ON CONFLICT (login) DO NOTHING;

INSERT INTO papel_usuario (papel_id, usuario_id)
SELECT p.id, u.id
FROM papel p
CROSS JOIN usuario u
WHERE p.nome = 'ROLE_INSPECTOR'
  AND u.login = 'inspetor'
ON CONFLICT (papel_id, usuario_id) DO NOTHING;

-- 3. Inserir Status possíveis para os Inimigos/Bosses
INSERT INTO status (nome) VALUES
      ('ATIVO'),
      ('DERROTADO')
ON CONFLICT (nome) DO NOTHING;

-- 4. Inserir Status possíveis para as Denúncias de Lixo
INSERT INTO status_lixo (nome) VALUES
      ('VALIDATED'),
      ('REJECTED_AI'),
      ('CLEANED')
ON CONFLICT (nome) DO NOTHING;