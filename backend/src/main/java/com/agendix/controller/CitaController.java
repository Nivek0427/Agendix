package com.agendix.controller;

import com.agendix.dto.request.CrearCitaRequest;
import com.agendix.dto.request.DisponibilidadRequest;
import com.agendix.dto.request.ReprogramarCitaRequest;
import com.agendix.dto.response.CancelacionResponse;
import com.agendix.dto.response.CitaResponse;
import com.agendix.dto.response.DisponibilidadResponse;
import com.agendix.dto.response.HistorialCitaResponse;
import com.agendix.enums.EstadoCita;
import com.agendix.service.CitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/citas")
@PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
public class CitaController {
    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping("/disponibilidad")
    public DisponibilidadResponse consultarDisponibilidad(@Valid DisponibilidadRequest request) {
        return citaService.consultarDisponibilidad(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CitaResponse registrar(@Valid @RequestBody CrearCitaRequest request) {
        return citaService.registrar(request);
    }

    @GetMapping
    public List<CitaResponse> listar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) Long empleadoId,
            @RequestParam(required = false) EstadoCita estado) {
        return citaService.listar(fecha, empleadoId, estado);
    }

    @GetMapping("/{id}")
    public CitaResponse obtener(@PathVariable Long id) {
        return citaService.obtener(id);
    }

    @GetMapping("/{id}/historial")
    public List<HistorialCitaResponse> historial(@PathVariable Long id) {
        return citaService.historial(id);
    }

    @PatchMapping("/{id}/reprogramacion")
    public CitaResponse reprogramar(@PathVariable Long id,
                                    @Valid @RequestBody ReprogramarCitaRequest request) {
        return citaService.reprogramar(id, request);
    }

    @PatchMapping("/{id}/cancelacion")
    public CancelacionResponse cancelar(@PathVariable Long id) {
        return citaService.cancelar(id);
    }
}
