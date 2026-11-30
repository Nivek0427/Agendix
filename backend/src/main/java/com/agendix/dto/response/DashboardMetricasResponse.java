package com.agendix.dto.response;

public record DashboardMetricasResponse(
        long total,
        long pendientes,
        long confirmadas,
        long canceladas,
        long completadas
) {
}
