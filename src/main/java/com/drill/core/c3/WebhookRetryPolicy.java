package com.drill.core.c3;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Bug: {@code maxAttempts} was a {@code static} field annotated with {@code @Value}.
 * Spring's field injection ({@code AutowiredAnnotationBeanPostProcessor}, which
 * handles both {@code @Autowired} and {@code @Value}) runs per bean <em>instance</em>,
 * after that instance is constructed - but a {@code static} field belongs to the
 * class itself, not to any instance, and is initialized by the JVM at class-load
 * time, before Spring's context (and its resolved {@code application.yml} values)
 * even exists. Spring detects this, logs "Autowired annotation is not supported on
 * static fields", and silently skips the injection - leaving the field at Java's
 * plain default ({@code 0} for {@code int}), regardless of what was configured.
 *
 * <p>Fix: dropped {@code static} and switched from field injection to constructor
 * injection - {@code @Value} now sits on the constructor parameter, and the field
 * is {@code final}. This also makes the class constructible directly in a plain
 * unit test ({@code new WebhookRetryPolicy(5)}) without booting Spring, same
 * testability benefit as the C1 fix.
 */
@Component
@Getter
public class WebhookRetryPolicy {

    private final int maxAttempts;

    public WebhookRetryPolicy(@Value("${webhook.retry.max-attempts}") int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }
}
