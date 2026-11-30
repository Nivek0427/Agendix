package com.agendix.service;

import com.agendix.dto.request.ClienteRequest;
import com.agendix.dto.response.ClienteDetalleResponse;
import com.agendix.dto.response.ClienteResponse;

import java.util.List;

public interface ClienteService {
    List<ClienteResponse> listar(String busqueda);
    ClienteDetalleResponse obtener(Long clienteId);
    ClienteDetalleResponse registrar(ClienteRequest request);
    ClienteDetalleResponse actualizar(Long clienteId, ClienteRequest request);
}
