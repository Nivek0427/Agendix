package com.agendix.controller;

import com.agendix.dto.request.BloqueoEmpleadoRequest;
import com.agendix.dto.request.DescansoEmpleadoRequest;
import com.agendix.dto.request.HorarioEmpleadoRequest;
import com.agendix.dto.request.HorarioNegocioRequest;
import com.agendix.dto.response.BloqueoEmpleadoResponse;
import com.agendix.dto.response.DescansoEmpleadoResponse;
import com.agendix.dto.response.HorarioEmpleadoResponse;
import com.agendix.dto.response.HorarioNegocioResponse;
import com.agendix.service.DisponibilidadAdministrativaService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class DisponibilidadAdministrativaController {
    private final DisponibilidadAdministrativaService service;

    public DisponibilidadAdministrativaController(DisponibilidadAdministrativaService service) { this.service = service; }

    @GetMapping("/negocios/{id}/horarios")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public List<HorarioNegocioResponse> consultarHorarioNegocio(@PathVariable Long id) { return service.listarHorariosNegocio(id); }

    @PutMapping("/negocios/{id}/horarios")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public HorarioNegocioResponse configurarHorarioNegocio(@PathVariable Long id,
                                                           @Valid @RequestBody HorarioNegocioRequest request) {
        return service.configurarHorarioNegocio(id, request);
    }

    @GetMapping("/empleados/{id}/horarios")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public List<HorarioEmpleadoResponse> listarHorariosEmpleado(@PathVariable Long id) { return service.listarHorariosEmpleado(id); }

    @PutMapping("/empleados/{id}/horarios")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public HorarioEmpleadoResponse configurarHorarioEmpleado(@PathVariable Long id,
                                                              @Valid @RequestBody HorarioEmpleadoRequest request) {
        return service.configurarHorarioEmpleado(id, request);
    }

    @GetMapping("/horarios-empleado/{id}/descansos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public List<DescansoEmpleadoResponse> listarDescansos(@PathVariable Long id) { return service.listarDescansos(id); }

    @PostMapping("/horarios-empleado/{id}/descansos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public DescansoEmpleadoResponse registrarDescanso(@PathVariable Long id,
                                                      @Valid @RequestBody DescansoEmpleadoRequest request) {
        return service.registrarDescanso(id, request);
    }

    @GetMapping("/empleados/{id}/bloqueos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
    public List<BloqueoEmpleadoResponse> listarBloqueos(@PathVariable Long id) { return service.listarBloqueos(id); }

    @PostMapping("/empleados/{id}/bloqueos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public BloqueoEmpleadoResponse registrarBloqueo(@PathVariable Long id,
                                                    @Valid @RequestBody BloqueoEmpleadoRequest request) {
        return service.registrarBloqueo(id, request);
    }
}
