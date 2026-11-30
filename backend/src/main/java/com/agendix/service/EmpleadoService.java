package com.agendix.service;

import com.agendix.dto.request.EmpleadoRequest;
import com.agendix.dto.response.EmpleadoResponse;

import java.util.List;

public interface EmpleadoService {
    List<EmpleadoResponse> listar();
    EmpleadoResponse obtener(Long empleadoId);
    EmpleadoResponse registrar(EmpleadoRequest request);
    EmpleadoResponse actualizar(Long empleadoId, EmpleadoRequest request);
    EmpleadoResponse cambiarEstado(Long empleadoId, boolean activo);
    EmpleadoResponse asignarServicios(Long empleadoId, List<Long> servicioIds);
}
