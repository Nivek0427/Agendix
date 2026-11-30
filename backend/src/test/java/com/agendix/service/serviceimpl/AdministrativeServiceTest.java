package com.agendix.service.serviceimpl;

import com.agendix.dto.request.BloqueoEmpleadoRequest;
import com.agendix.dto.request.ClienteRequest;
import com.agendix.dto.request.EmpleadoRequest;
import com.agendix.dto.request.ServicioRequest;
import com.agendix.entity.Cliente;
import com.agendix.entity.Empleado;
import com.agendix.entity.Negocio;
import com.agendix.entity.Servicio;
import com.agendix.entity.Usuario;
import com.agendix.enums.EstadoCita;
import com.agendix.enums.NombreRol;
import com.agendix.exception.BusinessRuleException;
import com.agendix.exception.ConflictException;
import com.agendix.exception.ResourceNotFoundException;
import com.agendix.repository.BloqueoDisponibilidadRepository;
import com.agendix.repository.CitaRepository;
import com.agendix.repository.ClienteRepository;
import com.agendix.repository.EmpleadoRepository;
import com.agendix.repository.EmpleadoServicioRepository;
import com.agendix.repository.HorarioEmpleadoRepository;
import com.agendix.repository.HorarioNegocioRepository;
import com.agendix.repository.DescansoEmpleadoRepository;
import com.agendix.repository.NegocioRepository;
import com.agendix.repository.ServicioRepository;
import com.agendix.repository.UsuarioRepository;
import com.agendix.security.AuthenticatedIdentity;
import com.agendix.security.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdministrativeServiceTest {
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final NegocioRepository negocioRepository = mock(NegocioRepository.class);
    private final Negocio negocio = new Negocio("Negocio de prueba");

    @BeforeEach
    void setUp() {
        when(currentUser.required()).thenReturn(new AuthenticatedIdentity(10L, 20L, 30L, NombreRol.ADMINISTRADOR));
        when(negocioRepository.findById(20L)).thenReturn(Optional.of(negocio));
    }

    @Test
    void registraClienteYNormalizaTelefono() {
        ClienteRepository repository = mock(ClienteRepository.class);
        when(repository.existsByNegocioIdAndTelefono(20L, "3001234567")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ClienteServiceImpl service = new ClienteServiceImpl(repository, negocioRepository, currentUser);
        service.registrar(new ClienteRequest("Laura Demo", "300 123 4567", "LAURA@EXAMPLE.COM"));

        verify(repository).save(argThat(cliente -> "3001234567".equals(cliente.getTelefono())
                && "laura@example.com".equals(cliente.getEmail())
                && cliente.getNegocio() == negocio));
    }

    @Test
    void rechazaTelefonoDuplicadoDentroDelNegocio() {
        ClienteRepository repository = mock(ClienteRepository.class);
        when(repository.existsByNegocioIdAndTelefono(20L, "3001234567")).thenReturn(true);
        ClienteServiceImpl service = new ClienteServiceImpl(repository, negocioRepository, currentUser);

        assertThrows(ConflictException.class, () -> service.registrar(
                new ClienteRequest("Laura Demo", "300 123 4567", null)));
        verify(repository, never()).save(any());
    }

    @Test
    void rechazaServicioConDuracionExcesiva() {
        ServicioRepository repository = mock(ServicioRepository.class);
        ServicioServiceImpl service = new ServicioServiceImpl(repository, negocioRepository, currentUser);

        assertThrows(BusinessRuleException.class, () -> service.registrar(
                new ServicioRequest("Servicio largo", null, 481, new BigDecimal("10.00"))));
        verify(repository, never()).save(any());
    }

    @Test
    void rechazaEmpleadoQueNoExisteEnElNegocio() {
        EmpleadoRepository empleadoRepository = mock(EmpleadoRepository.class);
        when(empleadoRepository.findByIdAndNegocioId(99L, 20L)).thenReturn(Optional.empty());
        EmpleadoServiceImpl service = new EmpleadoServiceImpl(empleadoRepository,
                mock(EmpleadoServicioRepository.class), negocioRepository, mock(UsuarioRepository.class),
                mock(ServicioRepository.class), currentUser);

        assertThrows(ResourceNotFoundException.class, () -> service.obtener(99L));
    }

    @Test
    void rechazaBloqueoQueSeSuperponeConCitaActiva() {
        Empleado empleado = new Empleado(negocio, null, "Empleado Demo");
        EmpleadoRepository empleadoRepository = mock(EmpleadoRepository.class);
        when(empleadoRepository.findByIdAndNegocioId(30L, 20L)).thenReturn(Optional.of(empleado));
        CitaRepository citaRepository = mock(CitaRepository.class);
        when(citaRepository.findSuperposiciones(eq(20L), eq(30L), eq(List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA)),
                any(), any())).thenReturn(List.of(mock(com.agendix.entity.Cita.class)));

        DisponibilidadAdministrativaServiceImpl service = new DisponibilidadAdministrativaServiceImpl(
                mock(HorarioNegocioRepository.class), mock(HorarioEmpleadoRepository.class),
                mock(DescansoEmpleadoRepository.class), mock(BloqueoDisponibilidadRepository.class),
                empleadoRepository, negocioRepository, mock(UsuarioRepository.class), citaRepository, currentUser);

        assertThrows(ConflictException.class, () -> service.registrarBloqueo(30L,
                new BloqueoEmpleadoRequest(OffsetDateTime.parse("2026-12-01T10:00:00-05:00"),
                        OffsetDateTime.parse("2026-12-01T11:00:00-05:00"), "Bloqueo de prueba")));
    }
}
