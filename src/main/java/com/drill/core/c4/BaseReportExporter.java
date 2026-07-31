package com.drill.core.c4;

// No longer used - kept commented out (not deleted) as a reference for what
// the original C4 bug's code looked like.
//
// This was the shared base class PdfReportExporter used to extend purely to
// reuse wrapWithFormat(...). That inheritance relationship is exactly what
// let the C4 bug happen: ReportExportConfig.reportExporter() declared THIS
// class as its return type instead of the ReportExporter interface, and
// since Spring resolves a @Bean method's type from its declared return type
// (not the actual runtime object), the bean was never recognized as a
// ReportExporter candidate - see the Javadoc on ReportExportConfig for the
// full mechanics.
//
// Fixed at the time by just correcting the declared return type. Later
// redesigned further (composition over inheritance): the same formatting
// logic now lives on a standalone ReportFormatter class that PdfReportExporter
// HOLDS as a collaborator (a constructor-injected field) instead of EXTENDING.
// That removes the "shared base class that isn't the interface" shape
// entirely, so a @Bean method has nothing structurally similar to
// accidentally declare instead of ReportExporter - the bug category itself
// is designed out, not just individually patched.
//
// public class BaseReportExporter {
//
//     protected String wrapWithFormat(String reportName, String format) {
//         return format + ":" + reportName;
//     }
// }
