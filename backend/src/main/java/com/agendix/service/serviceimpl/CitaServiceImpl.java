package com.agendix.service.serviceimpl;

import com.agendix.dto.request.ClienteRequest;
import com.agendix.dto.request.CrearCitaRequest;
import com.agendix.dto.request.DisponibilidadRequest;
import com.agendix.dto.request.ReprogramarCitaRequest;
import com.agendix.dto.response.CancelacionResponse;
import com.agendix.dto.response.CitaResponse;
import com.agendix.dto.response.DisponibilidadResponse;
import com.agendix.dto.response.FranjaDisponibilidadResponse;
import com.agendix.dto.response.HistorialCitaResponse;
import com.agendix.entity.BloqueoDisponibilidad;
import com.agendix.entity.Cliente;
import com.agendix.entity.Cita;
import com.agendix.entity.DescansoEmpleado;
import com.agendix.entity.Empleado;
import com.agendix.entity.HistorialCita;
import com.agendix.entity.HorarioEmpleado;
import com.agendix.entity.HorarioNegocio;
import com.agendix.entity.Negocio;
import com.agendix.entity.Servicio;
import com.agendix.entity.Usuario;
import com.agendix.enums.EstadoCita;
import com.agendix.enums.TipoEventoCita;
import com.agendix.exception.BusinessRuleException;
import com.agendix.exception.ConflictException;
import com.agendix.exception.ResourceNotFoundException;
import com.agendix.mapper.CitaMapper;
import com.agendix.mapper.DateTimeMapper;
import com.agendix.mapper.HistorialCitaMapper;
import com.agendix.repository.BloqueoDisponibilidadRepository;
import com.agendix.repository.CitaRepository;
import com.agendix.repository.ClienteRepository;
import com.agendix.repository.DescansoEmpleadoRepository;
import com.agendix.repository.EmpleadoRepository;
import com.agendix.repository.EmpleadoServicioRepository;
import com.agendix.repository.HistorialCitaRepository;
import com.agendix.repository.HorarioEmpleadoRepository;
import com.agendix.repository.HorarioNegocioRepository;
import com.agendix.repository.NegocioRepository;
import com.agendix.repository.ServicioRepository;
import com.agendix.repository.UsuarioRepository;
import com.agendix.security.AuthenticatedIdentity;
import com.agendix.security.CurrentUser;
import com.agendix.service.CitaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class CitaServiceImpl implements CitaService {
    private static final List<EstadoCita> ACTIVE_STATES = List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA);
    private static final int SLOT_MINUTES = 30;
    private static final int MAX_RECOMMENDATIONS = 3;

    private final CitaRepository citaRepository;
    private final ClienteRepository clienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final ServicioRepository servicioRepository;
    private final EmpleadoServicioRepository empleadoServicioRepository;
    private final HorarioNegocioRepository horarioNegocioRepository;
    private final HorarioEmpleadoRepository horarioEmpleadoRepository;
    private final DescansoEmpleadoRepository descansoEmpleadoRepository;
    private final BloqueoDisponibilidadRepository bloqueoRepository;
    private final HistorialCitaRepository historialRepository;
    private final NegocioRepository negocioRepository;
    private final UsuarioRepository usuarioRepository;
    private final CurrentUser currentUser;

    public CitaServiceImpl(CitaRepository citaRepository, ClienteRepository clienteRepository,
                           EmpleadoRepository empleadoRepository, ServicioRepository servicioRepository,
                           EmpleadoServicioRepository empleadoServicioRepository,
                           HorarioNegocioRepository horarioNegocioRepository,
                           HorarioEmpleadoRepository horarioEmpleadoRepository,
                           DescansoEmpleadoRepository descansoEmpleadoRepository,
                           BloqueoDisponibilidadRepository bloqueoRepository,
                           HistorialCitaRepository historialRepository,
                           NegocioRepository negocioRepository, UsuarioRepository usuarioRepository,
                           CurrentUser currentUser) {
        this.citaRepository = citaRepository;
        this.clienteRepository = clienteRepository;
        this.empleadoRepository = empleadoRepository;
        this.servicioRepository = servicioRepository;
        this.empleadoServicioRepository = empleadoServicioRepository;
        this.horarioNegocioRepository = horarioNegocioRepository;
        this.horarioEmpleadoRepository = horarioEmpleadoRepository;
        this.descansoEmpleadoRepository = descansoEmpleadoRepository;
        this.bloqueoRepository = bloqueoRepository;
        this.historialRepository = historialRepository;
        this.negocioRepository = negocioRepository;
        this.usuarioRepository = usuarioRepository;
        this.currentUser = currentUser;
    }

    @Override
    @Transactional(readOnly = true)
    public DisponibilidadResponse consultarDisponibilidad(DisponibilidadRequest request) {
        Long negocioId = businessId();
        Servicio servicio = activeService(request.servicioId(), negocioId);
        Empleado empleado = activeEmployee(request.empleadoId(), negocioId);
        validateAssignment(empleado.getId(), servicio.getId());
        LocalDateTime now = now();
        LocalDateTime dayStart = request.fecha().atStartOfDay();
        LocalDateTime dayEnd = request.fecha().plusDays(1).atStartOfDay();
        Schedule schedule = schedule(negocioId, empleado.getId(), request.fecha());
        if (schedule == null) {
            return new DisponibilidadResponse(request.fecha(), servicio.getId(), empleado.getId(),
                    servicio.getDuracionMinutos(), List.of());
        }

        List<FranjaDisponibilidadResponse> recommendations = new java.util.ArrayList<>();
        LocalDateTime cursor = request.fecha().atTime(schedule.start());
        LocalDateTime limit = request.fecha().atTime(schedule.end());
        while (!cursor.plusMinutes(servicio.getDuracionMinutos()).isAfter(limit)
                && recommendations.size() < MAX_RECOMMENDATIONS) {
            LocalDateTime fin = cursor.plusMinutes(servicio.getDuracionMinutos());
            if (!cursor.isBefore(now) && isAvailable(negocioId, empleado.getId(), cursor, fin,
                    schedule.breaks())) {
                recommendations.add(new FranjaDisponibilidadResponse(cursor.toLocalTime().toString(),
                        fin.toLocalTime().toString(), "DISPONIBLE"));
            }
            cursor = cursor.plusMinutes(SLOT_MINUTES);
        }
        return new DisponibilidadResponse(request.fecha(), servicio.getId(), empleado.getId(),
                servicio.getDuracionMinutos(), recommendations);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CitaResponse registrar(CrearCitaRequest request) {
        Long negocioId = businessId();
        Servicio servicio = activeService(request.servicioId(), negocioId);
        Empleado empleado = lockEmployee(request.empleadoId(), negocioId);
        validateAssignment(empleado.getId(), servicio.getId());
        LocalDateTime inicio = DateTimeMapper.toLocal(request.fechaHoraInicio());
        LocalDateTime fin = validateAvailability(negocioId, empleado, servicio, inicio, null);
        Cliente cliente = findOrCreateClient(negocioId, request.cliente());
        Negocio negocio = negocioRepository.findById(negocioId)
                .orElseThrow(() -> new ResourceNotFoundException("El negocio autenticado no existe."));
        Usuario usuario = currentUsuario(negocioId);
        Cita cita = new Cita(negocio, cliente, empleado, servicio, usuario, inicio, fin,
                servicio.getPrecio(), servicio.getDuracionMinutos());
        cita = citaRepository.save(cita);
        historialRepository.save(new HistorialCita(cita, usuario, TipoEventoCita.CREACION, null,
                EstadoCita.PENDIENTE, null, null, inicio, fin, "Cita creada."));
        return CitaMapper.toResponse(cita, code(cita));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> listar(LocalDate fecha, Long empleadoId, EstadoCita estado) {
        Long negocioId = businessId();
        LocalDateTime desde = fecha.atStartOfDay();
        LocalDateTime hasta = fecha.plusDays(1).atStartOfDay();
        if (empleadoId != null) {
            activeEmployee(empleadoId, negocioId);
        }
        return citaRepository.findAllByNegocioIdAndInicioBetweenOrderByInicioAsc(negocioId, desde, hasta).stream()
                .filter(cita -> empleadoId == null || empleadoId.equals(cita.getEmpleado().getId()))
                .filter(cita -> estado == null || estado == cita.getEstado())
                .map(cita -> CitaMapper.toResponse(cita, code(cita))).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtener(Long citaId) {
        Cita cita = findCita(citaId);
        return CitaMapper.toResponse(cita, code(cita));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CitaResponse reprogramar(Long citaId, ReprogramarCitaRequest request) {
        Cita cita = findCita(citaId);
        requireActive(cita);
        Long negocioId = businessId();
        Empleado empleado = lockEmployee(cita.getEmpleado().getId(), negocioId);
        LocalDateTime nuevoInicio = DateTimeMapper.toLocal(request.nuevaFechaHoraInicio());
        LocalDateTime antiguoInicio = cita.getInicio();
        LocalDateTime antiguoFin = cita.getFin();
        LocalDateTime nuevoFin = validateAvailability(negocioId, empleado, cita.getServicio(), nuevoInicio, cita.getId());
        Usuario usuario = currentUsuario(negocioId);
        cita.setInicio(nuevoInicio);
        cita.setFin(nuevoFin);
        citaRepository.save(cita);
        historialRepository.save(new HistorialCita(cita, usuario, TipoEventoCita.REPROGRAMACION,
                cita.getEstado(), cita.getEstado(), antiguoInicio, antiguoFin, nuevoInicio, nuevoFin,
                "Cita reprogramada."));
        return CitaMapper.toResponse(cita, code(cita));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CancelacionResponse cancelar(Long citaId) {
        Cita cita = findCita(citaId);
        requireActive(cita);
        Long negocioId = businessId();
        lockEmployee(cita.getEmpleado().getId(), negocioId);
        if (Duration.between(now(), cita.getInicio()).compareTo(Duration.ofHours(2)) < 0) {
            throw new BusinessRuleException("La cita solo puede cancelarse con al menos dos horas de anticipacion.");
        }
        EstadoCita anterior = cita.getEstado();
        LocalDateTime inicio = cita.getInicio();
        LocalDateTime fin = cita.getFin();
        Usuario usuario = currentUsuario(negocioId);
        cita.setEstado(EstadoCita.CANCELADA);
        citaRepository.save(cita);
        historialRepository.save(new HistorialCita(cita, usuario, TipoEventoCita.CANCELACION, anterior,
                EstadoCita.CANCELADA, inicio, fin, inicio, fin, "Cita cancelada."));
        return new CancelacionResponse(cita.getId(), code(cita), EstadoCita.CANCELADA,
                "La cita fue cancelada correctamente.");
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistorialCitaResponse> historial(Long citaId) {
        Cita cita = findCita(citaId);
        return historialRepository.findAllByCitaIdOrderByCreatedAtDesc(cita.getId()).stream()
                .map(HistorialCitaMapper::toResponse).toList();
    }

    private LocalDateTime validateAvailability(Long negocioId, Empleado empleado, Servicio servicio,
                                               LocalDateTime inicio, Long excludedCitaId) {
        if (inicio == null || inicio.isBefore(now())) {
            throw new BusinessRuleException("La fecha y hora de la cita deben ser futuras.");
        }
        LocalDate date = inicio.toLocalDate();
        Schedule schedule = schedule(negocioId, empleado.getId(), date);
        if (schedule == null) {
            throw new BusinessRuleException("No existe disponibilidad configurada para ese dia.");
        }
        LocalDateTime fin = inicio.plusMinutes(servicio.getDuracionMinutos());
        if (inicio.toLocalTime().isBefore(schedule.start())
                || fin.toLocalTime().isAfter(schedule.end())) {
            throw new BusinessRuleException("La cita excede la jornada disponible del empleado.");
        }
        if (schedule.breaks().stream().anyMatch(b -> overlapsTime(b.getHoraInicio(), b.getHoraFin(), inicio.toLocalTime(), fin.toLocalTime()))) {
            throw new ConflictException("La cita coincide con un descanso del empleado.");
        }
        if (!bloqueoRepository.findAllByEmpleadoIdAndEmpleadoNegocioIdAndInicioLessThanAndFinGreaterThan(
                empleado.getId(), negocioId, fin, inicio).isEmpty()) {
            throw new ConflictException("La cita coincide con un bloqueo de disponibilidad.");
        }
        List<Cita> overlaps = excludedCitaId == null
                ? citaRepository.findSuperposiciones(negocioId, empleado.getId(), ACTIVE_STATES, inicio, fin)
                : citaRepository.findSuperposicionesExcluyendoCita(excludedCitaId, negocioId, empleado.getId(), ACTIVE_STATES, inicio, fin);
        if (!overlaps.isEmpty()) {
            throw new ConflictException("La cita se superpone con otra cita activa.");
        }
        return fin;
    }

    private boolean isAvailable(Long negocioId, Long empleadoId, LocalDateTime inicio, LocalDateTime fin,
                                List<DescansoEmpleado> breaks) {
        if (breaks.stream().anyMatch(b -> overlapsTime(b.getHoraInicio(), b.getHoraFin(), inicio.toLocalTime(), fin.toLocalTime()))) {
            return false;
        }
        if (!bloqueoRepository.findAllByEmpleadoIdAndEmpleadoNegocioIdAndInicioLessThanAndFinGreaterThan(
                empleadoId, negocioId, fin, inicio).isEmpty()) {
            return false;
        }
        return citaRepository.findSuperposiciones(negocioId, empleadoId, ACTIVE_STATES, inicio, fin).isEmpty();
    }

    private Schedule schedule(Long negocioId, Long empleadoId, LocalDate date) {
        Byte day = (byte) date.getDayOfWeek().getValue();
        Optional<HorarioNegocio> businessSchedule = horarioNegocioRepository.findByNegocioIdAndDiaSemana(negocioId, day);
        Optional<HorarioEmpleado> employeeSchedule = horarioEmpleadoRepository.findByEmpleadoIdAndDiaSemana(empleadoId, day);
        if (businessSchedule.isEmpty() || employeeSchedule.isEmpty()) return null;
        HorarioNegocio business = businessSchedule.get();
        HorarioEmpleado employee = employeeSchedule.get();
        LocalTime start = employee.getHoraInicio().isAfter(business.getHoraInicio())
                ? employee.getHoraInicio() : business.getHoraInicio();
        LocalTime end = employee.getHoraFin().isBefore(business.getHoraFin())
                ? employee.getHoraFin() : business.getHoraFin();
        if (!start.isBefore(end)) return null;
        return new Schedule(start, end,
                descansoEmpleadoRepository.findAllByHorarioEmpleadoIdOrderByHoraInicioAsc(employee.getId()));
    }

    private boolean overlapsTime(LocalTime existingStart, LocalTime existingEnd, LocalTime requestedStart, LocalTime requestedEnd) {
        return existingStart.isBefore(requestedEnd) && existingEnd.isAfter(requestedStart);
    }

    private Cliente findOrCreateClient(Long negocioId, ClienteRequest request) {
        String phone = digits(request.telefono());
        Cliente client = clienteRepository.findByNegocioIdAndTelefono(negocioId, phone).orElse(null);
        if (client != null) {
            client.setNombre(request.nombre().trim());
            client.setEmail(request.email() == null || request.email().isBlank() ? null : request.email().trim().toLowerCase());
            return clienteRepository.save(client);
        }
        Negocio business = negocioRepository.findById(negocioId)
                .orElseThrow(() -> new ResourceNotFoundException("El negocio autenticado no existe."));
        return clienteRepository.save(new Cliente(business, request.nombre().trim(), phone,
                request.email() == null || request.email().isBlank() ? null : request.email().trim().toLowerCase()));
    }

    private Servicio activeService(Long id, Long negocioId) {
        Servicio service = servicioRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new ResourceNotFoundException("El servicio no existe en el negocio."));
        if (!Boolean.TRUE.equals(service.getActivo())) throw new BusinessRuleException("El servicio no esta activo.");
        if (service.getDuracionMinutos() == null || service.getDuracionMinutos() <= 0 || service.getPrecio() == null) {
            throw new BusinessRuleException("El servicio no tiene una duracion y precio validos.");
        }
        return service;
    }

    private Empleado activeEmployee(Long id, Long negocioId) {
        Empleado employee = empleadoRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new ResourceNotFoundException("El empleado no existe en el negocio."));
        if (!Boolean.TRUE.equals(employee.getActivo())) throw new BusinessRuleException("El empleado no esta activo.");
        return employee;
    }

    private Empleado lockEmployee(Long id, Long negocioId) {
        Empleado employee = empleadoRepository.findByIdAndNegocioIdForUpdate(id, negocioId)
                .orElseThrow(() -> new ResourceNotFoundException("El empleado no existe en el negocio."));
        if (!Boolean.TRUE.equals(employee.getActivo())) throw new BusinessRuleException("El empleado no esta activo.");
        return employee;
    }

    private void validateAssignment(Long employeeId, Long serviceId) {
        if (!empleadoServicioRepository.existsByIdEmpleadoIdAndIdServicioId(employeeId, serviceId)) {
            throw new BusinessRuleException("El empleado no esta autorizado para realizar el servicio.");
        }
    }

    private Cita findCita(Long id) {
        Cita cita = citaRepository.findByIdAndNegocioId(id, businessId())
                .orElseThrow(() -> new ResourceNotFoundException("La cita no existe en el negocio."));
        return cita;
    }

    private void requireActive(Cita cita) {
        if (!ACTIVE_STATES.contains(cita.getEstado())) {
            throw new BusinessRuleException("La cita no permite esta operacion en su estado actual.");
        }
    }

    private Usuario currentUsuario(Long negocioId) {
        AuthenticatedIdentity identity = currentUser.required();
        return usuarioRepository.findByIdAndNegocioId(identity.usuarioId(), negocioId)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario autenticado no existe en el negocio."));
    }

    private Long businessId() {
        Long id = currentUser.required().negocioId();
        if (id == null) throw new ResourceNotFoundException("El usuario no tiene un negocio asociado.");
        return id;
    }

    private LocalDateTime now() {
        return LocalDateTime.now(DateTimeMapper.OPERATIVE_ZONE).withNano(0);
    }

    private String code(Cita cita) {
        return String.format("AGX-%08d", cita.getId());
    }

    private String digits(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    private record Schedule(LocalTime start, LocalTime end, List<DescansoEmpleado> breaks) {
    }
}
