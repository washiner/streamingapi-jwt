package com.washiner.streamingapi.exception;

// Lançada quando alguém tenta cadastrar um email que já existe
// RuntimeException → não precisa declarar no método com throws
public class EmailJaCadastradoException extends RuntimeException {

    public EmailJaCadastradoException(String email) {
        super("Email já cadastrado: " + email);
    }
}