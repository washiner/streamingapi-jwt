-- Tabela de usuários — quem vai se autenticar na API
CREATE TABLE usuarios
(
    -- Chave primária gerada automaticamente pelo banco
    id        BIGSERIAL PRIMARY KEY,

    -- Nome exibido do usuário
    nome      VARCHAR(100) NOT NULL,

    -- Email usado para login — único no sistema
    email     VARCHAR(150) NOT NULL UNIQUE,

    -- Senha criptografada — nunca guardamos senha pura!
    senha     VARCHAR(255) NOT NULL,

    -- Role do usuário: USER ou ADMIN
    -- VARCHAR simples — sem tipo customizado
    role      VARCHAR(20)  NOT NULL DEFAULT 'USER',

    -- Data de criação do registro
    criado_em TIMESTAMP    NOT NULL DEFAULT NOW()
);