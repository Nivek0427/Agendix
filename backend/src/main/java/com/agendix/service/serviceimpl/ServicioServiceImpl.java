package com.agendix.service.serviceimpl;

import com.agendix.dto.request.ServicioRequest;
import com.agendix.dto.response.ServicioResponse;
import com.agendix.entity.Negocio;
import com.agendix.entity.Servicio;
import com.agendix.exception.BusinessRuleException;
import com.agendix.exception.ResourceNotFoundException;
import com.agendix.mapper.ServicioMapper;
import com.agendix.repository.NegocioRepository;
import com.agendix.repository.ServicioRepository;
import com.agendix.security.CurrentUser;
import com.agendix.service.ServicioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ServicioServiceImpl implements ServicioService {
    private final ServicioRepository servicioRepository;
    private final NegocioRepository negocioRepository;
    private final CurrentUser currentUser;

    public ServicioServiceImpl(ServicioRepository servicioRepository, NegocioRepository negocioRepository,
                                CurrentUser currentUser) {
        this.servicioRepository = servicioRepository;
        this.negocioRepository = negocioRepository;
        this.currentUser = currentUser;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicioResponse> listar() {
        return servicioRepository.findAllByNegocioIdOrderByNombreAsc(businessId()).stream()
                .map(ServicioMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ServicioResponse obtener(Long servicioId) { return ServicioMapper.toResponse(findServicio(servicioId)); }

    @Override
    @Transactional
    public ServicioResponse registrar(ServicioRequest request) {
        BigDecimal precio;
        try {
            precio = request.precio().setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new BusinessRuleException("El precio no puede tener mas de dos decimales.");
        }
        Servicio servicio = new Servicio(findNegocio(businessId()), request.nombre().trim(),
                request.duracionMinutos(), precio);
        servicio.setDescripcion(request.descripcion());
        validateDuration(request.duracionMinutos());
        return ServicioMapper.toResponse(servicioRepository.save(servicio));
    }

    @Override
    @Transactional
    public ServicioResponse actualizar(Long servicioId, ServicioRequest request) {
        Servicio servicio = findServicio(servicioId);
        apply(servicio, request);
        return ServicioMapper.toResponse(servicioRepository.save(servicio));
    }

    @Override
    @Transactional
    public ServicioResponse cambiarEstado(Long servicioId, boolean activo) {
        Servicio servicio = findServicio(servicioId);
        servicio.setActivo(activo);
        return ServicioMapper.toResponse(servicioRepository.save(servicio));
    }

    private void apply(Servicio servicio, ServicioRequest request) {
        validateDuration(request.duracionMinutos());
        BigDecimal precio;
        try {
            precio = request.precio().setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new BusinessRuleException("El precio no puede tener mas de dos decimales.");
        }
        servicio.setNombre(request.nombre().trim());
        servicio.setDescripcion(request.descripcion());
        servicio.setDuracionMinutos(request.duracionMinutos());
        servicio.setPrecio(precio);
    }

    private void validateDuration(Integer duration) {
        if (duration > 480) throw new BusinessRuleException("La duracion no puede superar 480 minutos.");
    }

    private Servicio findServicio(Long id) {
        return servicioRepository.findByIdAndNegocioId(id, businessId())
                .orElseThrow(() -> new ResourceNotFoundException("El servicio no existe en el negocio."));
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
