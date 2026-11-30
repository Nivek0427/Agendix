package com.agendix.service.serviceimpl;

import com.agendix.dto.request.ClienteRequest;
import com.agendix.dto.request.CrearCitaRequest;
import com.agendix.dto.request.DisponibilidadRequest;
import com.agendix.dto.request.ReprogramarCitaRequest;
import com.agendix.dto.response.CitaResponse;
import com.agendix.dto.response.DisponibilidadResponse;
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
import com.agendix.enums.NombreRol;
import com.agendix.exception.BusinessRuleException;
import com.agendix.exception.ConflictException;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CitaServiceTest {
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final CitaRepository citaRepository = mock(CitaRepository.class);
    private final ClienteRepository clienteRepository = mock(ClienteRepository.class);
    private final EmpleadoRepository empleadoRepository = mock(EmpleadoRepository.class);
    private final ServicioRepository servicioRepository = mock(ServicioRepository.class);
    private final EmpleadoServicioRepository empleadoServicioRepository = mock(EmpleadoServicioRepository.class);
    private final HorarioNegocioRepository horarioNegocioRepository = mock(HorarioNegocioRepository.class);
    private final HorarioEmpleadoRepository horarioEmpleadoRepository = mock(HorarioEmpleadoRepository.class);
    private final DescansoEmpleadoRepository descansoRepository = mock(DescansoEmpleadoRepository.class);
    private final BloqueoDisponibilidadRepository bloqueoRepository = mock(BloqueoDisponibilidadRepository.class);
    private final HistorialCitaRepository historialRepository = mock(HistorialCitaRepository.class);
    private final NegocioRepository negocioRepository = mock(NegocioRepository.class);
    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final CitaServiceImpl service = new CitaServiceImpl(citaRepository, clienteRepository,
            empleadoRepository, servicioRepository, empleadoServicioRepository, horarioNegocioRepository,
            horarioEmpleadoRepository, descansoRepository, bloqueoRepository, historialRepository,
            negocioRepository, usuarioRepository, currentUser);
    private final LocalDate date = LocalDate.now(ZoneId.of("America/Bogota")).plusDays(1);
    private final Negocio business = mock(Negocio.class);
    private final Empleado employee = mock(Empleado.class);
    private final Servicio haircut = mock(Servicio.class);
    private final HorarioNegocio businessSchedule = mock(HorarioNegocio.class);
    private final HorarioEmpleado employeeSchedule = mock(HorarioEmpleado.class);

    @BeforeEach
    void setUp() {
        when(currentUser.required()).thenReturn(new AuthenticatedIdentity(10L, 20L, 30L, NombreRol.ADMINISTRADOR));
        when(business.getId()).thenReturn(20L);
        when(employee.getId()).thenReturn(30L);
        when(employee.getActivo()).thenReturn(true);
        when(haircut.getId()).thenReturn(40L);
        when(haircut.getActivo()).thenReturn(true);
        when(haircut.getDuracionMinutos()).thenReturn(60);
        when(haircut.getPrecio()).thenReturn(new BigDecimal("25000.00"));
        when(businessSchedule.getHoraInicio()).thenReturn(java.time.LocalTime.of(8, 0));
        when(businessSchedule.getHoraFin()).thenReturn(java.time.LocalTime.of(18, 0));
        when(employeeSchedule.getId()).thenReturn(50L);
        when(employeeSchedule.getHoraInicio()).thenReturn(java.time.LocalTime.of(9, 0));
        when(employeeSchedule.getHoraFin()).thenReturn(java.time.LocalTime.of(17, 0));
        when(negocioRepository.findById(20L)).thenReturn(Optional.of(business));
        when(servicioRepository.findByIdAndNegocioId(40L, 20L)).thenReturn(Optional.of(haircut));
        when(empleadoRepository.findByIdAndNegocioId(30L, 20L)).thenReturn(Optional.of(employee));
        when(empleadoRepository.findByIdAndNegocioIdForUpdate(30L, 20L)).thenReturn(Optional.of(employee));
        when(empleadoServicioRepository.existsByIdEmpleadoIdAndIdServicioId(30L, 40L)).thenReturn(true);
        when(horarioNegocioRepository.findByNegocioIdAndDiaSemana(eq(20L), any())).thenReturn(Optional.of(businessSchedule));
        when(horarioEmpleadoRepository.findByEmpleadoIdAndDiaSemana(eq(30L), any())).thenReturn(Optional.of(employeeSchedule));
        when(descansoRepository.findAllByHorarioEmpleadoIdOrderByHoraInicioAsc(50L)).thenReturn(List.of());
        when(bloqueoRepository.findAllByEmpleadoIdAndEmpleadoNegocioIdAndInicioLessThanAndFinGreaterThan(
                eq(30L), eq(20L), any(), any())).thenReturn(List.of());
        when(citaRepository.findSuperposiciones(eq(20L), eq(30L), anyCollection(), any(), any())).thenReturn(List.of());
    }

    @Test
    void consultaDisponibilidadEntregaComoMaximoTresRecomendaciones() {
        DisponibilidadResponse response = service.consultarDisponibilidad(new DisponibilidadRequest(40L, 30L, date));

        assertFalse(response.franjas().isEmpty());
        assertEquals(3, response.franjas().size());
        assertEquals("DISPONIBLE", response.franjas().get(0).estado());
    }

    @Test
    void rechazaCitaSuperpuesta() {
        when(citaRepository.findSuperposiciones(eq(20L), eq(30L), anyCollection(), any(), any()))
                .thenReturn(List.of(mock(Cita.class)));

        assertThrows(ConflictException.class, () -> service.registrar(requestAt(10, 0)));
        verify(citaRepository, never()).save(any());
    }

    @Test
    void rechazaCitaFueraDeLaJornada() {
        assertThrows(BusinessRuleException.class, () -> service.registrar(requestAt(16, 30)));
        verify(citaRepository, never()).save(any());
    }

    @Test
    void rechazaCitaDuranteUnDescanso() {
        DescansoEmpleado breakTime = mock(DescansoEmpleado.class);
        when(breakTime.getHoraInicio()).thenReturn(java.time.LocalTime.of(10, 0));
        when(breakTime.getHoraFin()).thenReturn(java.time.LocalTime.of(11, 0));
        when(descansoRepository.findAllByHorarioEmpleadoIdOrderByHoraInicioAsc(50L)).thenReturn(List.of(breakTime));

        assertThrows(ConflictException.class, () -> service.registrar(requestAt(10, 0)));
        verify(citaRepository, never()).save(any());
    }

    @Test
    void rechazaCitaDuranteUnBloqueo() {
        when(bloqueoRepository.findAllByEmpleadoIdAndEmpleadoNegocioIdAndInicioLessThanAndFinGreaterThan(
                eq(30L), eq(20L), any(), any())).thenReturn(List.of(mock(BloqueoDisponibilidad.class)));

        assertThrows(ConflictException.class, () -> service.registrar(requestAt(10, 0)));
        verify(citaRepository, never()).save(any());
    }

    @Test
    void registraCitaEHistorialEnLaMismaOperacionDeServicio() throws Exception {
        Usuario user = mock(Usuario.class);
        when(user.getId()).thenReturn(10L);
        when(usuarioRepository.findByIdAndNegocioId(10L, 20L)).thenReturn(Optional.of(user));
        when(clienteRepository.findByNegocioIdAndTelefono(20L, "3001234567")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocation -> {
            Cita saved = invocation.getArgument(0);
            setId(saved, 100L);
            return saved;
        });

        CitaResponse response = service.registrar(requestAt(10, 0));

        assertEquals(100L, response.id());
        assertEquals("AGX-00000100", response.codigo());
        verify(historialRepository).save(any(HistorialCita.class));
    }

    @Test
    void reprogramacionEnConflictoNoModificaLaCitaOriginal() {
        Cita appointment = mock(Cita.class);
        when(appointment.getId()).thenReturn(100L);
        when(appointment.getEstado()).thenReturn(EstadoCita.PENDIENTE);
        when(appointment.getEmpleado()).thenReturn(employee);
        when(appointment.getServicio()).thenReturn(haircut);
        when(appointment.getInicio()).thenReturn(date.atTime(10, 0));
        when(appointment.getFin()).thenReturn(date.atTime(11, 0));
        when(citaRepository.findByIdAndNegocioId(100L, 20L)).thenReturn(Optional.of(appointment));
        when(citaRepository.findSuperposicionesExcluyendoCita(eq(100L), eq(20L), eq(30L), anyCollection(), any(), any()))
                .thenReturn(List.of(mock(Cita.class)));

        assertThrows(ConflictException.class, () -> service.reprogramar(100L,
                new ReprogramarCitaRequest(date.atTime(12, 0).atOffset(java.time.ZoneOffset.of("-05:00")))));
        verify(citaRepository, never()).save(any());
    }

    @Test
    void cancelacionMenosDeDosHorasEsRechazada() {
        Cita appointment = mock(Cita.class);
        when(appointment.getId()).thenReturn(100L);
        when(appointment.getEstado()).thenReturn(EstadoCita.CONFIRMADA);
        when(appointment.getEmpleado()).thenReturn(employee);
        when(appointment.getInicio()).thenReturn(LocalDateTime.now(ZoneId.of("America/Bogota")).plusMinutes(30));
        when(citaRepository.findByIdAndNegocioId(100L, 20L)).thenReturn(Optional.of(appointment));

        assertThrows(BusinessRuleException.class, () -> service.cancelar(100L));
        verify(citaRepository, never()).save(any());
    }

    private CrearCitaRequest requestAt(int hour, int minute) {
        OffsetDateTime start = date.atTime(hour, minute).atZone(ZoneId.of("America/Bogota")).toOffsetDateTime();
        return new CrearCitaRequest(40L, 30L, start,
                new ClienteRequest("Cliente Demo", "300 123 4567", "cliente@example.com"));
    }

    private static void setId(Cita cita, Long id) throws Exception {
        Field field = Cita.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(cita, id);
    }
}
