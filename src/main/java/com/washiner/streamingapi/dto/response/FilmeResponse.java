package com.washiner.streamingapi.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// O que a API devolve quando alguém busca um filme
// Nunca devolvemos a entidade direta — sempre o DTO
public record FilmeResponse(
        Long id,
        String titulo,
        String descricao,
        String genero,
        Integer ano,
        BigDecimal nota,
        boolean ativo,
        LocalDateTime criadoEm
){}
