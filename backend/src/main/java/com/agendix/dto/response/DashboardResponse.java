package com.agendix.dto.response;

import java.time.LocalDate;
import java.util.List;

public record DashboardResponse(
        LocalDate fecha,
        DashboardMetricasResponse metricas,
        List<CitaResponse> proximasCitas
) {
}
