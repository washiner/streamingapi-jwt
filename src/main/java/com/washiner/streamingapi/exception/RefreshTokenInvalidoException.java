package com.washiner.streamingapi.exception;

// Lançada quando o refresh token não existe, foi revogado ou expirou
public class RefreshTokenInvalidoException extends RuntimeException {

    public RefreshTokenInvalidoException() {
        super("Refresh token inválido ou expirado");
    }
}
