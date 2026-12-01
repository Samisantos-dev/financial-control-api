package com.example.sistemacontrolefinanceiro.exception;

public class ReceitaNaoEncontradaException extends RuntimeException {
    public ReceitaNaoEncontradaException(String message) {
        super("Receita nao encontrada: " );
    }
}
