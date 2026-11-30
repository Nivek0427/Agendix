package com.agendix.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.OffsetDateTime;

public record CrearCitaRequest(
        @NotNull(message = "El servicio es obligatorio.")
        @Positive(message = "El identificador del servicio debe ser positivo.")
        Long servicioId,

        @NotNull(message = "El empleado es obligatorio.")
        @Positive(message = "El identificador del empleado debe ser positivo.")
        Long empleadoId,

        @NotNull(message = "La fecha y hora de inicio son obligatorias.")
        OffsetDateTime fechaHoraInicio,

        @NotNull(message = "Los datos del cliente son obligatorios.")
        @Valid ClienteRequest cliente
) {
}
