package com.drill.core.c8;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class ApiClient {

    private String apiKey;
    private String authHeader;

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    @PostConstruct
    void buildAuthHeader() {
        authHeader = "Bearer " + apiKey;
    }

    public String authHeader() {
        return authHeader;
    }
}
