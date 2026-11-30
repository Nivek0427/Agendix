package com.agendix.dto.response;

public record NegocioResponse(
        Long id,
        String nombre,
        String telefono,
        String direccion,
        Boolean activo
) {
}
