package com.agendix.service.serviceimpl;

import com.agendix.dto.request.ClienteRequest;
import com.agendix.dto.response.ClienteDetalleResponse;
import com.agendix.dto.response.ClienteResponse;
import com.agendix.entity.Cliente;
import com.agendix.entity.Negocio;
import com.agendix.exception.ConflictException;
import com.agendix.exception.ResourceNotFoundException;
import com.agendix.mapper.ClienteMapper;
import com.agendix.repository.ClienteRepository;
import com.agendix.repository.NegocioRepository;
import com.agendix.security.CurrentUser;
import com.agendix.service.ClienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {
    private final ClienteRepository clienteRepository;
    private final NegocioRepository negocioRepository;
    private final CurrentUser currentUser;

    public ClienteServiceImpl(ClienteRepository clienteRepository, NegocioRepository negocioRepository,
                               CurrentUser currentUser) {
        this.clienteRepository = clienteRepository;
        this.negocioRepository = negocioRepository;
        this.currentUser = currentUser;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar(String busqueda) {
        String termino = busqueda == null ? "" : busqueda.trim().toLowerCase();
        return clienteRepository.findAllByNegocioIdOrderByNombreAsc(businessId()).stream()
                .filter(cliente -> termino.isBlank()
                        || cliente.getNombre().toLowerCase().contains(termino)
                        || digits(cliente.getTelefono()).contains(digits(termino)))
                .map(ClienteMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteDetalleResponse obtener(Long clienteId) {
        return ClienteMapper.toDetailResponse(findCliente(clienteId));
    }

    @Override
    @Transactional
    public ClienteDetalleResponse registrar(ClienteRequest request) {
        Long negocioId = businessId();
        String telefono = normalizePhone(request.telefono());
        if (clienteRepository.existsByNegocioIdAndTelefono(negocioId, telefono)) {
            throw new ConflictException("Ya existe un cliente con ese telefono en el negocio.");
        }
        Cliente cliente = new Cliente(findNegocio(negocioId), request.nombre().trim(), telefono,
                request.email() == null || request.email().isBlank() ? null : request.email().trim().toLowerCase());
        return ClienteMapper.toDetailResponse(clienteRepository.save(cliente));
    }

    @Override
    @Transactional
    public ClienteDetalleResponse actualizar(Long clienteId, ClienteRequest request) {
        Long negocioId = businessId();
        Cliente cliente = findCliente(clienteId);
        String telefono = normalizePhone(request.telefono());
        if (clienteRepository.existsByNegocioIdAndTelefonoAndIdNot(negocioId, telefono, clienteId)) {
            throw new ConflictException("Ya existe otro cliente con ese telefono en el negocio.");
        }
        apply(cliente, request, telefono);
        return ClienteMapper.toDetailResponse(clienteRepository.save(cliente));
    }

    private Cliente findCliente(Long id) {
        return clienteRepository.findByIdAndNegocioId(id, businessId())
                .orElseThrow(() -> new ResourceNotFoundException("El cliente no existe en el negocio."));
    }

    private Negocio findNegocio(Long id) {
        return negocioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El negocio autenticado no existe."));
    }

    private void apply(Cliente cliente, ClienteRequest request, String telefono) {
        cliente.setNombre(request.nombre().trim());
        cliente.setTelefono(telefono);
        cliente.setEmail(request.email() == null || request.email().isBlank()
                ? null : request.email().trim().toLowerCase());
    }

    private Long businessId() {
        Long id = currentUser.required().negocioId();
        if (id == null) throw new ResourceNotFoundException("El usuario no tiene un negocio asociado.");
        return id;
    }

    private String normalizePhone(String value) { return digits(value); }
    private String digits(String value) { return value == null ? "" : value.replaceAll("\\D", ""); }
}
