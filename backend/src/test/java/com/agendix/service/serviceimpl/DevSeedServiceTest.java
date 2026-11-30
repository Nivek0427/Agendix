package com.agendix.service.serviceimpl;

import com.agendix.entity.Empleado;
import com.agendix.entity.Negocio;
import com.agendix.entity.Rol;
import com.agendix.entity.Usuario;
import com.agendix.enums.NombreRol;
import com.agendix.exception.DevSeedConflictException;
import com.agendix.repository.EmpleadoRepository;
import com.agendix.repository.NegocioRepository;
import com.agendix.repository.RolRepository;
import com.agendix.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DevSeedServiceTest {

    private NegocioRepository negocioRepository;
    private RolRepository rolRepository;
    private UsuarioRepository usuarioRepository;
    private EmpleadoRepository empleadoRepository;
    private PasswordEncoder passwordEncoder;
    private DevSeedServiceImpl service;

    @BeforeEach
    void setUp() {
        negocioRepository = mock(NegocioRepository.class);
        rolRepository = mock(RolRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        empleadoRepository = mock(EmpleadoRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        service = new DevSeedServiceImpl(negocioRepository, rolRepository, usuarioRepository,
                empleadoRepository, passwordEncoder);

        when(negocioRepository.findAllByNombreIgnoreCase("Barbería Distrito 21")).thenReturn(List.of());
        when(usuarioRepository.existsByEmailIgnoreCase("admin@agendix.local")).thenReturn(false);
        when(usuarioRepository.existsByEmailIgnoreCase("empleado@agendix.local")).thenReturn(false);
        when(rolRepository.findByNombre(NombreRol.ADMINISTRADOR)).thenReturn(Optional.of(new Rol(NombreRol.ADMINISTRADOR)));
        when(rolRepository.findByNombre(NombreRol.EMPLEADO)).thenReturn(Optional.of(new Rol(NombreRol.EMPLEADO)));
        when(passwordEncoder.encode("AdminStrong-2026!")).thenReturn("hash-admin");
        when(passwordEncoder.encode("EmployeeStrong-2026!")).thenReturn("hash-employee");
        doAnswer(invocation -> invocation.getArgument(0)).when(negocioRepository).save(any(Negocio.class));
        doAnswer(invocation -> invocation.getArgument(0)).when(usuarioRepository).save(any(Usuario.class));
        doAnswer(invocation -> invocation.getArgument(0)).when(empleadoRepository).save(any(Empleado.class));
    }

    @Test
    void creaNegocioUsuariosEmpleadoYAsignaRoles() {
        service.seed("AdminStrong-2026!", "EmployeeStrong-2026!");

        ArgumentCaptor<Usuario> usuarios = ArgumentCaptor.forClass(Usuario.class);
        ArgumentCaptor<Empleado> empleados = ArgumentCaptor.forClass(Empleado.class);
        verify(usuarioRepository, org.mockito.Mockito.times(2)).save(usuarios.capture());
        verify(empleadoRepository).save(empleados.capture());

        Usuario administrador = usuarios.getAllValues().get(0);
        Usuario empleadoUsuario = usuarios.getAllValues().get(1);
        assertEquals("admin@agendix.local", administrador.getEmail());
        assertEquals(NombreRol.ADMINISTRADOR, administrador.getRol().getNombre());
        assertEquals("hash-admin", administrador.getPasswordHash());
        assertEquals("empleado@agendix.local", empleadoUsuario.getEmail());
        assertEquals(NombreRol.EMPLEADO, empleadoUsuario.getRol().getNombre());
        assertEquals("hash-employee", empleadoUsuario.getPasswordHash());
        assertSame(empleadoUsuario, empleados.getValue().getUsuario());
        assertSame(administrador.getNegocio(), empleadoUsuario.getNegocio());
        assertSame(empleadoUsuario.getNegocio(), empleados.getValue().getNegocio());
        verify(passwordEncoder).encode("AdminStrong-2026!");
        verify(passwordEncoder).encode("EmployeeStrong-2026!");
    }

    @Test
    void detieneLaOperacionSiYaExisteElNegocio() {
        when(negocioRepository.findAllByNombreIgnoreCase("Barbería Distrito 21"))
                .thenReturn(List.of(new Negocio("Barbería Distrito 21")));

        assertThrows(DevSeedConflictException.class,
                () -> service.seed("AdminStrong-2026!", "EmployeeStrong-2026!"));
        verifyNoInteractions(rolRepository, usuarioRepository, passwordEncoder, empleadoRepository);
    }

    @Test
    void detieneLaOperacionSiYaExisteUnCorreoObjetivo() {
        when(usuarioRepository.existsByEmailIgnoreCase("admin@agendix.local")).thenReturn(true);

        assertThrows(DevSeedConflictException.class,
                () -> service.seed("AdminStrong-2026!", "EmployeeStrong-2026!"));
        verifyNoInteractions(rolRepository, passwordEncoder, empleadoRepository);
    }

    @Test
    void rechazaContrasenasDebilesIgualesOViolandoElLimiteDeBcrypt() {
        assertThrows(DevSeedConflictException.class,
                () -> service.seed("weak", "EmployeeStrong-2026!"));
        assertThrows(DevSeedConflictException.class,
                () -> service.seed("AdminStrong-2026!", "AdminStrong-2026!"));
        assertThrows(DevSeedConflictException.class,
                () -> service.seed("A1!" + "x".repeat(70), "EmployeeStrong-2026!"));
        verifyNoInteractions(negocioRepository, rolRepository, usuarioRepository, passwordEncoder, empleadoRepository);
    }
}
