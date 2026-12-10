package com.scholario.util;

import com.scholario.entity.*;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PdfAndExcelExportUtilTest {

    @Test
    void generatesExcelWorkbookAndEscapedCsv() {
        List<String> headers = List.of("Student", "Remarks");
        List<List<String>> rows = List.of(List.of("Aarav, S.", "Said \"Present\""));

        byte[] xlsx = ExcelExportUtil.toExcel("Students", headers, rows);
        assertTrue(xlsx.length > 100);
        assertEquals('P', (char) xlsx[0]);
        assertEquals('K', (char) xlsx[1]);

        String csv = new String(ExcelExportUtil.toCsv(headers, rows), StandardCharsets.UTF_8);
        assertTrue(csv.contains("\"Aarav, S.\""));
        assertTrue(csv.contains("\"Said \"\"Present\"\"\""));
    }

    @Test
    void generatesPdfDocumentsWithValidPdfHeader() {
        School school = School.builder().name("SCHOLARIO Public Academy").address("MG Road").city("Bengaluru").affiliationBoard("CBSE").build();
        Student student = Student.builder()
                .admissionNumber("ADM-2026-001").studentCode("STU-001").fullName("Aarav Sharma")
                .dateOfBirth(LocalDate.of(2011, 5, 10)).bloodGroup("O+").phone("9845012345").build();
        Certificate cert = Certificate.builder()
                .certificateNumber("CERT-01").certificateType("BONAFIDE").purpose("Bank").issuedDate(LocalDate.now()).build();

        byte[] certPdf = PdfReportUtil.generateCertificate(school, student, cert);
        assertTrue(new String(certPdf, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));

        byte[] idPdf = PdfReportUtil.generateStudentIdCard(school, student,
                ClassRoom.builder().name("Grade 10").build(),
                com.scholario.entity.Section.builder().name("A").build());
        assertTrue(new String(idPdf, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));

        byte[] tablePdf = PdfReportUtil.generateGenericTablePdf(school, "Audit Summary",
                List.of("Col A", "Col B"), List.of(List.of("Val 1", "Val 2")));
        assertTrue(new String(tablePdf, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));
    }
}
