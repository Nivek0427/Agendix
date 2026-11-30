package com.agendix.service.serviceimpl;

import com.agendix.dto.request.BloqueoEmpleadoRequest;
import com.agendix.dto.request.DescansoEmpleadoRequest;
import com.agendix.dto.request.HorarioEmpleadoRequest;
import com.agendix.dto.request.HorarioNegocioRequest;
import com.agendix.dto.response.BloqueoEmpleadoResponse;
import com.agendix.dto.response.DescansoEmpleadoResponse;
import com.agendix.dto.response.HorarioEmpleadoResponse;
import com.agendix.dto.response.HorarioNegocioResponse;
import com.agendix.entity.BloqueoDisponibilidad;
import com.agendix.entity.DescansoEmpleado;
import com.agendix.entity.Empleado;
import com.agendix.entity.HorarioEmpleado;
import com.agendix.entity.HorarioNegocio;
import com.agendix.entity.Negocio;
import com.agendix.entity.Usuario;
import com.agendix.enums.EstadoCita;
import com.agendix.exception.BusinessRuleException;
import com.agendix.exception.ConflictException;
import com.agendix.exception.ResourceNotFoundException;
import com.agendix.mapper.BloqueoDisponibilidadMapper;
import com.agendix.mapper.DateTimeMapper;
import com.agendix.mapper.DescansoEmpleadoMapper;
import com.agendix.mapper.HorarioEmpleadoMapper;
import com.agendix.mapper.HorarioNegocioMapper;
import com.agendix.repository.BloqueoDisponibilidadRepository;
import com.agendix.repository.CitaRepository;
import com.agendix.repository.DescansoEmpleadoRepository;
import com.agendix.repository.EmpleadoRepository;
import com.agendix.repository.HorarioEmpleadoRepository;
import com.agendix.repository.HorarioNegocioRepository;
import com.agendix.repository.NegocioRepository;
import com.agendix.repository.UsuarioRepository;
import com.agendix.security.AuthenticatedIdentity;
import com.agendix.security.CurrentUser;
import com.agendix.service.DisponibilidadAdministrativaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class DisponibilidadAdministrativaServiceImpl implements DisponibilidadAdministrativaService {
    private static final List<EstadoCita> ACTIVE_STATES = List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA);
    private final HorarioNegocioRepository horarioNegocioRepository;
    private final HorarioEmpleadoRepository horarioEmpleadoRepository;
    private final DescansoEmpleadoRepository descansoEmpleadoRepository;
    private final BloqueoDisponibilidadRepository bloqueoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final NegocioRepository negocioRepository;
    private final UsuarioRepository usuarioRepository;
    private final CitaRepository citaRepository;
    private final CurrentUser currentUser;

    public DisponibilidadAdministrativaServiceImpl(HorarioNegocioRepository horarioNegocioRepository,
                                                   HorarioEmpleadoRepository horarioEmpleadoRepository,
                                                   DescansoEmpleadoRepository descansoEmpleadoRepository,
                                                   BloqueoDisponibilidadRepository bloqueoRepository,
                                                   EmpleadoRepository empleadoRepository,
                                                   NegocioRepository negocioRepository,
                                                   UsuarioRepository usuarioRepository,
                                                   CitaRepository citaRepository,
                                                   CurrentUser currentUser) {
        this.horarioNegocioRepository = horarioNegocioRepository;
        this.horarioEmpleadoRepository = horarioEmpleadoRepository;
        this.descansoEmpleadoRepository = descansoEmpleadoRepository;
        this.bloqueoRepository = bloqueoRepository;
        this.empleadoRepository = empleadoRepository;
        this.negocioRepository = negocioRepository;
        this.usuarioRepository = usuarioRepository;
        this.citaRepository = citaRepository;
        this.currentUser = currentUser;
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioNegocioResponse consultarHorarioNegocio(Long negocioId) {
        verifyBusiness(negocioId);
        return horarioNegocioRepository.findByNegocioIdAndDiaSemana(negocioId, (byte) 1)
                .map(h -> HorarioNegocioMapper.toResponse(h, "Horario configurado."))
                .orElse(new HorarioNegocioResponse(negocioId, null, null, null, "No hay horario configurado."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioNegocioResponse> listarHorariosNegocio(Long negocioId) {
        verifyBusiness(negocioId);
        return horarioNegocioRepository.findAllByNegocioIdOrderByDiaSemanaAsc(negocioId).stream()
                .map(h -> HorarioNegocioMapper.toResponse(h, "Horario configurado.")).toList();
    }

    @Override
    @Transactional
    public HorarioNegocioResponse configurarHorarioNegocio(Long negocioId, HorarioNegocioRequest request) {
        verifyBusiness(negocioId);
        Byte dia = dayNumber(request.diaSemana());
        LocalTime inicio = parseTime(request.horaInicio());
        LocalTime fin = parseTime(request.horaFin());
        HorarioNegocio horario = horarioNegocioRepository.findByNegocioIdAndDiaSemana(negocioId, dia)
                .orElseGet(() -> new HorarioNegocio(findNegocio(negocioId), dia, inicio, fin));
        horario.setHoraInicio(inicio);
        horario.setHoraFin(fin);
        return HorarioNegocioMapper.toResponse(horarioNegocioRepository.save(horario), "Horario actualizado correctamente.");
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioEmpleadoResponse> listarHorariosEmpleado(Long empleadoId) {
        findEmpleado(empleadoId);
        return horarioEmpleadoRepository.findAllByEmpleadoIdOrderByDiaSemanaAsc(empleadoId).stream()
                .map(HorarioEmpleadoMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public HorarioEmpleadoResponse configurarHorarioEmpleado(Long empleadoId, HorarioEmpleadoRequest request) {
        Empleado empleado = findEmpleado(empleadoId);
        LocalTime inicio = parseTime(request.horaInicio());
        LocalTime fin = parseTime(request.horaFin());
        HorarioEmpleado horario = horarioEmpleadoRepository.findByEmpleadoIdAndDiaSemana(empleadoId, request.diaSemana())
                .orElseGet(() -> new HorarioEmpleado(empleado, request.diaSemana(), inicio, fin));
        horario.setHoraInicio(inicio);
        horario.setHoraFin(fin);
        return HorarioEmpleadoMapper.toResponse(horarioEmpleadoRepository.save(horario));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DescansoEmpleadoResponse> listarDescansos(Long horarioEmpleadoId) {
        HorarioEmpleado horario = findHorario(horarioEmpleadoId);
        return descansoEmpleadoRepository.findAllByHorarioEmpleadoIdOrderByHoraInicioAsc(horario.getId()).stream()
                .map(DescansoEmpleadoMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public DescansoEmpleadoResponse registrarDescanso(Long horarioEmpleadoId, DescansoEmpleadoRequest request) {
        HorarioEmpleado horario = findHorario(horarioEmpleadoId);
        LocalTime inicio = parseTime(request.horaInicio());
        LocalTime fin = parseTime(request.horaFin());
        if (inicio.isBefore(horario.getHoraInicio()) || fin.isAfter(horario.getHoraFin())) {
            throw new BusinessRuleException("El descanso debe estar dentro de la jornada del empleado.");
        }
        boolean overlap = descansoEmpleadoRepository.findAllByHorarioEmpleadoIdOrderByHoraInicioAsc(horarioEmpleadoId)
                .stream().anyMatch(d -> d.getHoraInicio().isBefore(fin) && d.getHoraFin().isAfter(inicio));
        if (overlap) throw new ConflictException("El descanso se superpone con otro descanso.");
        return DescansoEmpleadoMapper.toResponse(descansoEmpleadoRepository.save(new DescansoEmpleado(horario, inicio, fin)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloqueoEmpleadoResponse> listarBloqueos(Long empleadoId) {
        findEmpleado(empleadoId);
        return bloqueoRepository.findAllByEmpleadoIdAndEmpleadoNegocioIdOrderByInicioAsc(empleadoId, businessId())
                .stream().map(b -> BloqueoDisponibilidadMapper.toResponse(b, "Bloqueo registrado.")).toList();
    }

    @Override
    @Transactional
    public BloqueoEmpleadoResponse registrarBloqueo(Long empleadoId, BloqueoEmpleadoRequest request) {
        Empleado empleado = findEmpleado(empleadoId);
        LocalDateTime inicio = DateTimeMapper.toLocal(request.fechaInicio());
        LocalDateTime fin = DateTimeMapper.toLocal(request.fechaFin());
        if (!bloqueoRepository.findAllByEmpleadoIdAndEmpleadoNegocioIdAndInicioLessThanAndFinGreaterThan(
                empleadoId, businessId(), fin, inicio).isEmpty()) {
            throw new ConflictException("El bloqueo se superpone con otro bloqueo existente.");
        }
        List<?> citas = citaRepository.findSuperposiciones( businessId(), empleadoId, ACTIVE_STATES, inicio, fin);
        if (!citas.isEmpty()) throw new ConflictException("El bloqueo se superpone con una cita activa.");
        AuthenticatedIdentity identity = currentUser.required();
        Usuario creador = usuarioRepository.findByIdAndNegocioId(identity.usuarioId(), businessId())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario autenticado no existe en el negocio."));
        BloqueoDisponibilidad bloqueo = new BloqueoDisponibilidad(empleado, creador, inicio, fin, request.motivo().trim());
        return BloqueoDisponibilidadMapper.toResponse(bloqueoRepository.save(bloqueo), "Bloqueo registrado correctamente.");
    }

    private HorarioEmpleado findHorario(Long id) {
        return horarioEmpleadoRepository.findByIdAndEmpleadoNegocioId(id, businessId())
                .orElseThrow(() -> new ResourceNotFoundException("El horario del empleado no existe en el negocio."));
    }

    private Empleado findEmpleado(Long id) {
        return empleadoRepository.findByIdAndNegocioId(id, businessId())
                .orElseThrow(() -> new ResourceNotFoundException("El empleado no existe en el negocio."));
    }

    private Negocio findNegocio(Long id) {
        return negocioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El negocio no existe."));
    }

    private void verifyBusiness(Long id) {
        if (!businessId().equals(id)) throw new ResourceNotFoundException("El negocio no pertenece al usuario autenticado.");
    }

    private Long businessId() {
        Long id = currentUser.required().negocioId();
        if (id == null) throw new ResourceNotFoundException("El usuario no tiene un negocio asociado.");
        return id;
    }

    private LocalTime parseTime(String value) { return LocalTime.parse(value); }

    private Byte dayNumber(String day) {
        return switch (day) {
            case "LUNES" -> 1; case "MARTES" -> 2; case "MIERCOLES" -> 3;
            case "JUEVES" -> 4; case "VIERNES" -> 5; case "SABADO" -> 6; case "DOMINGO" -> 7;
            default -> throw new BusinessRuleException("El dia de la semana no es valido.");
        };
    }
}
