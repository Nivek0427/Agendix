package com.agendix.dto.response;

public record HorarioEmpleadoResponse(
        Long id,
        Long empleadoId,
        Byte diaSemana,
        String horaInicio,
        String horaFin
) {
}
