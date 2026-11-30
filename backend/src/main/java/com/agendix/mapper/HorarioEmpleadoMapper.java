package com.agendix.mapper;

import com.agendix.dto.response.HorarioEmpleadoResponse;
import com.agendix.entity.HorarioEmpleado;

public final class HorarioEmpleadoMapper {

    private HorarioEmpleadoMapper() {
    }

    public static HorarioEmpleadoResponse toResponse(HorarioEmpleado horario) {
        return new HorarioEmpleadoResponse(horario.getId(), horario.getEmpleado().getId(), horario.getDiaSemana(),
                horario.getHoraInicio().toString(), horario.getHoraFin().toString());
    }
}
