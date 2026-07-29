package com.selfhealing.selenium.controller;

import com.selfhealing.selenium.service.ReportGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportApiController {

    private final ReportGeneratorService reportGeneratorService;

    @GetMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadPdfReport(@RequestParam(required = false) Long runId) {
        byte[] pdfBytes = reportGeneratorService.generatePdfReport(runId);
        String filename = "Self_Healing_Report_" + (runId != null ? runId : "ALL") + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(pdfBytes);
    }

    @GetMapping(value = "/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> downloadExcelReport(@RequestParam(required = false) Long runId) {
        byte[] excelBytes = reportGeneratorService.generateExcelReport(runId);
        String filename = "Self_Healing_Report_" + (runId != null ? runId : "ALL") + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(excelBytes);
    }

    @GetMapping(value = "/html", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> getHtmlReport(@RequestParam Long runId) {
        String htmlContent = reportGeneratorService.generateHtmlReport(runId);
        return ResponseEntity.ok(htmlContent);
    }
}
