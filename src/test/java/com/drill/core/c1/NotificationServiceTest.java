package com.drill.core.c1;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Plain unit test — deliberately NOT @SpringBootTest. QA wants to test
// NotificationService in isolation, with a fake TemplateRenderer, without
// booting the whole application context.
class NotificationServiceTest {

    @Test
    void buildsWelcomeMessage_withoutSpringContext() {
        TemplateRenderer fakeRenderer =
                (templateName, customerName) -> "Hello " + customerName + ", welcome! [" + templateName + "]";

        NotificationService service = new NotificationService(fakeRenderer);

        assertEquals("Hello Alice, welcome! [welcome]", service.buildWelcomeMessage("Alice"));
    }
}
