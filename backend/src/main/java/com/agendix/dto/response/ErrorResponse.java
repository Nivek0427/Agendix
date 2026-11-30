package com.agendix.dto.response;

import java.time.OffsetDateTime;

public record ErrorResponse(
        int codigo,
        String error,
        String mensaje,
        OffsetDateTime fechaHora
) {
}
