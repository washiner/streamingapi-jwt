-- Tabela de refresh tokens — armazena os "cupons de renovação"
-- Fica no banco porque precisamos invalidar tokens no logout
CREATE TABLE refresh_tokens
(

    -- Chave primária
    id         BIGSERIAL PRIMARY KEY,

    -- O token em si — string única gerada aleatoriamente
    token      VARCHAR(255) NOT NULL UNIQUE,

    -- Qual usuário é dono desse token
    -- ON DELETE CASCADE → se o usuário for deletado, o token some junto
    usuario_id BIGINT       NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,

    -- Quando esse token expira — 7 dias após o login
    expira_em  TIMESTAMP    NOT NULL,

    -- Se o token já foi usado ou revogado (logout)
    -- false = válido, true = inválido
    revogado   BOOLEAN      NOT NULL DEFAULT FALSE,

    -- Quando foi criado
    criado_em  TIMESTAMP    NOT NULL DEFAULT NOW()
);