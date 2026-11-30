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
import com.agendix.service.DevSeedService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Profile;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

@Service
@Profile("dev-seed")
public class DevSeedServiceImpl implements DevSeedService {

    private static final String BUSINESS_NAME = "Barbería Distrito 21";
    private static final String ADMIN_EMAIL = "admin@agendix.local";
    private static final String EMPLOYEE_EMAIL = "empleado@agendix.local";
    private static final Pattern STRONG_PASSWORD = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d\\s])\\S+$");

    private final NegocioRepository negocioRepository;
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmpleadoRepository empleadoRepository;
    private final PasswordEncoder passwordEncoder;

    public DevSeedServiceImpl(NegocioRepository negocioRepository,
                              RolRepository rolRepository,
                              UsuarioRepository usuarioRepository,
                              EmpleadoRepository empleadoRepository,
                              PasswordEncoder passwordEncoder) {
        this.negocioRepository = negocioRepository;
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.empleadoRepository = empleadoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public SeedResult seed(String administradorPassword, String empleadoPassword) {
        validatePassword(administradorPassword, "administrador");
        validatePassword(empleadoPassword, "empleado");
        if (administradorPassword.equals(empleadoPassword)) {
            throw new DevSeedConflictException("Las contraseñas de desarrollo deben ser diferentes.");
        }

        if (!negocioRepository.findAllByNombreIgnoreCase(BUSINESS_NAME).isEmpty()) {
            throw new DevSeedConflictException("Ya existe un negocio con el nombre de demostración.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(ADMIN_EMAIL)) {
            throw new DevSeedConflictException("Ya existe el usuario administrador de demostración.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(EMPLOYEE_EMAIL)) {
            throw new DevSeedConflictException("Ya existe el usuario empleado de demostración.");
        }

        Rol administradorRol = rolRepository.findByNombre(NombreRol.ADMINISTRADOR)
                .orElseThrow(() -> new DevSeedConflictException("No existe el rol ADMINISTRADOR en la base de datos."));
        Rol empleadoRol = rolRepository.findByNombre(NombreRol.EMPLEADO)
                .orElseThrow(() -> new DevSeedConflictException("No existe el rol EMPLEADO en la base de datos."));

        Negocio negocio = new Negocio(BUSINESS_NAME);
        negocio.setActivo(true);
        negocio = negocioRepository.save(negocio);

        Usuario administrador = new Usuario(negocio, administradorRol, "Administrador Demo", ADMIN_EMAIL,
                passwordEncoder.encode(administradorPassword));
        administrador = usuarioRepository.save(administrador);

        Usuario empleadoUsuario = new Usuario(negocio, empleadoRol, "Empleado Demo", EMPLOYEE_EMAIL,
                passwordEncoder.encode(empleadoPassword));
        empleadoUsuario = usuarioRepository.save(empleadoUsuario);

        Empleado empleado = new Empleado(negocio, empleadoUsuario, "Empleado Demo");
        empleadoRepository.save(empleado);

        return new SeedResult(BUSINESS_NAME, administrador.getEmail(), empleadoUsuario.getEmail());
    }

    private void validatePassword(String password, String accountName) {
        if (password == null || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || !STRONG_PASSWORD.matcher(password).matches()) {
            throw new DevSeedConflictException("La contraseña de " + accountName
                    + " debe tener entre 12 y 72 bytes, mayúscula, minúscula, número y símbolo.");
        }
    }
}
