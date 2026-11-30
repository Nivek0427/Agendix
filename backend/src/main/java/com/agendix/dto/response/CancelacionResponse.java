package com.agendix.dto.response;

import com.agendix.enums.EstadoCita;

public record CancelacionResponse(
        Long id,
        String codigo,
        EstadoCita estado,
        String mensaje
) {
}
