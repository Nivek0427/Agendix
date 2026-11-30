package com.agendix.mapper;

import com.agendix.dto.response.CitaResponse;
import com.agendix.entity.Cita;

public final class CitaMapper {

    private CitaMapper() {
    }

    public static CitaResponse toResponse(Cita cita, String codigo) {
        return new CitaResponse(cita.getId(), codigo, cita.getNegocio().getId(), cita.getServicio().getId(),
                cita.getEmpleado().getId(), ClienteMapper.toResponse(cita.getCliente()),
                DateTimeMapper.toOffset(cita.getInicio()), DateTimeMapper.toOffset(cita.getFin()),
                cita.getEstado(), cita.getDuracionMinutos());
    }
}
