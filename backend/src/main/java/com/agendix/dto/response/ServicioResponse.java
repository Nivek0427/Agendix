package com.agendix.dto.response;

import java.math.BigDecimal;

public record ServicioResponse(
        Long id,
        Long negocioId,
        String nombre,
        String descripcion,
        Integer duracionMinutos,
        BigDecimal precio,
        Boolean activo
) {
}
