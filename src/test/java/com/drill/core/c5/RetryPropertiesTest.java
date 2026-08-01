package com.drill.core.c5;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test for the C5 drill: {@link RetryProperties}'s
 * {@code @ConfigurationProperties} prefix used to be one level shallower than
 * the yml's actual {@code app.retry.*} nesting, so every field silently
 * stayed at its default regardless of what was configured.
 *
 * <p>Uses {@code @EnableConfigurationProperties} rather than relying on
 * {@code @Component} scanning alone, because {@link ApplicationContextRunner}
 * starts from a bare context - the {@code ConfigurationPropertiesBindingPostProcessor}
 * that actually performs the binding is normally registered automatically by
 * Spring Boot's auto-configuration in a real app (or {@code @SpringBootTest}),
 * neither of which is present here.
 */
class RetryPropertiesTest {

    @EnableConfigurationProperties(RetryProperties.class)
    static class EnableRetryPropertiesConfig {
    }

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(EnableRetryPropertiesConfig.class)
            .withPropertyValues(
                    "app.retry.max-attempts=7",
                    "app.retry.backoff-millis=250"
            );

    @Test
    void bindsMaxAttemptsAndBackoffFromConfig() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            RetryProperties props = context.getBean(RetryProperties.class);
            assertThat(props.getMaxAttempts()).isEqualTo(7);
            assertThat(props.getBackoffMillis()).isEqualTo(250L);
        });
    }
}
