package com.selfhealing.selenium.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.selfhealing.selenium.model.entity.HealedLocator;
import com.selfhealing.selenium.model.entity.TestResult;
import com.selfhealing.selenium.model.entity.TestRun;
import com.selfhealing.selenium.repository.HealedLocatorRepository;
import com.selfhealing.selenium.repository.TestResultRepository;
import com.selfhealing.selenium.repository.TestRunRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReportGeneratorService {

    private final TestRunRepository testRunRepository;
    private final TestResultRepository testResultRepository;
    private final HealedLocatorRepository healedLocatorRepository;
    private final TemplateEngine templateEngine;

    public String generateHtmlReport(Long testRunId) {
        TestRun run = testRunRepository.findById(testRunId).orElse(null);
        List<TestResult> results = testResultRepository.findByTestRunId(testRunId);
        List<HealedLocator> healedList = healedLocatorRepository.findTop20ByOrderByCreatedAtDesc();

        Context context = new Context();
        context.setVariable("testRun", run);
        context.setVariable("results", results);
        context.setVariable("healedLocators", healedList);

        return templateEngine.process("reports/html-report-template", context);
    }

    public byte[] generatePdfReport(Long testRunId) {
        TestRun run = testRunRepository.findById(testRunId).orElse(null);
        List<TestResult> results = (testRunId != null) ? testResultRepository.findByTestRunId(testRunId) : testResultRepository.findAll();
        List<HealedLocator> healedList = healedLocatorRepository.findTop20ByOrderByCreatedAtDesc();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLUE);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

            document.add(new Paragraph("AI-Powered Self-Healing Selenium Test Report", titleFont));
            document.add(new Paragraph("Generated at: " + java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), subTitleFont));
            document.add(new Paragraph(" "));

            if (run != null) {
                document.add(new Paragraph("Suite Name: " + run.getSuiteName() + " | Status: " + run.getStatus() +
                        " | Passed: " + run.getPassedTests() + " | Healed: " + run.getHealedTests() + " | Failed: " + run.getFailedTests(), subTitleFont));
                document.add(new Paragraph(" "));
            }

            document.add(new Paragraph("Test Execution Results", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 2, 2, 2, 2});

            String[] headers = {"Test Name", "Category", "Status", "Healing Status", "Duration (ms)"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(Color.DARK_GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            for (TestResult r : results) {
                table.addCell(new Phrase(r.getTestName(), cellFont));
                table.addCell(new Phrase(r.getTestCategory() != null ? r.getTestCategory() : "N/A", cellFont));
                table.addCell(new Phrase(r.getStatus() != null ? r.getStatus().name() : "N/A", cellFont));
                table.addCell(new Phrase(r.getHealingStatus() != null ? r.getHealingStatus().name() : "NONE", cellFont));
                table.addCell(new Phrase(r.getDurationMs() != null ? r.getDurationMs().toString() : "0", cellFont));
            }
            document.add(table);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("AI Healed Locators History", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            document.add(new Paragraph(" "));

            PdfPTable healTable = new PdfPTable(5);
            healTable.setWidthPercentage(100);
            healTable.setWidths(new float[]{2, 3, 3, 2, 2});

            String[] healHeaders = {"Page", "Original Locator", "Healed Locator", "Confidence", "AI Provider"};
            for (String h : healHeaders) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(40, 167, 69));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                healTable.addCell(cell);
            }

            for (HealedLocator h : healedList) {
                healTable.addCell(new Phrase(h.getPageName(), cellFont));
                healTable.addCell(new Phrase(h.getOriginalLocator(), cellFont));
                healTable.addCell(new Phrase(h.getHealedLocator(), cellFont));
                healTable.addCell(new Phrase(String.format("%.2f", h.getConfidenceScore()), cellFont));
                healTable.addCell(new Phrase(h.getAiProvider(), cellFont));
            }
            document.add(healTable);

            document.close();
        } catch (Exception e) {
            log.error("Failed to generate PDF report", e);
        }

        return out.toByteArray();
    }

    public byte[] generateExcelReport(Long testRunId) {
        List<TestResult> results = (testRunId != null) ? testResultRepository.findByTestRunId(testRunId) : testResultRepository.findAll();
        List<HealedLocator> healedList = healedLocatorRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            // Sheet 1: Test Results
            Sheet testSheet = workbook.createSheet("Test Execution Results");
            Row headerRow = testSheet.createRow(0);

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            String[] columns = {"ID", "Test Name", "Category", "Target URL", "Status", "Healing Status", "Duration (ms)", "Error Message"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (TestResult r : results) {
                Row row = testSheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(r.getId() != null ? r.getId() : 0);
                row.createCell(1).setCellValue(r.getTestName() != null ? r.getTestName() : "");
                row.createCell(2).setCellValue(r.getTestCategory() != null ? r.getTestCategory() : "");
                row.createCell(3).setCellValue(r.getTargetUrl() != null ? r.getTargetUrl() : "");
                row.createCell(4).setCellValue(r.getStatus() != null ? r.getStatus().name() : "");
                row.createCell(5).setCellValue(r.getHealingStatus() != null ? r.getHealingStatus().name() : "");
                row.createCell(6).setCellValue(r.getDurationMs() != null ? r.getDurationMs() : 0);
                row.createCell(7).setCellValue(r.getErrorMessage() != null ? r.getErrorMessage() : "");
            }

            // Sheet 2: Healed Locators
            Sheet healSheet = workbook.createSheet("AI Healed Locators");
            Row healHeaderRow = healSheet.createRow(0);
            String[] healCols = {"ID", "Page Name", "Element Action", "Original Locator", "Healed Locator", "Confidence Score", "AI Provider", "Healing Time (ms)"};
            for (int i = 0; i < healCols.length; i++) {
                Cell cell = healHeaderRow.createCell(i);
                cell.setCellValue(healCols[i]);
                cell.setCellStyle(headerStyle);
            }

            int healRowIdx = 1;
            for (HealedLocator h : healedList) {
                Row row = healSheet.createRow(healRowIdx++);
                row.createCell(0).setCellValue(h.getId() != null ? h.getId() : 0);
                row.createCell(1).setCellValue(h.getPageName() != null ? h.getPageName() : "");
                row.createCell(2).setCellValue(h.getElementName() != null ? h.getElementName() : "");
                row.createCell(3).setCellValue(h.getOriginalLocator() != null ? h.getOriginalLocator() : "");
                row.createCell(4).setCellValue(h.getHealedLocator() != null ? h.getHealedLocator() : "");
                row.createCell(5).setCellValue(h.getConfidenceScore() != null ? h.getConfidenceScore() : 0.0);
                row.createCell(6).setCellValue(h.getAiProvider() != null ? h.getAiProvider() : "");
                row.createCell(7).setCellValue(h.getHealingDurationMs() != null ? h.getHealingDurationMs() : 0);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate Excel report", e);
            return new byte[0];
        }
    }
}
