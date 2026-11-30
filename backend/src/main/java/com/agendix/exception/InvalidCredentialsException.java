package com.agendix.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Credenciales de autenticación inválidas.");
    }
}
