package com.agendix.dto.response;

public record HorarioNegocioResponse(
        Long negocioId,
        String diaSemana,
        String horaInicio,
        String horaFin,
        String mensaje
) {
}
