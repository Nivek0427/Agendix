package com.agendix.mapper;

import com.agendix.dto.response.DescansoEmpleadoResponse;
import com.agendix.entity.DescansoEmpleado;

public final class DescansoEmpleadoMapper {

    private DescansoEmpleadoMapper() {
    }

    public static DescansoEmpleadoResponse toResponse(DescansoEmpleado descanso) {
        return new DescansoEmpleadoResponse(descanso.getId(), descanso.getHorarioEmpleado().getId(),
                descanso.getHoraInicio().toString(), descanso.getHoraFin().toString());
    }
}
