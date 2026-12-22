package com.example.sistemacontrolefinanceiro.exception;

import org.springframework.validation.FieldError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Collectors;

    @RestControllerAdvice
    public class GlobalExceptionHandler {

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<String> tratarDadosInvalidos(MethodArgumentNotValidException e) {
            String mensagens = e.getBindingResult().getFieldErrors().stream()
                    .map(this::formatarErroDeCampo)
                    .collect(Collectors.joining("; "));

            return ResponseEntity.badRequest().body(mensagens);
        }

        private String formatarErroDeCampo(FieldError erro) {
            return erro.getField() + ": " + erro.getDefaultMessage();
        }

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<String> tratarResponseStatus(ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(e.getReason());
        }

        @ExceptionHandler(UsuarioJaExisteException.class)
        public ResponseEntity<String> tratarUsuarioJaExiste(UsuarioJaExisteException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }

        @ExceptionHandler(UsuarioNaoEncontradoException.class)
        public ResponseEntity<String> tratarUsuarioNaoEncontrado(UsuarioNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }

        @ExceptionHandler(SenhaIncorretaException.class)
        public ResponseEntity<String> tratarSenhaIncorreta(SenhaIncorretaException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());
        }

        @ExceptionHandler(DespesaNaoEncontradaException.class)
        public ResponseEntity<String> tratarDespesaNaoEncontrada(DespesaNaoEncontradaException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }

        @ExceptionHandler(ReceitaNaoEncontradaException.class)
        public  ResponseEntity<String> tratarReceitaNaoExiste (ReceitaNaoEncontradaException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
        @ExceptionHandler (EmailJaCadastradoException.class)
        public ResponseEntity<String> tratarEmailJaCadastrado(EmailJaCadastradoException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
