package com.agendix.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record HorarioEmpleadoRequest(
        @NotNull(message = "El día de la semana es obligatorio.")
        @Min(value = 1, message = "El día de la semana debe estar entre 1 y 7.")
        @Max(value = 7, message = "El día de la semana debe estar entre 1 y 7.")
        Byte diaSemana,

        @NotNull(message = "La hora inicial es obligatoria.")
        @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$", message = "La hora inicial debe tener formato HH:mm.")
        String horaInicio,

        @NotNull(message = "La hora final es obligatoria.")
        @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$", message = "La hora final debe tener formato HH:mm.")
        String horaFin
) {
    @AssertTrue(message = "La hora inicial debe ser anterior a la hora final.")
    public boolean isIntervaloValido() {
        return horaInicio == null || horaFin == null || horaInicio.compareTo(horaFin) < 0;
    }
}
