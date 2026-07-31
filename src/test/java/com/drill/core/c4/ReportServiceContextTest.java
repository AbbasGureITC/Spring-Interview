package com.drill.core.c4;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test for the C4 drill: {@code ReportExportConfig.reportExporter()}
 * used to declare {@code BaseReportExporter} as its return type instead of
 * {@link ReportExporter}, which made Spring unable to recognize the bean as a
 * candidate for {@link ReportService}'s {@code ReportExporter} dependency.
 * Uses {@link ApplicationContextRunner} rather than {@code @SpringBootTest} so
 * the context only ever contains this drill's own beans.
 */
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
