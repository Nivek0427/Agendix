package com.agendix.security;

import com.agendix.entity.Empleado;
import com.agendix.entity.Usuario;
import com.agendix.repository.EmpleadoRepository;
import com.agendix.repository.UsuarioRepository;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

public final class DatabaseUserJwtValidator implements OAuth2TokenValidator<Jwt> {

    private final UsuarioRepository usuarioRepository;
    private final EmpleadoRepository empleadoRepository;

    public DatabaseUserJwtValidator(UsuarioRepository usuarioRepository,
                                    EmpleadoRepository empleadoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.empleadoRepository = empleadoRepository;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        Long usuarioId;
        Long negocioId;
        try {
            usuarioId = Long.valueOf(token.getSubject());
            Number negocioClaim = token.getClaim("negocioId");
            negocioId = negocioClaim == null ? null : negocioClaim.longValue();
        } catch (RuntimeException exception) {
            return failure("La identidad del token no es válida.");
        }

        if (negocioId == null) {
            return failure("El token no contiene el negocio autenticado.");
        }

        Usuario usuario = usuarioRepository.findByIdWithNegocioAndRol(usuarioId).orElse(null);
        if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo())
                || !Boolean.TRUE.equals(usuario.getNegocio().getActivo())
                || !negocioId.equals(usuario.getNegocio().getId())) {
            return failure("El usuario o el negocio ya no están activos.");
        }

        String rol = token.getClaimAsString("rol");
        if (rol == null || usuario.getRol() == null || !rol.equals(usuario.getRol().getNombre().name())) {
            return failure("El rol del token ya no es válido.");
        }

        Empleado empleado = empleadoRepository.findByUsuarioIdAndNegocioId(usuarioId, negocioId).orElse(null);
        if (empleado != null && !Boolean.TRUE.equals(empleado.getActivo())) {
            return failure("El empleado ya no está activo.");
        }

        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult failure(String message) {
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", message, null));
    }
}
