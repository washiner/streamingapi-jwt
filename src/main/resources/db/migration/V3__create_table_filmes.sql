-- Tabela de filmes — o recurso principal da nossa API
CREATE TABLE filmes
(

    -- Chave primária gerada automaticamente
    id        BIGSERIAL PRIMARY KEY,

    -- Título do filme
    titulo    VARCHAR(200)  NOT NULL,

    -- Descrição/sinopse
    descricao TEXT,

    -- Gênero do filme: Ação, Drama, Comédia...
    genero    VARCHAR(50)   NOT NULL,

    -- Ano de lançamento
    ano       INTEGER       NOT NULL,

    -- Nota de 0 a 10
    nota      DECIMAL(3, 1) NOT NULL,

    -- Se está disponível para assistir
    -- false = indisponível, true = disponível
    ativo     BOOLEAN       NOT NULL DEFAULT TRUE,

    -- Quando foi cadastrado
    criado_em TIMESTAMP     NOT NULL DEFAULT NOW()
);