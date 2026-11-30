package com.agendix.mapper;

import com.agendix.dto.response.ServicioResponse;
import com.agendix.entity.Servicio;

public final class ServicioMapper {

    private ServicioMapper() {
    }

    public static ServicioResponse toResponse(Servicio servicio) {
        return new ServicioResponse(servicio.getId(), servicio.getNegocio().getId(), servicio.getNombre(),
                servicio.getDescripcion(), servicio.getDuracionMinutos(), servicio.getPrecio(), servicio.getActivo());
    }
}
