package com.agendix.controller;

import com.agendix.dto.request.ServicioRequest;
import com.agendix.dto.response.ServicioResponse;
import com.agendix.service.ServicioService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/servicios")
@PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
public class ServicioController {
    private final ServicioService servicioService;

    public ServicioController(ServicioService servicioService) { this.servicioService = servicioService; }

    @GetMapping
    public List<ServicioResponse> listar() { return servicioService.listar(); }

    @GetMapping("/{id}")
    public ServicioResponse obtener(@PathVariable Long id) { return servicioService.obtener(id); }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ServicioResponse registrar(@Valid @RequestBody ServicioRequest request) { return servicioService.registrar(request); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ServicioResponse actualizar(@PathVariable Long id, @Valid @RequestBody ServicioRequest request) {
        return servicioService.actualizar(id, request);
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ServicioResponse activar(@PathVariable Long id) { return servicioService.cambiarEstado(id, true); }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ServicioResponse desactivar(@PathVariable Long id) { return servicioService.cambiarEstado(id, false); }
}
