package com.agendix.controller;

import com.agendix.dto.request.ClienteRequest;
import com.agendix.dto.response.ClienteDetalleResponse;
import com.agendix.dto.response.ClienteResponse;
import com.agendix.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clientes")
@PreAuthorize("hasAnyRole('ADMINISTRADOR','EMPLEADO')")
public class ClienteController {
    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) { this.clienteService = clienteService; }

    @GetMapping
    public List<ClienteResponse> listar(@RequestParam(required = false) String busqueda) {
        return clienteService.listar(busqueda);
    }

    @GetMapping("/{id}")
    public ClienteDetalleResponse obtener(@PathVariable Long id) { return clienteService.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteDetalleResponse registrar(@Valid @RequestBody ClienteRequest request) {
        return clienteService.registrar(request);
    }

    @PutMapping("/{id}")
    public ClienteDetalleResponse actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request) {
        return clienteService.actualizar(id, request);
    }
}
