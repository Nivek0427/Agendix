package com.agendix.service.serviceimpl;

import com.agendix.entity.Usuario;
import com.agendix.enums.NombreRol;
import com.agendix.exception.DevSeedConflictException;
import com.agendix.repository.UsuarioRepository;
import com.agendix.service.DevPasswordResetService;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.regex.Pattern;

@Service
@Profile("dev-password-reset")
public class DevPasswordResetServiceImpl implements DevPasswordResetService {

    private static final ZoneId OPERATIVE_ZONE = ZoneId.of("America/Bogota");
    private static final Pattern STRONG_PASSWORD = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d\\s])\\S+$");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DevPasswordResetServiceImpl(UsuarioRepository usuarioRepository,
                                       PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void reset(ResetCommand command) {
        validateCommand(command);

        Usuario administrador = usuarioRepository.findByIdAndEmailAndNegocio(
                        command.administradorId(), command.administradorEmail(), command.negocioId())
                .orElseThrow(() -> new DevSeedConflictException(
                        "No coincide el administrador con el negocio esperado."));
        Usuario empleado = usuarioRepository.findByIdAndEmailAndNegocio(
                        command.empleadoId(), command.empleadoEmail(), command.negocioId())
                .orElseThrow(() -> new DevSeedConflictException(
                        "No coincide el empleado con el negocio esperado."));

        if (administrador.getRol().getNombre() != NombreRol.ADMINISTRADOR
                || empleado.getRol().getNombre() != NombreRol.EMPLEADO
                || !Boolean.TRUE.equals(administrador.getActivo())
                || !Boolean.TRUE.equals(empleado.getActivo())) {
            throw new DevSeedConflictException("Los usuarios no tienen los roles o estados esperados.");
        }

        LocalDateTime updatedAt = LocalDateTime.now(OPERATIVE_ZONE).withNano(0);
        int administradorActualizado = usuarioRepository.updatePasswordHashAndUpdatedAt(
                command.administradorId(), command.administradorEmail(), command.negocioId(),
                passwordEncoder.encode(command.administradorPassword()), updatedAt);
        int empleadoActualizado = usuarioRepository.updatePasswordHashAndUpdatedAt(
                command.empleadoId(), command.empleadoEmail(), command.negocioId(),
                passwordEncoder.encode(command.empleadoPassword()), updatedAt);

        if (administradorActualizado != 1 || empleadoActualizado != 1) {
            throw new DevSeedConflictException("No se actualizaron exactamente los dos usuarios esperados.");
        }
    }

    private void validateCommand(ResetCommand command) {
        if (command == null || command.negocioId() == null
                || command.administradorId() == null || command.empleadoId() == null
                || command.administradorEmail() == null || command.empleadoEmail() == null) {
            throw new DevSeedConflictException("La identificacion de los usuarios es obligatoria.");
        }
        validatePassword(command.administradorPassword());
        validatePassword(command.empleadoPassword());
        if (command.administradorPassword().equals(command.empleadoPassword())) {
            throw new DevSeedConflictException("Las contrasenas deben ser diferentes.");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || !STRONG_PASSWORD.matcher(password).matches()) {
            throw new DevSeedConflictException(
                    "Las contrasenas deben tener entre 12 y 72 bytes, mayuscula, minuscula, numero y simbolo, sin espacios.");
        }
    }
}
