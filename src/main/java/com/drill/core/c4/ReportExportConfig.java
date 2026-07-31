package com.drill.core.c4;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Bug: {@code reportExporter()} was declared to return {@link BaseReportExporter}
 * (the shared formatting-helper base class introduced when PdfReportExporter's
 * logic was split out) instead of {@link ReportExporter} - even though the
 * method body always returned a {@link PdfReportExporter}, which implements
 * both. Spring resolves a bean's type for dependency matching from the
 * {@code @Bean} method's <em>declared</em> return type via reflection on the
 * method signature - not by constructing the object first and inspecting its
 * actual runtime class. Since {@code BaseReportExporter} doesn't implement
 * {@code ReportExporter}, this bean was never considered a candidate for a
 * {@code ReportExporter} dependency, so {@link ReportService}'s constructor
 * injection found zero matches and the context failed with
 * {@code NoSuchBeanDefinitionException}, despite the actual object being a
 * perfectly valid {@code ReportExporter}.
 *
 * <p>Fix: declare the return type as {@code ReportExporter} - the abstraction
 * consumers actually depend on - rather than an implementation detail
 * ({@code BaseReportExporter}) that happens to be a supertype of what's
 * returned.
 */
@Configuration
public class ReportExportConfig {

    @Bean
    public ReportExporter reportExporter() {
        return new PdfReportExporter();
    }
}
