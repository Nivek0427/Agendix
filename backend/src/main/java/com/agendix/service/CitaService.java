package com.agendix.service;

import com.agendix.dto.request.CrearCitaRequest;
import com.agendix.dto.request.DisponibilidadRequest;
import com.agendix.dto.request.ReprogramarCitaRequest;
import com.agendix.dto.response.CancelacionResponse;
import com.agendix.dto.response.CitaResponse;
import com.agendix.dto.response.DisponibilidadResponse;
import com.agendix.dto.response.HistorialCitaResponse;
import com.agendix.enums.EstadoCita;

import java.time.LocalDate;
import java.util.List;

public interface CitaService {

    DisponibilidadResponse consultarDisponibilidad(DisponibilidadRequest request);

    CitaResponse registrar(CrearCitaRequest request);

    List<CitaResponse> listar(LocalDate fecha, Long empleadoId, EstadoCita estado);

    CitaResponse obtener(Long citaId);

    CitaResponse reprogramar(Long citaId, ReprogramarCitaRequest request);

    CancelacionResponse cancelar(Long citaId);

    List<HistorialCitaResponse> historial(Long citaId);
}
