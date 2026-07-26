package com.drill.core.c1;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private TemplateRenderer renderer;

    public String buildWelcomeMessage(String customerName) {
        return renderer.render("welcome", customerName);
    }
}
