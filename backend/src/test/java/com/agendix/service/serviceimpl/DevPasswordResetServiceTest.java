package com.agendix.service.serviceimpl;

import com.agendix.entity.Negocio;
import com.agendix.entity.Rol;
import com.agendix.entity.Usuario;
import com.agendix.enums.NombreRol;
import com.agendix.exception.DevSeedConflictException;
import com.agendix.repository.UsuarioRepository;
import com.agendix.service.DevPasswordResetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DevPasswordResetServiceTest {

    private UsuarioRepository usuarioRepository;
    private PasswordEncoder passwordEncoder;
    private DevPasswordResetServiceImpl service;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        passwordEncoder = new BCryptPasswordEncoder(12);
        service = new DevPasswordResetServiceImpl(usuarioRepository, passwordEncoder);
    }

    @Test
    void actualizaSoloLosDosHashesEsperadosConBCrypt() {
        Negocio negocio = new Negocio("Barberia Distrito 21");
        Rol adminRol = new Rol(NombreRol.ADMINISTRADOR);
        Rol empleadoRol = new Rol(NombreRol.EMPLEADO);
        Usuario administrador = new Usuario(negocio, adminRol, "Administrador Demo",
                "admin@agendix.local", "old-admin");
        Usuario empleado = new Usuario(negocio, empleadoRol, "Empleado Demo",
                "empleado@agendix.local", "old-employee");

        when(usuarioRepository.findByIdAndEmailAndNegocio(1L, "admin@agendix.local", 1L))
                .thenReturn(Optional.of(administrador));
        when(usuarioRepository.findByIdAndEmailAndNegocio(2L, "empleado@agendix.local", 1L))
                .thenReturn(Optional.of(empleado));
        when(usuarioRepository.updatePasswordHashAndUpdatedAt(any(), any(), any(), any(), any()))
                .thenReturn(1);

        service.reset(new DevPasswordResetService.ResetCommand(
                1L, 1L, "admin@agendix.local", "AdminReset-2026!",
                2L, "empleado@agendix.local", "EmployeeReset-2026!"));

        ArgumentCaptor<String> hashes = ArgumentCaptor.forClass(String.class);
        verify(usuarioRepository, org.mockito.Mockito.times(2))
                .updatePasswordHashAndUpdatedAt(any(), any(), any(), hashes.capture(), any(LocalDateTime.class));
        assertTrue(passwordEncoder.matches("AdminReset-2026!", hashes.getAllValues().get(0)));
        assertTrue(passwordEncoder.matches("EmployeeReset-2026!", hashes.getAllValues().get(1)));
        assertEquals(0, hashes.getAllValues().stream().filter(hash -> hash.contains("Reset-2026"))
                .count());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void rechazaUsuariosQueNoCoincidenConLaIdentificacionEsperada() {
        when(usuarioRepository.findByIdAndEmailAndNegocio(1L, "admin@agendix.local", 1L))
                .thenReturn(Optional.empty());

        assertThrows(DevSeedConflictException.class, () -> service.reset(new DevPasswordResetService.ResetCommand(
                1L, 1L, "admin@agendix.local", "AdminReset-2026!",
                2L, "empleado@agendix.local", "EmployeeReset-2026!")));

        verify(usuarioRepository, never()).updatePasswordHashAndUpdatedAt(any(), any(), any(), any(), any());
    }

    @Test
    void rechazaContrasenasInvalidasOSimilares() {
        assertThrows(DevSeedConflictException.class, () -> service.reset(new DevPasswordResetService.ResetCommand(
                1L, 1L, "admin@agendix.local", "weak",
                2L, "empleado@agendix.local", "EmployeeReset-2026!")));
        assertThrows(DevSeedConflictException.class, () -> service.reset(new DevPasswordResetService.ResetCommand(
                1L, 1L, "admin@agendix.local", "AdminReset-2026!",
                2L, "empleado@agendix.local", "AdminReset-2026!")));

        verify(usuarioRepository, never()).findByIdAndEmailAndNegocio(any(), any(), any());
    }
}
