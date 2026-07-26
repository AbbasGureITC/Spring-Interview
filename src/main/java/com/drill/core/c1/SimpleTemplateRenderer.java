package com.drill.core.c1;

import org.springframework.stereotype.Component;

@Component
public class SimpleTemplateRenderer implements TemplateRenderer {

    @Override
    public String render(String templateName, String customerName) {
        return "Hello " + customerName + ", welcome! [" + templateName + "]";
    }
}
