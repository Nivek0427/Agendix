package com.agendix.exception;

import com.agendix.dto.response.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void notFoundSeConvierteEnErrorResponse() {
        ResponseEntity<ErrorResponse> response = handler.handleNotFound(
                new ResourceNotFoundException("El recurso no existe."));

        assertEquals(404, response.getStatusCode().value());
        assertEquals("NOT_FOUND", response.getBody().error());
        assertEquals("El recurso no existe.", response.getBody().mensaje());
    }

    @Test
    void reglaDeNegocioSeConvierteEnUnprocessableEntity() {
        ResponseEntity<ErrorResponse> response = handler.handleBusinessRule(
                new BusinessRuleException("La operación no cumple las reglas del negocio."));

        assertEquals(422, response.getStatusCode().value());
        assertEquals("UNPROCESSABLE_ENTITY", response.getBody().error());
    }
}
