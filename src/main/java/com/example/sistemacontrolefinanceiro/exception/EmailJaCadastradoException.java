package com.example.sistemacontrolefinanceiro.exception;

public class EmailJaCadastradoException extends RuntimeException {
    public EmailJaCadastradoException(String message) {
        super("Email ja em uso");
    }
}
