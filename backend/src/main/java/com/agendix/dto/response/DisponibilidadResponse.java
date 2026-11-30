package com.agendix.dto.response;

import java.time.LocalDate;
import java.util.List;

public record DisponibilidadResponse(
        LocalDate fecha,
        Long servicioId,
        Long empleadoId,
        Integer duracionMinutos,
        List<FranjaDisponibilidadResponse> franjas
) {
}
