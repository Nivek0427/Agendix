package com.agendix.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record DisponibilidadRequest(
        @NotNull(message = "El servicio es obligatorio.")
        @Positive(message = "El identificador del servicio debe ser positivo.")
        Long servicioId,

        @NotNull(message = "El empleado es obligatorio.")
        @Positive(message = "El identificador del empleado debe ser positivo.")
        Long empleadoId,

        @NotNull(message = "La fecha es obligatoria.")
        LocalDate fecha
) {
}
