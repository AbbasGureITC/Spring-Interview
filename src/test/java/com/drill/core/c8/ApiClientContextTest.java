package com.drill.core.c8;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test for the C8 drill: {@link ApiClient} used to receive its
 * API key from a separate {@code ApiClientConfigurer} bean calling a setter
 * after construction - too late for {@code @PostConstruct} to see it. Fixed
 * by injecting the key directly via {@code @Value} on {@code ApiClient}'s
 * own constructor (see its Javadoc for the full story).
 *
 * <p>This test itself needed a fix along the way too: it originally had no
 * {@code .withPropertyValues(...)} call at all, so once {@code ApiClient}
 * switched to {@code @Value("${api.key}")}, the placeholder had nothing to
 * resolve against - this isolated {@link ApplicationContextRunner} context
 * never reads the real {@code application.yml} (same as C3/C5), so the key
 * has to be supplied directly here, matching exactly what {@code @Value}
 * asks for.
 */
class ApiClientContextTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(ApiClient.class).withPropertyValues("api.key=secret-key-123");

    @Test
    void authHeaderIsBuiltWithConfiguredApiKey() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            ApiClient client = context.getBean(ApiClient.class);
            assertThat(client.authHeader()).isEqualTo("Bearer secret-key-123");
        });
    }
}
