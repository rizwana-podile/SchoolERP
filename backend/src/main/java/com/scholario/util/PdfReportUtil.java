package com.scholario.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.scholario.entity.*;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

public final class PdfReportUtil {
    private PdfReportUtil() {}

    private static final Color BRAND_BLUE = new Color(15, 35, 84);
    private static final Color SOFT_BLUE = new Color(240, 246, 255);
    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BRAND_BLUE);
    private static final Font SUB_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
    private static final Font HEAD_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
    private static final Font BOLD_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);

    private static void addHeader(Document doc, School school, String title, String subtitle) throws DocumentException {
        Paragraph p = new Paragraph((school != null ? school.getName() : "SCHOLARIO ERP") + " — " + title, TITLE_FONT);
        p.setSpacingAfter(4);
        doc.add(p);
        String meta = (school != null ? (school.getAddress() + ", " + school.getCity() + " | Board: " + school.getAffiliationBoard()) : "Enterprise School ERP");
        Paragraph s = new Paragraph(meta + (subtitle != null ? "\n" + subtitle : ""), SUB_FONT);
        s.setSpacingAfter(12);
        doc.add(s);
    }

    private static void addCell(PdfPTable t, String text, boolean header) {
        PdfPCell c = new PdfPCell(new Phrase(text != null ? text : "-", header ? HEAD_FONT : BODY_FONT));
        c.setPadding(6);
        if (header) {
            c.setBackgroundColor(BRAND_BLUE);
        } else {
            c.setBackgroundColor(Color.WHITE);
        }
        t.addCell(c);
    }

    public static byte[] generateReportCard(School school, Examination exam, Student student,
                                            ClassRoom cls, com.scholario.entity.Section sec, ReportCard rc,
                                            List<Marks> marksList, Map<Long, Subject> subjectMap) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();
            addHeader(doc, school, "ACADEMIC REPORT CARD", exam.getName() + " (" + exam.getCategory() + ")");

            PdfPTable info = new PdfPTable(2);
            info.setWidthPercentage(100);
            info.setSpacingAfter(12);
            info.addCell(new Phrase("Student: " + student.getFullName(), BOLD_FONT));
            info.addCell(new Phrase("Admission No: " + student.getAdmissionNumber(), BODY_FONT));
            info.addCell(new Phrase("Class / Section: " + (cls != null ? cls.getName() : "") + " - " + (sec != null ? sec.getName() : ""), BODY_FONT));
            info.addCell(new Phrase("Roll No: " + (student.getRollNumber() != null ? student.getRollNumber() : "-"), BODY_FONT));
            doc.add(info);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3f, 1.2f, 1.2f, 1.2f, 1.4f});
            addCell(table, "Subject", true);
            addCell(table, "Max Marks", true);
            addCell(table, "Obtained", true);
            addCell(table, "Grade", true);
            addCell(table, "Status", true);
            for (Marks m : marksList) {
                Subject sub = subjectMap.get(m.getSubjectId());
                addCell(table, sub != null ? sub.getName() : ("Subject #" + m.getSubjectId()), false);
                addCell(table, String.valueOf(m.getMaxMarks()), false);
                addCell(table, String.format("%.1f", m.getObtainedMarks()), false);
                addCell(table, m.getGradeLetter(), false);
                addCell(table, m.isPassed() ? "PASS" : "FAIL", false);
            }
            doc.add(table);

            Paragraph summary = new Paragraph(String.format(
                    "\nTotal: %.1f / %.1f   |   Percentage: %.2f%%   |   Overall Grade: %s   |   Result: %s   |   Rank: %s",
                    rc.getObtainedMarks(), rc.getTotalMarks(), rc.getPercentage(), rc.getOverallGrade(),
                    rc.getResultStatus(), rc.getClassRank() != null ? "#" + rc.getClassRank() : "N/A"), BOLD_FONT);
            doc.add(summary);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("PDF generation error", e);
        }
    }

    public static byte[] generateFeeReceipt(School school, Student student, FeeInvoice invoice, Payment payment, PaymentTransaction tx) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();
            addHeader(doc, school, "OFFICIAL FEE RECEIPT", "Receipt #: " + payment.getReceiptNumber());

            PdfPTable t = new PdfPTable(2);
            t.setWidthPercentage(100);
            addCell(t, "Field", true);
            addCell(t, "Details", true);
            addCell(t, "Student Name", false); addCell(t, student.getFullName() + " (" + student.getAdmissionNumber() + ")", false);
            addCell(t, "Invoice Number", false); addCell(t, invoice.getInvoiceNumber() + " - " + invoice.getTitle(), false);
            addCell(t, "Payment Amount", false); addCell(t, "INR " + payment.getAmount(), false);
            addCell(t, "Payment Method", false); addCell(t, payment.getPaymentMethod(), false);
            addCell(t, "Payment Status", false); addCell(t, payment.getStatus(), false);
            addCell(t, "Gateway Reference", false); addCell(t, tx != null ? tx.getGatewayPaymentId() + " (Verified: " + tx.isSignatureVerified() + ")" : "OFFLINE", false);
            addCell(t, "Remaining Invoice Balance", false); addCell(t, "INR " + invoice.getBalanceAmount(), false);
            doc.add(t);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Receipt PDF error", e);
        }
    }

    public static byte[] generatePayslip(School school, Employee emp, Payroll payroll, Payslip slip) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();
            addHeader(doc, school, "EMPLOYEE SALARY PAYSLIP", "Payslip #: " + slip.getPayslipNumber() + " | Period: " + payroll.getPayMonth() + "/" + payroll.getPayYear());

            PdfPTable t = new PdfPTable(2);
            t.setWidthPercentage(100);
            addCell(t, "Component", true);
            addCell(t, "Amount / Value", true);
            addCell(t, "Employee", false); addCell(t, emp.getFullName() + " (" + emp.getEmployeeCode() + " - " + emp.getDesignation() + ")", false);
            addCell(t, "Basic Salary", false); addCell(t, "INR " + payroll.getBasicSalary(), false);
            addCell(t, "Allowances", false); addCell(t, "INR " + payroll.getAllowances(), false);
            addCell(t, "Bonus", false); addCell(t, "INR " + payroll.getBonus(), false);
            addCell(t, "Statutory Deductions", false); addCell(t, "INR " + payroll.getDeductions(), false);
            addCell(t, "Leave Deductions", false); addCell(t, "INR " + payroll.getLeaveDeductions(), false);
            addCell(t, "Net Payable Salary", false); addCell(t, "INR " + payroll.getNetSalary(), false);
            addCell(t, "Payroll Status", false); addCell(t, payroll.getStatus(), false);
            doc.add(t);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Payslip PDF error", e);
        }
    }

    public static byte[] generateStudentIdCard(School school, Student student, ClassRoom cls, com.scholario.entity.Section sec) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A5.rotate(), 24, 24, 24, 24);
            PdfWriter.getInstance(doc, out);
            doc.open();
            addHeader(doc, school, "STUDENT IDENTITY CARD", "Academic Session Identity Card");
            PdfPTable t = new PdfPTable(2);
            t.setWidthPercentage(100);
            PdfPCell c = new PdfPCell(new Phrase("ID: " + student.getStudentCode() + " | Adm No: " + student.getAdmissionNumber(), HEAD_FONT));
            c.setColspan(2); c.setPadding(8); c.setBackgroundColor(BRAND_BLUE);
            t.addCell(c);
            addCell(t, "Full Name", false); addCell(t, student.getFullName(), false);
            addCell(t, "Class & Section", false); addCell(t, (cls != null ? cls.getName() : "") + " - " + (sec != null ? sec.getName() : ""), false);
            addCell(t, "Date of Birth / Blood", false); addCell(t, student.getDateOfBirth() + " | " + (student.getBloodGroup() != null ? student.getBloodGroup() : "N/A"), false);
            addCell(t, "Emergency Contact", false); addCell(t, student.getEmergencyContact() != null ? student.getEmergencyContact() : student.getPhone(), false);
            doc.add(t);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("ID Card PDF error", e);
        }
    }

    public static byte[] generateCertificate(School school, Student student, Certificate cert) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 48, 48, 48, 48);
            PdfWriter.getInstance(doc, out);
            doc.open();
            addHeader(doc, school, cert.getCertificateType().replace("_", " ") + " CERTIFICATE", "Certificate No: " + cert.getCertificateNumber());
            Paragraph body = new Paragraph(
                    "\nThis is to certify that " + student.getFullName() +
                    " (Admission No: " + student.getAdmissionNumber() + ", Student Code: " + student.getStudentCode() + ")" +
                    " is a bonafide student of " + (school != null ? school.getName() : "this institution") + ".\n\n" +
                    "Date of Birth: " + student.getDateOfBirth() + "\n" +
                    "Purpose: " + (cert.getPurpose() != null ? cert.getPurpose() : "Official Record") + "\n" +
                    "Issued Date: " + cert.getIssuedDate() + "\n\n\n" +
                    "Principal / Authorized Signatory", BODY_FONT);
            body.setLeading(18f);
            doc.add(body);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Certificate PDF error", e);
        }
    }

    public static byte[] generateGenericTablePdf(School school, String title, List<String> headers, List<List<String>> rows) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 28, 28, 28, 28);
            PdfWriter.getInstance(doc, out);
            doc.open();
            addHeader(doc, school, title, "Generated Report (" + rows.size() + " records)");
            PdfPTable t = new PdfPTable(headers.size());
            t.setWidthPercentage(100);
            for (String h : headers) addCell(t, h, true);
            for (List<String> r : rows) {
                for (String val : r) addCell(t, val, false);
            }
            doc.add(t);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Report PDF error", e);
        }
    }
}
