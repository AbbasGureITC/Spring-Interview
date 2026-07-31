package com.drill.core.c4;

import lombok.RequiredArgsConstructor;

// Used to be "extends BaseReportExporter implements ReportExporter" - now
// composes a ReportFormatter instead of inheriting from a shared base class.
// Same shared logic, no inheritance relationship for a @Bean method to
// mistakenly declare in place of the ReportExporter interface.
@RequiredArgsConstructor
public class PdfReportExporter implements ReportExporter {
    private final ReportFormatter reportFormatter;

    @Override
    public String export(String reportName) {
        return reportFormatter.wrapWithFormat(reportName, "pdf");
    }
}
