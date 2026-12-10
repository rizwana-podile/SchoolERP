package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.DashboardSummary;
import com.scholario.entity.*;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.AnalyticsReportService;
import com.scholario.util.ExcelExportUtil;
import com.scholario.util.PdfReportUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsReportServiceImpl implements AnalyticsReportService {

    private final SchoolRepository schoolRepo;
    private final StudentRepository studentRepo;
    private final TeacherRepository teacherRepo;
    private final ClassRoomRepository classRepo;
    private final AdmissionRepository admRepo;
    private final AttendanceRepository attRepo;
    private final ExaminationRepository examRepo;
    private final FeeInvoiceRepository invoiceRepo;
    private final RefundRepository refundRepo;
    private final SchoolExpenseRepository expenseRepo;
    private final EmployeeRepository empRepo;
    private final LibraryBookRepository bookRepo;
    private final BookIssueRepository bookIssueRepo;
    private final TransportRouteRepository routeRepo;
    private final HostelRoomRepository roomRepo;
    private final InventoryItemRepository invItemRepo;
    private final PayrollRepository payrollRepo;
    private final UserRepository userRepo;
    private final TenantAccessHelper tenant;

    @Override
    public DashboardSummary dashboardSummary(Long schoolId) {
        UserPrincipal p = tenant.current();
        Long sid = tenant.resolveSchoolId(schoolId);
        Map<String, Object> kpis = new LinkedHashMap<>();
        List<Map<String, Object>> chart = new ArrayList<>();
        List<Map<String, Object>> secChart = new ArrayList<>();

        if (p.isSuperAdmin()) {
            List<School> schools = schoolRepo.findByDeletedFalseOrderByIdAsc();
            kpis.put("totalSchools", schools.size());
            kpis.put("activeSchools", schoolRepo.countByDeletedFalseAndStatus("ACTIVE"));
            kpis.put("totalStudents", studentRepo.countByDeletedFalse());
            kpis.put("totalUsers", userRepo.count());
            for (School sc : schools) {
                chart.add(Map.of("name", sc.getCode(), "students", studentRepo.countBySchoolIdAndDeletedFalse(sc.getId()),
                        "teachers", teacherRepo.countBySchoolId(sc.getId())));
            }
        } else {
            long stuCount = studentRepo.countBySchoolIdAndDeletedFalse(sid);
            long teachCount = teacherRepo.countBySchoolId(sid);
            long classCount = classRepo.countBySchoolId(sid);
            long pendingAdm = admRepo.countBySchoolIdAndStatusIn(sid, List.of("ENQUIRY", "SUBMITTED", "DOCS_VERIFIED", "INTERVIEW_SCHEDULED"));
            List<FeeInvoice> invoices = invoiceRepo.findBySchoolIdOrderByCreatedAtDesc(sid);
            BigDecimal collected = invoices.stream().map(FeeInvoice::getPaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal outstanding = invoices.stream().map(FeeInvoice::getBalanceAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            List<Attendance> todayAtt = attRepo.findBySchoolIdAndAttendanceDate(sid, LocalDate.now());
            long presentToday = todayAtt.stream().filter(a -> "PRESENT".equals(a.getStatus())).count();
            long lowStock = invItemRepo.findLowStockItems(sid).size();

            kpis.put("totalStudents", stuCount);
            kpis.put("totalTeachers", teachCount);
            kpis.put("totalClasses", classCount);
            kpis.put("pendingAdmissions", pendingAdm);
            kpis.put("todayPresent", presentToday);
            kpis.put("todayAttendanceTotal", todayAtt.size());
            kpis.put("upcomingExams", examRepo.findBySchoolIdOrderByStartDateDesc(sid).size());
            kpis.put("feeCollected", collected);
            kpis.put("feeOutstanding", outstanding);
            kpis.put("totalEmployees", empRepo.countBySchoolId(sid));
            kpis.put("libraryBooks", bookRepo.findBySchoolIdOrderByTitleAsc(sid).size());
            kpis.put("issuedBooks", bookIssueRepo.findBySchoolIdOrderByIssueDateDesc(sid).stream().filter(b -> !"RETURNED".equals(b.getStatus())).count());
            kpis.put("transportRoutes", routeRepo.findBySchoolIdOrderByRouteCodeAsc(sid).size());
            kpis.put("hostelRooms", roomRepo.findBySchoolIdOrderByRoomNumberAsc(sid).size());
            kpis.put("lowStockItems", lowStock);
            kpis.put("totalExpenses", expenseRepo.findBySchoolIdOrderByExpenseDateDesc(sid).stream().map(SchoolExpense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
            kpis.put("totalRefunds", refundRepo.findBySchoolIdOrderByCreatedAtDesc(sid).stream().map(Refund::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));

            chart.add(Map.of("name", "Collected", "amount", collected));
            chart.add(Map.of("name", "Outstanding", "amount", outstanding));
            for (ClassRoom c : classRepo.findBySchoolIdOrderByNumericLevelAsc(sid)) {
                long count = studentRepo.findBySchoolIdAndDeletedFalseOrderByRollNumberAscFullNameAsc(sid).stream()
                        .filter(s -> Objects.equals(s.getCurrentClassId(), c.getId())).count();
                secChart.add(Map.of("name", c.getName(), "students", count));
            }
        }
        return new DashboardSummary(p.getRoleCode(), kpis, chart, secChart, true);
    }

    @Override
    public byte[] exportReport(String type, String format) {
        Long sid = tenant.current().getSchoolId();
        School school = schoolRepo.findById(sid).orElse(null);
        List<String> headers;
        List<List<String>> rows = new ArrayList<>();
        String title;

        switch (type.toLowerCase()) {
            case "fees" -> {
                title = "FEE COLLECTION & OUTSTANDING REPORT";
                headers = List.of("Invoice #", "Title", "Due Date", "Total", "Paid", "Balance", "Status");
                for (FeeInvoice i : invoiceRepo.findBySchoolIdOrderByCreatedAtDesc(sid)) {
                    rows.add(List.of(i.getInvoiceNumber(), i.getTitle(), String.valueOf(i.getDueDate()),
                            String.valueOf(i.getTotalAmount()), String.valueOf(i.getPaidAmount()),
                            String.valueOf(i.getBalanceAmount()), i.getStatus()));
                }
            }
            case "attendance" -> {
                title = "DAILY ATTENDANCE REPORT";
                headers = List.of("Date", "Student ID", "Class ID", "Section ID", "Status", "Remarks");
                for (Attendance a : attRepo.findBySchoolIdAndAttendanceDate(sid, LocalDate.now())) {
                    rows.add(List.of(String.valueOf(a.getAttendanceDate()), String.valueOf(a.getStudentId()),
                            String.valueOf(a.getClassRoomId()), String.valueOf(a.getSectionId()), a.getStatus(),
                            a.getRemarks() != null ? a.getRemarks() : ""));
                }
            }
            case "payroll" -> {
                title = "PAYROLL REPORT";
                headers = List.of("Employee ID", "Month/Year", "Basic", "Allowances", "Deductions", "Net Salary", "Status");
                for (Payroll p : payrollRepo.findBySchoolIdOrderByPayYearDescPayMonthDesc(sid)) {
                    rows.add(List.of(String.valueOf(p.getEmployeeId()), p.getPayMonth() + "/" + p.getPayYear(),
                            String.valueOf(p.getBasicSalary()), String.valueOf(p.getAllowances()),
                            String.valueOf(p.getDeductions()), String.valueOf(p.getNetSalary()), p.getStatus()));
                }
            }
            case "library" -> {
                title = "LIBRARY CATALOG REPORT";
                headers = List.of("ISBN", "Title", "Author", "Total Copies", "Available", "Status");
                for (LibraryBook b : bookRepo.findBySchoolIdOrderByTitleAsc(sid)) {
                    rows.add(List.of(b.getIsbn(), b.getTitle(), b.getAuthor(), String.valueOf(b.getTotalCopies()),
                            String.valueOf(b.getAvailableCopies()), b.getStatus()));
                }
            }
            case "inventory" -> {
                title = "INVENTORY STOCK REPORT";
                headers = List.of("Item Code", "Name", "Category", "Quantity", "Min Threshold", "Unit Cost");
                for (InventoryItem i : invItemRepo.findBySchoolIdOrderByNameAsc(sid)) {
                    rows.add(List.of(i.getItemCode(), i.getName(), i.getCategory(), String.valueOf(i.getQuantity()),
                            String.valueOf(i.getMinThreshold()), String.valueOf(i.getUnitCost())));
                }
            }
            default -> {
                title = "STUDENT DIRECTORY REPORT";
                headers = List.of("Admission No", "Student Code", "Full Name", "Gender", "DOB", "Status");
                for (Student s : studentRepo.findBySchoolIdAndDeletedFalseOrderByRollNumberAscFullNameAsc(sid)) {
                    rows.add(List.of(s.getAdmissionNumber(), s.getStudentCode(), s.getFullName(),
                            s.getGender(), String.valueOf(s.getDateOfBirth()), s.getStatus()));
                }
            }
        }
        return switch (format.toLowerCase()) {
            case "xlsx", "excel" -> ExcelExportUtil.toExcel(type.toUpperCase(), headers, rows);
            case "csv" -> ExcelExportUtil.toCsv(headers, rows);
            default -> PdfReportUtil.generateGenericTablePdf(school, title, headers, rows);
        };
    }
}
