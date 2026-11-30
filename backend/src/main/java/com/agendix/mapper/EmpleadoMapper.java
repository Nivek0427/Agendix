package com.agendix.mapper;

import com.agendix.dto.response.EmpleadoResponse;
import com.agendix.entity.Empleado;

public final class EmpleadoMapper {

    private EmpleadoMapper() {
    }

    public static EmpleadoResponse toResponse(Empleado empleado) {
        return new EmpleadoResponse(empleado.getId(), empleado.getNegocio().getId(),
                empleado.getUsuario() == null ? null : empleado.getUsuario().getId(), empleado.getNombre(),
                empleado.getTelefono(), empleado.getCargo(), empleado.getActivo());
    }
}
