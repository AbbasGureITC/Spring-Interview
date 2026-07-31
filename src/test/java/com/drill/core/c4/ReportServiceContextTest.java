package com.drill.core.c4;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ReportServiceContextTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(ReportExportConfig.class, ReportService.class);

    @Test
    void contextStartsAndGeneratesPdfReport() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            ReportService service = context.getBean(ReportService.class);
            assertThat(service.generateReport("q1")).contains("pdf", "q1");
        });
    }
}
