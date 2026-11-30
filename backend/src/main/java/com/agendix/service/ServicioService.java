package com.agendix.service;

import com.agendix.dto.request.ServicioRequest;
import com.agendix.dto.response.ServicioResponse;

import java.util.List;

public interface ServicioService {
    List<ServicioResponse> listar();
    ServicioResponse obtener(Long servicioId);
    ServicioResponse registrar(ServicioRequest request);
    ServicioResponse actualizar(Long servicioId, ServicioRequest request);
    ServicioResponse cambiarEstado(Long servicioId, boolean activo);
}
