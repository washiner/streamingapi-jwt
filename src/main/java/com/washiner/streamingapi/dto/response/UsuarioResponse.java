package com.washiner.streamingapi.dto.response;

import com.washiner.streamingapi.domain.enums.Role;
import java.time.LocalDateTime;

// O que a API devolve sobre o usuário
// Nunca inclui a senha — mesmo criptografada!
public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        Role role,
        LocalDateTime criadoEm
){}
