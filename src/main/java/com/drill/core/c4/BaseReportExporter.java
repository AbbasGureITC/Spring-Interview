package com.drill.core.c4;

public class BaseReportExporter {

    protected String wrapWithFormat(String reportName, String format) {
        return format + ":" + reportName;
    }
}
