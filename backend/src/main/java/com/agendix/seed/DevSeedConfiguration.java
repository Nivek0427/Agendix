package com.agendix.seed;

import com.agendix.service.DevSeedService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

@Configuration
@Profile("dev-seed")
@ConditionalOnProperty(name = "agendix.seed.enabled", havingValue = "true")
public class DevSeedConfiguration {

    @Bean
    CommandLineRunner seedRunner(DevSeedService seedService, Environment environment) {
        return args -> {
            var result = seedService.seed(
                    required(environment, "seed.admin.password"),
                    required(environment, "seed.employee.password"));
            System.out.println("Aprovisionamiento de desarrollo completado.");
            System.out.println("Negocio: " + result.negocio());
            System.out.println("Administrador creado: " + result.administradorEmail());
            System.out.println("Empleado creado: " + result.empleadoEmail());
            System.out.println("No se muestran contrasenas ni hashes.");
        };
    }

    private String required(Environment environment, String key) {
        String value = environment.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta una credencial temporal requerida para el aprovisionamiento.");
        }
        return value;
    }
}
