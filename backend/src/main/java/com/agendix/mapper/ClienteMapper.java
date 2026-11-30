package com.agendix.mapper;

import com.agendix.dto.response.ClienteDetalleResponse;
import com.agendix.dto.response.ClienteResponse;
import com.agendix.entity.Cliente;

public final class ClienteMapper {

    private ClienteMapper() {
    }

    public static ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(cliente.getNombre(), cliente.getTelefono(), cliente.getEmail());
    }

    public static ClienteDetalleResponse toDetailResponse(Cliente cliente) {
        return new ClienteDetalleResponse(cliente.getId(), cliente.getNegocio().getId(), cliente.getNombre(),
                cliente.getTelefono(), cliente.getEmail(), cliente.getCreatedAt(), cliente.getUpdatedAt());
    }
}
