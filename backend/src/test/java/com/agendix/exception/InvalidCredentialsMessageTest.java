package com.agendix.exception;

import com.agendix.dto.response.ErrorResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InvalidCredentialsMessageTest {

    @Test
    void usaMensajeGenericoSinRevelarSiLaCuentaExiste() {
        ErrorResponse response = new GlobalExceptionHandler()
                .handleInvalidCredentials()
                .getBody();

        assertEquals(401, response.codigo());
        assertEquals("El correo electrónico o la contraseña son incorrectos.", response.mensaje());
    }
}
