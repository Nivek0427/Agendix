package com.agendix.controller;

import com.agendix.dto.request.EmpleadoRequest;
import com.agendix.dto.response.EmpleadoResponse;
import com.agendix.service.EmpleadoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/empleados")
@PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
public class EmpleadoController {
    private final EmpleadoService empleadoService;

    public EmpleadoController(EmpleadoService empleadoService) { this.empleadoService = empleadoService; }

    @GetMapping
    public List<EmpleadoResponse> listar() { return empleadoService.listar(); }

    @GetMapping("/{id}")
    public EmpleadoResponse obtener(@PathVariable Long id) { return empleadoService.obtener(id); }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EmpleadoResponse registrar(@Valid @RequestBody EmpleadoRequest request) { return empleadoService.registrar(request); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EmpleadoResponse actualizar(@PathVariable Long id, @Valid @RequestBody EmpleadoRequest request) {
        return empleadoService.actualizar(id, request);
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EmpleadoResponse activar(@PathVariable Long id) { return empleadoService.cambiarEstado(id, true); }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EmpleadoResponse desactivar(@PathVariable Long id) { return empleadoService.cambiarEstado(id, false); }

    @PutMapping("/{id}/servicios")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public EmpleadoResponse asignarServicios(@PathVariable Long id, @RequestBody @NotEmpty List<Long> servicioIds) {
        return empleadoService.asignarServicios(id, servicioIds);
    }
}
