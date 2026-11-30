package com.agendix.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record HorarioNegocioRequest(
        @NotBlank(message = "El día de la semana es obligatorio.")
        @Pattern(regexp = "LUNES|MARTES|MIERCOLES|JUEVES|VIERNES|SABADO|DOMINGO",
                message = "El día de la semana no es válido.")
        String diaSemana,

        @NotBlank(message = "La hora inicial es obligatoria.")
        @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$", message = "La hora inicial debe tener formato HH:mm.")
        String horaInicio,

        @NotBlank(message = "La hora final es obligatoria.")
        @Pattern(regexp = "^([01][0-9]|2[0-3]):[0-5][0-9]$", message = "La hora final debe tener formato HH:mm.")
        String horaFin
) {
    @AssertTrue(message = "La hora inicial debe ser anterior a la hora final.")
    public boolean isIntervaloValido() {
        if (horaInicio == null || horaFin == null || !horaInicio.matches("^([01][0-9]|2[0-3]):[0-5][0-9]$")
                || !horaFin.matches("^([01][0-9]|2[0-3]):[0-5][0-9]$")) {
            return true;
        }
        return horaInicio.compareTo(horaFin) < 0;
    }
}
