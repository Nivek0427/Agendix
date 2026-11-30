package com.agendix.service.serviceimpl;

import com.agendix.dto.request.EmpleadoRequest;
import com.agendix.dto.response.EmpleadoResponse;
import com.agendix.entity.Empleado;
import com.agendix.entity.EmpleadoServicio;
import com.agendix.entity.Negocio;
import com.agendix.entity.Servicio;
import com.agendix.entity.Usuario;
import com.agendix.exception.BusinessRuleException;
import com.agendix.exception.ConflictException;
import com.agendix.exception.ResourceNotFoundException;
import com.agendix.mapper.EmpleadoMapper;
import com.agendix.repository.EmpleadoRepository;
import com.agendix.repository.EmpleadoServicioRepository;
import com.agendix.repository.NegocioRepository;
import com.agendix.repository.ServicioRepository;
import com.agendix.repository.UsuarioRepository;
import com.agendix.security.CurrentUser;
import com.agendix.service.EmpleadoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class EmpleadoServiceImpl implements EmpleadoService {
    private final EmpleadoRepository empleadoRepository;
    private final EmpleadoServicioRepository empleadoServicioRepository;
    private final NegocioRepository negocioRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicioRepository servicioRepository;
    private final CurrentUser currentUser;

    public EmpleadoServiceImpl(EmpleadoRepository empleadoRepository,
                               EmpleadoServicioRepository empleadoServicioRepository,
                               NegocioRepository negocioRepository,
                               UsuarioRepository usuarioRepository,
                               ServicioRepository servicioRepository,
                               CurrentUser currentUser) {
        this.empleadoRepository = empleadoRepository;
        this.empleadoServicioRepository = empleadoServicioRepository;
        this.negocioRepository = negocioRepository;
        this.usuarioRepository = usuarioRepository;
        this.servicioRepository = servicioRepository;
        this.currentUser = currentUser;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpleadoResponse> listar() {
        return empleadoRepository.findAllByNegocioIdOrderByNombreAsc(businessId()).stream()
                .map(EmpleadoMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmpleadoResponse obtener(Long empleadoId) { return EmpleadoMapper.toResponse(findEmpleado(empleadoId)); }

    @Override
    @Transactional
    public EmpleadoResponse registrar(EmpleadoRequest request) {
        Long negocioId = businessId();
        Negocio negocio = findNegocio(negocioId);
        Usuario usuario = null;
        if (request.usuarioId() != null) {
            usuario = usuarioRepository.findByIdAndNegocioId(request.usuarioId(), negocioId)
                    .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe en el negocio."));
            if (empleadoRepository.findByUsuarioIdAndNegocioId(request.usuarioId(), negocioId).isPresent()) {
                throw new ConflictException("El usuario ya esta asociado a un empleado.");
            }
        }
        Empleado empleado = new Empleado(negocio, usuario, request.nombre().trim());
        apply(empleado, request);
        return EmpleadoMapper.toResponse(empleadoRepository.save(empleado));
    }

    @Override
    @Transactional
    public EmpleadoResponse actualizar(Long empleadoId, EmpleadoRequest request) {
        Empleado empleado = findEmpleado(empleadoId);
        if (request.usuarioId() != null && (empleado.getUsuario() == null
                || !request.usuarioId().equals(empleado.getUsuario().getId()))) {
            Usuario usuario = usuarioRepository.findByIdAndNegocioId(request.usuarioId(), businessId())
                    .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe en el negocio."));
            if (empleadoRepository.findByUsuarioIdAndNegocioId(request.usuarioId(), businessId())
                    .filter(existing -> !existing.getId().equals(empleadoId)).isPresent()) {
                throw new ConflictException("El usuario ya esta asociado a un empleado.");
            }
            empleado.setUsuario(usuario);
        }
        apply(empleado, request);
        return EmpleadoMapper.toResponse(empleadoRepository.save(empleado));
    }

    @Override
    @Transactional
    public EmpleadoResponse cambiarEstado(Long empleadoId, boolean activo) {
        Empleado empleado = findEmpleado(empleadoId);
        empleado.setActivo(activo);
        return EmpleadoMapper.toResponse(empleadoRepository.save(empleado));
    }

    @Override
    @Transactional
    public EmpleadoResponse asignarServicios(Long empleadoId, List<Long> servicioIds) {
        Empleado empleado = findEmpleado(empleadoId);
        if (servicioIds == null || servicioIds.isEmpty()) {
            throw new BusinessRuleException("Debe indicar al menos un servicio.");
        }
        Set<Long> ids = new HashSet<>(servicioIds);
        if (ids.size() != servicioIds.size()) throw new ConflictException("No se permiten servicios repetidos.");
        List<Servicio> servicios = ids.stream().map(id -> servicioRepository.findByIdAndNegocioId(id, businessId())
                .orElseThrow(() -> new ResourceNotFoundException("Un servicio no pertenece al negocio."))).toList();
        servicios.forEach(servicio -> {
            if (!Boolean.TRUE.equals(servicio.getActivo())) throw new BusinessRuleException("Solo se pueden asignar servicios activos.");
            if (!empleadoServicioRepository.existsByIdEmpleadoIdAndIdServicioId(empleadoId, servicio.getId())) {
                empleadoServicioRepository.save(new EmpleadoServicio(empleado, servicio));
            }
        });
        return EmpleadoMapper.toResponse(empleado);
    }

    private void apply(Empleado empleado, EmpleadoRequest request) {
        empleado.setNombre(request.nombre().trim());
        empleado.setTelefono(request.telefono() == null ? null : request.telefono().replaceAll("\\s+", "").trim());
        empleado.setCargo(request.cargo() == null || request.cargo().isBlank() ? null : request.cargo().trim());
    }

    private Empleado findEmpleado(Long id) {
        return empleadoRepository.findByIdAndNegocioId(id, businessId())
                .orElseThrow(() -> new ResourceNotFoundException("El empleado no existe en el negocio."));
    }

    private Negocio findNegocio(Long id) {
        return negocioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El negocio autenticado no existe."));
    }

    private Long businessId() {
        Long id = currentUser.required().negocioId();
        if (id == null) throw new ResourceNotFoundException("El usuario no tiene un negocio asociado.");
        return id;
    }
}
