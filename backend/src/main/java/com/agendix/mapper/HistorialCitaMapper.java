package com.agendix.mapper;

import com.agendix.dto.response.HistorialCitaResponse;
import com.agendix.entity.HistorialCita;

public final class HistorialCitaMapper {

    private HistorialCitaMapper() {
    }

    public static HistorialCitaResponse toResponse(HistorialCita historial) {
        return new HistorialCitaResponse(historial.getId(), historial.getCita().getId(), historial.getUsuario().getId(),
                historial.getTipoEvento(), historial.getEstadoAnterior(), historial.getEstadoNuevo(),
                DateTimeMapper.toOffset(historial.getInicioAnterior()), DateTimeMapper.toOffset(historial.getFinAnterior()),
                DateTimeMapper.toOffset(historial.getInicioNuevo()), DateTimeMapper.toOffset(historial.getFinNuevo()),
                historial.getMotivo(), DateTimeMapper.toOffset(historial.getCreatedAt()));
    }
}
