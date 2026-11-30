package com.agendix.seed;

import com.agendix.service.DevSeedService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class DevSeedIsolationTest {

    @Test
    void laConfiguracionNormalNoRegistraElRunnerNiElServicioDeSeed() {
        new ApplicationContextRunner()
                .withUserConfiguration(DevSeedConfiguration.class, MockSeedServiceConfiguration.class)
                .withPropertyValues(
                        "spring.profiles.active=dev",
                        "agendix.seed.enabled=true")
                .run(context -> {
                    assertTrue(context.isRunning());
                    assertFalse(context.containsBean("seedRunner"));
                    assertTrue(context.getBeansOfType(DevSeedService.class).isEmpty());
                    assertTrue(context.getBeansOfType(CommandLineRunner.class).isEmpty());
                });
    }

    @Test
    void elSeedPermaneceDeshabilitadoSinPerfilYSinPropiedadExplicita() {
        new ApplicationContextRunner()
                .withUserConfiguration(DevSeedConfiguration.class, MockSeedServiceConfiguration.class)
                .withPropertyValues("agendix.seed.enabled=true")
                .run(context -> assertFalse(context.containsBean("seedRunner")));

        new ApplicationContextRunner()
                .withUserConfiguration(DevSeedConfiguration.class, MockSeedServiceConfiguration.class)
                .withPropertyValues("spring.profiles.active=dev-seed")
                .run(context -> assertFalse(context.containsBean("seedRunner")));
    }

    @Test
    void elSeedSoloRegistraElRunnerConPerfilYPropiedadExplicitos() {
        new ApplicationContextRunner()
                .withUserConfiguration(DevSeedConfiguration.class, MockSeedServiceConfiguration.class)
                .withPropertyValues("spring.profiles.active=dev-seed", "agendix.seed.enabled=true")
                .run(context -> {
                    assertTrue(context.containsBean("seedRunner"));
                    assertTrue(context.getBean(CommandLineRunner.class) != null);
                });
    }

    @TestConfiguration
    @Profile("dev-seed")
    static class MockSeedServiceConfiguration {

        @Bean
        DevSeedService devSeedService() {
            return mock(DevSeedService.class);
        }
    }
}
