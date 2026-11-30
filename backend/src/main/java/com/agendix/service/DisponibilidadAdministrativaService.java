package com.agendix.service;

import com.agendix.dto.request.BloqueoEmpleadoRequest;
import com.agendix.dto.request.DescansoEmpleadoRequest;
import com.agendix.dto.request.HorarioEmpleadoRequest;
import com.agendix.dto.request.HorarioNegocioRequest;
import com.agendix.dto.response.BloqueoEmpleadoResponse;
import com.agendix.dto.response.DescansoEmpleadoResponse;
import com.agendix.dto.response.HorarioEmpleadoResponse;
import com.agendix.dto.response.HorarioNegocioResponse;

import java.util.List;

public interface DisponibilidadAdministrativaService {
    HorarioNegocioResponse consultarHorarioNegocio(Long negocioId);
    List<HorarioNegocioResponse> listarHorariosNegocio(Long negocioId);
    HorarioNegocioResponse configurarHorarioNegocio(Long negocioId, HorarioNegocioRequest request);
    List<HorarioEmpleadoResponse> listarHorariosEmpleado(Long empleadoId);
    HorarioEmpleadoResponse configurarHorarioEmpleado(Long empleadoId, HorarioEmpleadoRequest request);
    List<DescansoEmpleadoResponse> listarDescansos(Long horarioEmpleadoId);
    DescansoEmpleadoResponse registrarDescanso(Long horarioEmpleadoId, DescansoEmpleadoRequest request);
    List<BloqueoEmpleadoResponse> listarBloqueos(Long empleadoId);
    BloqueoEmpleadoResponse registrarBloqueo(Long empleadoId, BloqueoEmpleadoRequest request);
}
