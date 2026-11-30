package com.agendix.dto.response;

import com.agendix.enums.NombreRol;

public record UsuarioResponse(
        Long id,
        Long negocioId,
        String nombre,
        String email,
        NombreRol rol,
        Boolean activo
) {
}
