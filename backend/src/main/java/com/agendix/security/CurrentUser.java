package com.agendix.security;

import com.agendix.enums.NombreRol;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    public AuthenticatedIdentity required() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No existe una identidad autenticada en el contexto.");
        }
        return new AuthenticatedIdentity(
                Long.valueOf(jwt.getSubject()),
                claimAsLong(jwt, "negocioId"),
                claimAsLong(jwt, "empleadoId"),
                NombreRol.valueOf(jwt.getClaimAsString("rol")));
    }

    private Long claimAsLong(Jwt jwt, String claimName) {
        Number value = jwt.getClaim(claimName);
        return value == null ? null : value.longValue();
    }
}
