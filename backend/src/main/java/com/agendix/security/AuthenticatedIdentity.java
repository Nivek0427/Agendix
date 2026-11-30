package com.agendix.security;

import com.agendix.enums.NombreRol;

public record AuthenticatedIdentity(
        Long usuarioId,
        Long negocioId,
        Long empleadoId,
        NombreRol rol
) {
}
