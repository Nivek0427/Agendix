package com.agendix.dto.response;

import java.time.LocalDateTime;

public record ClienteDetalleResponse(
        Long id,
        Long negocioId,
        String nombre,
        String telefono,
        String email,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
