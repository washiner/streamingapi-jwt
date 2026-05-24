package com.washiner.streamingapi.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// Dados que o ADMIN manda para cadastrar um filme
public record FilmeRequest(

        @NotBlank(message = "Título é obrigatório")
        @Size(max = 200, message = "Título deve ter no máximo 200 caracteres")
        String titulo,

        // Descrição é opcional — pode ser null
        String descricao,

        @NotBlank(message = "Gênero é obrigatório")
        String genero,

        @NotNull(message = "Ano é obrigatório")
        @Min(value = 1888, message = "Ano inválido — primeiro filme da história é 1888")
        @Max(value = 2030, message = "Ano inválido")
        Integer ano,

        @NotNull(message = "Nota é obrigatória")
        @DecimalMin(value = "0.0", message = "Nota mínima é 0.0")
        @DecimalMax(value = "10.0", message = "Nota máxima é 10.0")
        BigDecimal nota
){}
