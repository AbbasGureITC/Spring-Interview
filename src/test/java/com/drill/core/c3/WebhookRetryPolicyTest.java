package com.drill.core.c3;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class WebhookRetryPolicyTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(WebhookRetryPolicy.class)
            .withPropertyValues("webhook.retry.max-attempts=5");

    @Test
    void maxAttemptsIsBoundFromConfig() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            WebhookRetryPolicy policy = context.getBean(WebhookRetryPolicy.class);
            assertThat(policy.maxAttempts()).isEqualTo(5);
        });
    }
}
