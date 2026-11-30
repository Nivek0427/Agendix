package com.agendix.config;

import com.agendix.service.DevPasswordResetService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

@Configuration
@Profile("dev-password-reset")
@ConditionalOnProperty(name = "agendix.password-reset.enabled", havingValue = "true")
public class DevPasswordResetConfiguration {

    @Bean
    CommandLineRunner passwordResetRunner(DevPasswordResetService resetService,
                                          Environment environment) {
        return args -> {
            resetService.reset(new DevPasswordResetService.ResetCommand(
                    1L,
                    1L,
                    "admin@agendix.local",
                    required(environment, "reset.admin.password"),
                    2L,
                    "empleado@agendix.local",
                    required(environment, "reset.employee.password")));
            System.out.println("Restablecimiento de contrasenas completado para los dos usuarios esperados.");
            System.out.println("No se muestran contrasenas ni hashes.");
        };
    }

    private String required(Environment environment, String key) {
        String value = environment.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta una credencial temporal requerida para el restablecimiento.");
        }
        return value;
    }
}
