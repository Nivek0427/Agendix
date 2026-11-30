package com.agendix.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void clienteValidoNoTieneViolaciones() {
        ClienteRequest request = new ClienteRequest("Laura Gomez", "3001234567", "laura@example.com");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void clienteInvalidoRechazaNombreTelefonoYCorreo() {
        ClienteRequest request = new ClienteRequest("", "12", "correo-invalido");

        Set<?> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void crearCitaValidaClienteAnidado() {
        CrearCitaRequest request = new CrearCitaRequest(3L, 7L, OffsetDateTime.parse("2026-11-18T10:30:00-05:00"),
                new ClienteRequest("Laura Gomez", "3001234567", null));

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void horarioRechazaIntervaloInvertido() {
        HorarioNegocioRequest request = new HorarioNegocioRequest("LUNES", "18:00", "09:00");

        assertFalse(validator.validate(request).isEmpty());
    }
}
