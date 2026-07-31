package com.drill.core.c4;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportExporter exporter;

    public String generateReport(String reportName) {
        return exporter.export(reportName);
    }
}
