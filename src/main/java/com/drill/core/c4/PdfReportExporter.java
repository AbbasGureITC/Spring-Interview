package com.drill.core.c4;

public class PdfReportExporter extends BaseReportExporter implements ReportExporter {

    @Override
    public String export(String reportName) {
        return wrapWithFormat(reportName, "pdf");
    }
}
