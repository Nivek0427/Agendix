package com.agendix.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record BloqueoEmpleadoRequest(
        @NotNull(message = "La fecha inicial es obligatoria.")
        OffsetDateTime fechaInicio,

        @NotNull(message = "La fecha final es obligatoria.")
        OffsetDateTime fechaFin,

        @NotBlank(message = "El motivo del bloqueo es obligatorio.")
        @Size(min = 3, max = 200, message = "El motivo debe tener entre 3 y 200 caracteres.")
        String motivo
) {
    @AssertTrue(message = "La fecha inicial debe ser anterior a la fecha final.")
    public boolean isIntervaloValido() {
        return fechaInicio == null || fechaFin == null || fechaInicio.isBefore(fechaFin);
    }
}
