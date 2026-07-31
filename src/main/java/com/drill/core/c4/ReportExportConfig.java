package com.drill.core.c4;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReportExportConfig {

    @Bean
    public BaseReportExporter reportExporter() {
        return new PdfReportExporter();
    }
}
