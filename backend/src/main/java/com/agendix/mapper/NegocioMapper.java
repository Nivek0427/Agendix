package com.agendix.mapper;

import com.agendix.dto.response.NegocioResponse;
import com.agendix.entity.Negocio;

public final class NegocioMapper {

    private NegocioMapper() {
    }

    public static NegocioResponse toResponse(Negocio negocio) {
        return new NegocioResponse(negocio.getId(), negocio.getNombre(), negocio.getTelefono(),
                negocio.getDireccion(), negocio.getActivo());
    }
}
