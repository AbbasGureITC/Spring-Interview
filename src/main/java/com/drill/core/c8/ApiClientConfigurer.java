package com.drill.core.c8;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class ApiClientConfigurer {

    private final ApiClient apiClient;

    public ApiClientConfigurer(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @PostConstruct
    void configure() {
        apiClient.setApiKey("secret-key-123");
    }
}
