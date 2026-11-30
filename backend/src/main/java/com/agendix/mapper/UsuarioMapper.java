package com.agendix.mapper;

import com.agendix.dto.response.UsuarioResponse;
import com.agendix.entity.Usuario;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNegocio().getId(), usuario.getNombre(),
                usuario.getEmail(), usuario.getRol().getNombre(), usuario.getActivo());
    }
}
