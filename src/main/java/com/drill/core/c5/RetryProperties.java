package com.drill.core.c5;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Bug: {@code application.yml} was reorganized to nest retry settings under
 * an {@code app} namespace ({@code app.retry.max-attempts}, {@code
 * app.retry.backoff-millis}), but this class's {@code @ConfigurationProperties}
 * prefix was left as the old, now one-level-too-shallow value. Spring's
 * property binder looks for keys under exactly the declared prefix - with a
 * mismatched prefix it simply finds nothing to bind, and every field silently
 * keeps its Java field-initializer default ({@code maxAttempts = 3},
 * {@code backoffMillis = 100}), with no error or warning of any kind. The
 * values in {@code application.yml} were completely correct the whole time;
 * nothing was ever wrong with the config file itself.
 *
 * <p>Fix: update the prefix to {@code "app.retry"} to match the yml's actual
 * nesting. Namespacing custom config under a project-specific prefix like
 * {@code app.*} is good practice (avoids colliding with prefixes Spring
 * itself or third-party libraries own, e.g. {@code spring.*}/{@code
 * server.*}) - the reorg itself wasn't the problem, just that this class
 * wasn't updated to follow it.
 */
@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "app.retry")
public class RetryProperties {

    private int maxAttempts = 3;
    private long backoffMillis = 100;

}
