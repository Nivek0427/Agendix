package com.agendix.security;

import com.agendix.enums.NombreRol;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public final class AuthenticatedUser implements UserDetails {

    private final Long usuarioId;
    private final Long negocioId;
    private final Long empleadoId;
    private final String nombre;
    private final String email;
    private final String passwordHash;
    private final NombreRol rol;

    public AuthenticatedUser(Long usuarioId, Long negocioId, Long empleadoId, String nombre,
                             String email, String passwordHash, NombreRol rol) {
        this.usuarioId = usuarioId;
        this.negocioId = negocioId;
        this.empleadoId = empleadoId;
        this.nombre = nombre;
        this.email = email;
        this.passwordHash = passwordHash;
        this.rol = rol;
    }

    public Long getUsuarioId() { return usuarioId; }
    public Long getNegocioId() { return negocioId; }
    public Long getEmpleadoId() { return empleadoId; }
    public String getNombre() { return nombre; }
    public NombreRol getRol() { return rol; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
