package com.agendix.security;

import com.agendix.entity.Empleado;
import com.agendix.entity.Negocio;
import com.agendix.entity.Rol;
import com.agendix.entity.Usuario;
import com.agendix.enums.NombreRol;
import com.agendix.dto.request.LoginRequest;
import com.agendix.dto.response.LoginResponse;
import com.agendix.repository.EmpleadoRepository;
import com.agendix.repository.UsuarioRepository;
import com.agendix.service.serviceimpl.AuthServiceImpl;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class AuthenticationSecurityTest {

    @Test
    void bcryptVerificaHashSinCompararTextoPlano() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String rawPassword = "ClaveSegura-2026";
        String hash = encoder.encode(rawPassword);

        assertTrue(encoder.matches(rawPassword, hash));
        assertTrue(!encoder.matches("otra-clave", hash));
        assertTrue(!hash.equals(rawPassword));
    }

    @Test
    void proveedorDaoRealAutenticaHashGeneradoPorElMecanismoDeRestablecimiento() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        EmpleadoRepository empleadoRepository = mock(EmpleadoRepository.class);
        Usuario usuario = mock(Usuario.class);
        Negocio negocio = mock(Negocio.class);
        Rol rol = mock(Rol.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String rawPassword = "PruebaIntegrada-2026!";

        when(usuarioRepository.findByEmail("integracion@example.com")).thenReturn(Optional.of(usuario));
        when(usuario.getId()).thenReturn(30L);
        when(usuario.getNegocio()).thenReturn(negocio);
        when(usuario.getRol()).thenReturn(rol);
        when(usuario.getNombre()).thenReturn("Usuario Integracion");
        when(usuario.getEmail()).thenReturn("integracion@example.com");
        when(usuario.getPasswordHash()).thenReturn(encoder.encode(rawPassword));
        when(usuario.getActivo()).thenReturn(true);
        when(negocio.getId()).thenReturn(40L);
        when(negocio.getActivo()).thenReturn(true);
        when(rol.getNombre()).thenReturn(NombreRol.EMPLEADO);
        when(empleadoRepository.findByUsuarioIdAndNegocioId(30L, 40L)).thenReturn(Optional.empty());

        var userDetailsService = new AgendixUserDetailsService(usuarioRepository, empleadoRepository);
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(encoder);
        var authenticationManager = new ProviderManager(provider);

        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("INTEGRACION@example.com", rawPassword));

        assertTrue(authentication.isAuthenticated());
        assertEquals("integracion@example.com", authentication.getName());
    }

    @Test
    void usuarioActivoSeConvierteEnIdentidadConRol() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        EmpleadoRepository empleadoRepository = mock(EmpleadoRepository.class);
        Usuario usuario = mock(Usuario.class);
        Negocio negocio = mock(Negocio.class);
        Rol rol = mock(Rol.class);

        when(usuarioRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(usuario));
        when(usuario.getId()).thenReturn(10L);
        when(usuario.getNegocio()).thenReturn(negocio);
        when(usuario.getRol()).thenReturn(rol);
        when(usuario.getNombre()).thenReturn("Admin Demo");
        when(usuario.getEmail()).thenReturn("admin@example.com");
        when(usuario.getPasswordHash()).thenReturn("$2a$12$hash");
        when(usuario.getActivo()).thenReturn(true);
        when(negocio.getId()).thenReturn(20L);
        when(negocio.getActivo()).thenReturn(true);
        when(rol.getNombre()).thenReturn(NombreRol.ADMINISTRADOR);
        when(empleadoRepository.findByUsuarioIdAndNegocioId(10L, 20L)).thenReturn(Optional.empty());

        AuthenticatedUser result = (AuthenticatedUser) new AgendixUserDetailsService(usuarioRepository, empleadoRepository)
                .loadUserByUsername("ADMIN@example.com");

        assertEquals(10L, result.getUsuarioId());
        assertEquals(20L, result.getNegocioId());
        assertEquals("ROLE_ADMINISTRADOR", result.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void usuarioInactivoNoPuedeAutenticarse() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        EmpleadoRepository empleadoRepository = mock(EmpleadoRepository.class);
        Usuario usuario = mock(Usuario.class);
        Negocio negocio = mock(Negocio.class);

        when(usuarioRepository.findByEmail("inactive@example.com")).thenReturn(Optional.of(usuario));
        when(usuario.getActivo()).thenReturn(false);
        when(usuario.getNegocio()).thenReturn(negocio);

        assertThrows(DisabledException.class, () -> new AgendixUserDetailsService(usuarioRepository, empleadoRepository)
                .loadUserByUsername("inactive@example.com"));
    }

    @Test
    void negocioInactivoNoPuedeAutenticarse() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        EmpleadoRepository empleadoRepository = mock(EmpleadoRepository.class);
        Usuario usuario = mock(Usuario.class);
        Negocio negocio = mock(Negocio.class);

        when(usuarioRepository.findByEmail("business@example.com")).thenReturn(Optional.of(usuario));
        when(usuario.getActivo()).thenReturn(true);
        when(usuario.getNegocio()).thenReturn(negocio);
        when(negocio.getActivo()).thenReturn(false);

        assertThrows(DisabledException.class, () -> new AgendixUserDetailsService(usuarioRepository, empleadoRepository)
                .loadUserByUsername("business@example.com"));
    }

    @Test
    void autenticacionValidaGeneraRespuestaConBearer() {
        var authenticationManager = mock(org.springframework.security.authentication.AuthenticationManager.class);
        var tokenService = mock(JwtTokenService.class);
        var usuarioRepository = mock(UsuarioRepository.class);
        var currentUser = mock(CurrentUser.class);
        var authentication = mock(org.springframework.security.core.Authentication.class);
        var user = new AuthenticatedUser(10L, 20L, null, "Admin Demo", "admin@example.com", "hash",
                NombreRol.ADMINISTRADOR);
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(user);
        when(tokenService.generate(user)).thenReturn("token-de-prueba");
        when(tokenService.getExpirationSeconds()).thenReturn(900L);

        LoginResponse response = new AuthServiceImpl(authenticationManager, tokenService, usuarioRepository, currentUser)
                .login(new LoginRequest("admin@example.com", "ClaveSegura-2026"));

        assertEquals("token-de-prueba", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900L, response.expiresIn());
        assertEquals("admin@example.com", response.usuario().email());
    }

    @Test
    void contrasenaIncorrectaSePropagaComoCredencialInvalida() {
        var authenticationManager = mock(org.springframework.security.authentication.AuthenticationManager.class);
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("invalid"));

        AuthServiceImpl service = new AuthServiceImpl(authenticationManager, mock(JwtTokenService.class),
                mock(UsuarioRepository.class), mock(CurrentUser.class));

        assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("user@example.com", "incorrecta")));
    }

    @Test
    void usuarioInexistenteSeTrataComoCredencialInvalida() {
        var authenticationManager = mock(org.springframework.security.authentication.AuthenticationManager.class);
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("invalid"));

        AuthServiceImpl service = new AuthServiceImpl(authenticationManager, mock(JwtTokenService.class),
                mock(UsuarioRepository.class), mock(CurrentUser.class));

        assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("missing@example.com", "cualquiera")));
    }
}
