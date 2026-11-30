package com.agendix.security;

import com.agendix.entity.Empleado;
import com.agendix.entity.Usuario;
import com.agendix.repository.EmpleadoRepository;
import com.agendix.repository.UsuarioRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AgendixUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final EmpleadoRepository empleadoRepository;

    public AgendixUserDetailsService(UsuarioRepository usuarioRepository,
                                     EmpleadoRepository empleadoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.empleadoRepository = empleadoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(username.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas."));

        if (!Boolean.TRUE.equals(usuario.getActivo()) || !Boolean.TRUE.equals(usuario.getNegocio().getActivo())) {
            throw new DisabledException("Credenciales inválidas.");
        }
        if (usuario.getRol() == null || usuario.getRol().getNombre() == null) {
            throw new DisabledException("Credenciales inválidas.");
        }

        Empleado empleado = empleadoRepository.findByUsuarioIdAndNegocioId(usuario.getId(), usuario.getNegocio().getId())
                .orElse(null);
        if (empleado != null && !Boolean.TRUE.equals(empleado.getActivo())) {
            throw new DisabledException("Credenciales inválidas.");
        }

        return new AuthenticatedUser(usuario.getId(), usuario.getNegocio().getId(),
                empleado == null ? null : empleado.getId(), usuario.getNombre(), usuario.getEmail(),
                usuario.getPasswordHash(), usuario.getRol().getNombre());
    }
}
