package com.agendix.dto.response;

import com.agendix.enums.EstadoCita;

import java.time.OffsetDateTime;

public record CitaResponse(
        Long id,
        String codigo,
        Long negocioId,
        Long servicioId,
        Long empleadoId,
        ClienteResponse cliente,
        OffsetDateTime fechaHoraInicio,
        OffsetDateTime fechaHoraFin,
        EstadoCita estado,
        Integer duracionMinutos
) {
}
