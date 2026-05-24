package com.washiner.streamingapi.domain.enums;

// Enum define valores fixos — Role só pode ser ADMIN ou USER
// Nunca vai existir um "ROLE_SUPERUSER" por acidente
public enum Role {

    // Usuário comum — pode ver filmes
    USER,

    // Administrador — pode criar e deletar filmes
    ADMIN
}
