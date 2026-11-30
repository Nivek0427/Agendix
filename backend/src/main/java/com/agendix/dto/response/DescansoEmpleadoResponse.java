package com.agendix.dto.response;

public record DescansoEmpleadoResponse(
        Long id,
        Long horarioEmpleadoId,
        String horaInicio,
        String horaFin
) {
}
