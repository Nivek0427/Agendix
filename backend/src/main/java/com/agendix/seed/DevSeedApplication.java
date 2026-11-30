package com.agendix.seed;

import com.agendix.config.PasswordEncoderConfig;
import com.agendix.entity.Empleado;
import com.agendix.entity.Negocio;
import com.agendix.entity.Rol;
import com.agendix.entity.Usuario;
import com.agendix.repository.EmpleadoRepository;
import com.agendix.repository.NegocioRepository;
import com.agendix.repository.RolRepository;
import com.agendix.repository.UsuarioRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@Profile("dev-seed")
@EntityScan(basePackageClasses = {Negocio.class, Rol.class, Usuario.class, Empleado.class})
@EnableJpaRepositories(basePackageClasses = {NegocioRepository.class, RolRepository.class,
        UsuarioRepository.class, EmpleadoRepository.class})
@Import({DevSeedConfiguration.class, com.agendix.service.serviceimpl.DevSeedServiceImpl.class,
        PasswordEncoderConfig.class})
public class DevSeedApplication {

    public static void main(String[] args) {
        var context = SpringApplication.run(DevSeedApplication.class, args);
        int exitCode = SpringApplication.exit(context);
        System.exit(exitCode);
    }
}
