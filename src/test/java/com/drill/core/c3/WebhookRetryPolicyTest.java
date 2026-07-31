package com.drill.core.c3;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test for the C3 drill: {@code maxAttempts} used to be a
 * {@code static @Value} field, which Spring silently refuses to inject,
 * leaving it at {@code 0} regardless of config. Uses
 * {@link ApplicationContextRunner} (rather than {@code @SpringBootTest})
 * so the context only ever contains {@code WebhookRetryPolicy}, with the
 * property supplied directly instead of relying on the real
 * {@code application.yml}.
 */
class WebhookRetryPolicyTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(WebhookRetryPolicy.class)
            .withPropertyValues("webhook.retry.max-attempts=5");

    @Test
    void maxAttemptsIsBoundFromConfig() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            WebhookRetryPolicy policy = context.getBean(WebhookRetryPolicy.class);
            assertThat(policy.getMaxAttempts()).isEqualTo(5);
        });
    }
}
