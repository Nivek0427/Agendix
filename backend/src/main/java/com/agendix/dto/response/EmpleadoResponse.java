package com.agendix.dto.response;

public record EmpleadoResponse(
        Long id,
        Long negocioId,
        Long usuarioId,
        String nombre,
        String telefono,
        String cargo,
        Boolean activo
) {
}
