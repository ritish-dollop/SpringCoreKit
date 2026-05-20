package com.app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import com.app.security.config.SecurityAutoConfiguration;
import com.app.swagger.SwaggerAutoConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that the library's auto-configurations load without errors.
 *
 * Uses ApplicationContextRunner — the recommended approach for testing
 * Spring Boot auto-configuration libraries (no running server or DB needed).
 *
 * Notes:
 * - AuditAutoConfiguration requires @Entity classes (JPA metamodel), so it is
 *   not included here. Consuming apps that have entities will activate it.
 * - RedisCacheAutoConfiguration requires a live Redis connection, so it is
 *   also excluded from this smoke test.
 * - A stub UserDetailsService is registered to satisfy SecurityAutoConfiguration.
 */
class SpringCoreKitApplicationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    SecurityAutoConfiguration.class,
                    SwaggerAutoConfiguration.class
            ))
            .withBean(UserDetailsService.class, () ->
                    new InMemoryUserDetailsManager(
                            User.withUsername("test")
                                .password("{noop}test")
                                .roles("USER")
                                .build()
                    )
            )
            .withPropertyValues(
                    "common.security.jwt.secret=dGVzdC1zZWNyZXQta2V5LWZvci11bml0LXRlc3Rpbmctb25seQ=="
            );

    @Test
    void contextLoads() {
        contextRunner.run(context -> assertThat(context).hasNotFailed());
    }
}
