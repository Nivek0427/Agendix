package com.agendix.service.serviceimpl;

import com.agendix.dto.request.LoginRequest;
import com.agendix.dto.response.LoginResponse;
import com.agendix.dto.response.UsuarioResponse;
import com.agendix.entity.Usuario;
import com.agendix.exception.ResourceNotFoundException;
import com.agendix.mapper.UsuarioMapper;
import com.agendix.repository.UsuarioRepository;
import com.agendix.security.AgendixUserDetailsService;
import com.agendix.security.AuthenticatedIdentity;
import com.agendix.security.AuthenticatedUser;
import com.agendix.security.CurrentUser;
import com.agendix.security.JwtTokenService;
import com.agendix.service.AuthService;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@Profile("!dev-password-reset")
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final UsuarioRepository usuarioRepository;
    private final CurrentUser currentUser;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           JwtTokenService jwtTokenService,
                           UsuarioRepository usuarioRepository,
                           CurrentUser currentUser) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.usuarioRepository = usuarioRepository;
        this.currentUser = currentUser;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        UsuarioResponse usuario = new UsuarioResponse(user.getUsuarioId(), user.getNegocioId(), user.getNombre(),
                user.getUsername(), user.getRol(), true);
        return new LoginResponse(jwtTokenService.generate(user), "Bearer",
                jwtTokenService.getExpirationSeconds(), usuario);
    }

    @Override
    public UsuarioResponse currentUser() {
        AuthenticatedIdentity identity = currentUser.required();
        Usuario usuario = usuarioRepository.findByIdWithNegocioAndRol(identity.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario autenticado no existe."));
        return UsuarioMapper.toResponse(usuario);
    }
}
