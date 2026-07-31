package com.drill.core.c3;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WebhookRetryPolicy {

    @Value("${webhook.retry.max-attempts}")
    private static int maxAttempts;

    public int maxAttempts() {
        return maxAttempts;
    }
}
