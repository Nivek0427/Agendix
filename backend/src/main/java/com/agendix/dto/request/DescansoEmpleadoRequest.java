package com.agendix.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record DescansoEmpleadoRequest(
        @NotNull(message = "La hora inicial del descanso es obligatoria.")
        @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$", message = "La hora inicial debe tener formato HH:mm.")
        String horaInicio,

        @NotNull(message = "La hora final del descanso es obligatoria.")
        @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$", message = "La hora final debe tener formato HH:mm.")
        String horaFin
) {
    @AssertTrue(message = "La hora inicial debe ser anterior a la hora final.")
    public boolean isIntervaloValido() {
        return horaInicio == null || horaFin == null || horaInicio.compareTo(horaFin) < 0;
    }
}
