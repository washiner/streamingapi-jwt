package com.washiner.streamingapi.dto.response;

// Resposta do login e do refresh
// Devolve os dois tokens para o cliente
public record AuthResponse(

        // O JWT — válido por 15 minutos
        String accessToken,

        // O Refresh Token — válido por 7 dias
        String refreshToken,

        // Tipo do token — sempre "Bearer"
        // O cliente usa assim: Authorization: Bearer <accessToken>
        String tokenType
) {
    // Construtor auxiliar — preenche tokenType automaticamente
    // Assim nunca esquecemos de passar "Bearer"
    public AuthResponse(String accessToken, String refreshToken) {
        this(accessToken, refreshToken, "Bearer");
    }
}
