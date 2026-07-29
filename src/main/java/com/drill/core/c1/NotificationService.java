package com.drill.core.c1;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// Fixed: was field-injected (`@Autowired private TemplateRenderer renderer`, no
// constructor), so a plain `new NotificationService(fakeRenderer)` unit test
// couldn't compile/inject a fake collaborator. Switched to constructor injection
// (final field + @RequiredArgsConstructor) — Spring still autowires it (single
// constructor needs no @Autowired), and tests can now construct it directly.
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final TemplateRenderer renderer;

    public String buildWelcomeMessage(String customerName) {
        return renderer.render("welcome", customerName);
    }
}
