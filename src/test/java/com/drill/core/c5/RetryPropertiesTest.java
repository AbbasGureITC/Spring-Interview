package com.drill.core.c5;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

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
