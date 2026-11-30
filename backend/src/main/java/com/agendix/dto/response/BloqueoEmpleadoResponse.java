package com.agendix.dto.response;

import java.time.OffsetDateTime;

public record BloqueoEmpleadoResponse(
        Long id,
        Long empleadoId,
        OffsetDateTime fechaInicio,
        OffsetDateTime fechaFin,
        String motivo,
        String mensaje
) {
}
