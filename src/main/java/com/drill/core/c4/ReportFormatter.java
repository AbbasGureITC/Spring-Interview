package com.drill.core.c4;

// Composition replacement for the old BaseReportExporter (see that file,
// commented out, for why it existed and what was wrong with it). Exporters
// now HOLD a ReportFormatter as a collaborator instead of extending a shared
// base class - a plain, standalone helper with no interface of its own and no
// hardcoded format string, so any future exporter (CSV, XLSX, ...) can reuse
// it the same way without inheriting anything. Method is public (not
// protected) since composition means callers reach it via a held reference,
// not via a subclass relationship - protected's only purpose is signalling
// "for my subclasses", which no longer applies here.
public class ReportFormatter {
    public String wrapWithFormat(String reportName, String format) {
        return format + ":" + reportName;
    }
}
