package com.agendix.mapper;

import com.agendix.dto.response.BloqueoEmpleadoResponse;
import com.agendix.entity.BloqueoDisponibilidad;

public final class BloqueoDisponibilidadMapper {

    private BloqueoDisponibilidadMapper() {
    }

    public static BloqueoEmpleadoResponse toResponse(BloqueoDisponibilidad bloqueo, String mensaje) {
        return new BloqueoEmpleadoResponse(bloqueo.getId(), bloqueo.getEmpleado().getId(),
                DateTimeMapper.toOffset(bloqueo.getInicio()), DateTimeMapper.toOffset(bloqueo.getFin()),
                bloqueo.getMotivo(), mensaje);
    }
}
