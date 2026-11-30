package com.agendix.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record ReprogramarCitaRequest(
        @NotNull(message = "La nueva fecha y hora de inicio son obligatorias.")
        OffsetDateTime nuevaFechaHoraInicio
) {
}
