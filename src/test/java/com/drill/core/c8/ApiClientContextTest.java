package com.drill.core.c8;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ApiClientContextTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(ApiClient.class, ApiClientConfigurer.class);

    @Test
    void authHeaderIsBuiltWithConfiguredApiKey() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            ApiClient client = context.getBean(ApiClient.class);
            assertThat(client.authHeader()).isEqualTo("Bearer secret-key-123");
        });
    }
}
