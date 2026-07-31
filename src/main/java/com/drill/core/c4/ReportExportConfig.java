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
 *
 * <p>Follow-on redesign: {@code BaseReportExporter} (see that file, kept
 * commented out) was replaced entirely with composition - {@link PdfReportExporter}
 * now holds a {@link ReportFormatter} instead of extending a shared base
 * class, removing the "shared base class that isn't the interface" shape
 * that made the original bug possible in the first place.
 *
 * <p>{@code reportExporter(ReportFormatter reportFormatter)} takes its
 * dependency as a <em>method parameter</em> rather than calling
 * {@code reportFormatter()} directly from inside the method body. Both work
 * correctly today - {@code @Configuration} classes are CGLIB-proxied by
 * default ({@code proxyBeanMethods = true}), so a direct in-class call to
 * another {@code @Bean} method is intercepted by the generated subclass and
 * returns the cached singleton rather than a fresh instance. The parameter
 * style is preferred anyway because it doesn't depend on that proxying at
 * all: if {@code proxyBeanMethods = false} were ever set here (Spring Boot
 * does this on some auto-configuration classes for faster startup), a direct
 * self-invocation would silently stop returning the cached bean and start
 * constructing a new {@code ReportFormatter} on every call - a subtle bug
 * introduced by an unrelated performance setting. Method parameters are
 * resolved by Spring the same way any other injection point is, regardless
 * of whether the class is proxied.
 */
@Configuration
public class ReportExportConfig {

    @Bean
    public ReportFormatter reportFormatter() {
        return new ReportFormatter();
    }

    @Bean
    public ReportExporter reportExporter(ReportFormatter reportFormatter) {
        return new PdfReportExporter(reportFormatter);
    }
}
