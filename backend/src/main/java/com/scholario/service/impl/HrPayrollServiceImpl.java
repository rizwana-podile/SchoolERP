package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.PayrollProcessRequest;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.HrPayrollService;
import com.scholario.util.PdfReportUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class HrPayrollServiceImpl implements HrPayrollService {

    private final EmployeeRepository empRepo;
    private final EmployeeAttendanceRepository empAttRepo;
    private final LeaveRequestRepository leaveRepo;
    private final SalaryStructureRepository ssRepo;
    private final PayrollRepository payrollRepo;
    private final PayslipRepository payslipRepo;
    private final SchoolRepository schoolRepo;
    private final TenantAccessHelper tenant;

    @Override public List<Employee> listEmployees() { return empRepo.findBySchoolIdOrderByFullNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Employee createEmployee(Employee e) { e.setSchoolId(tenant.current().getSchoolId()); return empRepo.save(e); }

    @Override public List<EmployeeAttendance> listEmployeeAttendance(LocalDate date) {
        return empAttRepo.findBySchoolIdAndAttendanceDate(tenant.current().getSchoolId(), date != null ? date : LocalDate.now());
    }

    @Override
    @Transactional
    public EmployeeAttendance markEmployeeAttendance(EmployeeAttendance ea) {
        Long sid = tenant.current().getSchoolId();
        EmployeeAttendance rec = empAttRepo.findByEmployeeIdAndAttendanceDate(ea.getEmployeeId(), ea.getAttendanceDate())
                .orElseGet(() -> EmployeeAttendance.builder().schoolId(sid).employeeId(ea.getEmployeeId()).attendanceDate(ea.getAttendanceDate()).build());
        rec.setStatus(ea.getStatus().toUpperCase());
        rec.setRemarks(ea.getRemarks());
        return empAttRepo.save(rec);
    }

    @Override
    public List<LeaveRequest> listLeaves() {
        UserPrincipal p = tenant.current();
        if ("TEACHER".equals(p.getRoleCode())) {
            return empRepo.findByUserId(p.getId()).map(e -> leaveRepo.findByEmployeeIdOrderByCreatedAtDesc(e.getId())).orElse(List.of());
        }
        return leaveRepo.findBySchoolIdOrderByCreatedAtDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public LeaveRequest requestLeave(LeaveRequest lr) {
        UserPrincipal p = tenant.current();
        lr.setSchoolId(p.getSchoolId());
        if (lr.getEmployeeId() == null) {
            lr.setEmployeeId(empRepo.findByUserId(p.getId()).map(Employee::getId)
                    .orElseThrow(() -> AppException.badRequest("Employee profile not linked")));
        }
        lr.setStatus("PENDING");
        return leaveRepo.save(lr);
    }

    @Override
    @Transactional
    public LeaveRequest approveLeave(Long id, String status) {
        LeaveRequest lr = leaveRepo.findById(id).orElseThrow(() -> AppException.notFound("Leave request not found"));
        tenant.assertSchoolMatch(lr.getSchoolId());
        lr.setStatus(status.toUpperCase());
        lr.setApprovedBy(tenant.current().getId());
        return leaveRepo.save(lr);
    }

    @Override public List<SalaryStructure> listSalaryStructures() { return ssRepo.findBySchoolId(tenant.current().getSchoolId()); }
    @Override @Transactional public SalaryStructure upsertSalaryStructure(SalaryStructure ss) {
        Long sid = tenant.current().getSchoolId();
        SalaryStructure existing = ssRepo.findByEmployeeId(ss.getEmployeeId()).orElse(new SalaryStructure());
        existing.setSchoolId(sid);
        existing.setEmployeeId(ss.getEmployeeId());
        existing.setBasicSalary(ss.getBasicSalary());
        existing.setHraAllowance(ss.getHraAllowance());
        existing.setOtherAllowances(ss.getOtherAllowances());
        existing.setPfDeduction(ss.getPfDeduction());
        existing.setTaxDeduction(ss.getTaxDeduction());
        return ssRepo.save(existing);
    }

    @Override
    public List<Payroll> listPayrolls() {
        UserPrincipal p = tenant.current();
        if ("TEACHER".equals(p.getRoleCode())) {
            return empRepo.findByUserId(p.getId()).map(e -> payrollRepo.findByEmployeeIdOrderByPayYearDescPayMonthDesc(e.getId())).orElse(List.of());
        }
        return payrollRepo.findBySchoolIdOrderByPayYearDescPayMonthDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public Payroll processPayroll(PayrollProcessRequest req) {
        Employee emp = empRepo.findById(req.employeeId()).orElseThrow(() -> AppException.notFound("Employee not found"));
        tenant.assertSchoolMatch(emp.getSchoolId());
        if (payrollRepo.findByEmployeeIdAndPayMonthAndPayYear(emp.getId(), req.payMonth(), req.payYear()).isPresent()) {
            throw AppException.conflict("Payroll already processed for " + emp.getFullName() + " for " + req.payMonth() + "/" + req.payYear());
        }
        SalaryStructure ss = ssRepo.findByEmployeeId(emp.getId())
                .orElseThrow(() -> AppException.badRequest("Configure salary structure for employee before processing payroll"));
        int unpaidLeaveDays = leaveRepo.findByEmployeeIdOrderByCreatedAtDesc(emp.getId()).stream()
                .filter(l -> "APPROVED".equals(l.getStatus()) && "UNPAID".equalsIgnoreCase(l.getLeaveType())
                        && l.getStartDate().getMonthValue() == req.payMonth() && l.getStartDate().getYear() == req.payYear())
                .mapToInt(LeaveRequest::getDaysCount).sum();

        BigDecimal allowances = ss.getHraAllowance().add(ss.getOtherAllowances());
        BigDecimal bonus = req.bonus() != null ? req.bonus() : BigDecimal.ZERO;
        BigDecimal deductions = ss.getPfDeduction().add(ss.getTaxDeduction());
        BigDecimal dailyRate = ss.getBasicSalary().divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP);
        BigDecimal leaveDed = dailyRate.multiply(BigDecimal.valueOf(unpaidLeaveDays));
        BigDecimal net = ss.getBasicSalary().add(allowances).add(bonus).subtract(deductions).subtract(leaveDed).max(BigDecimal.ZERO);

        Payroll p = payrollRepo.save(Payroll.builder()
                .schoolId(emp.getSchoolId()).employeeId(emp.getId())
                .payMonth(req.payMonth()).payYear(req.payYear())
                .basicSalary(ss.getBasicSalary()).allowances(allowances).bonus(bonus)
                .deductions(deductions).leaveDeductions(leaveDed).netSalary(net)
                .status("PROCESSED").build());
        payslipRepo.save(Payslip.builder().payrollId(p.getId())
                .payslipNumber("PSL-" + req.payYear() + req.payMonth() + "-" + emp.getId()).build());
        tenant.audit(emp.getSchoolId(), "PROCESS_PAYROLL", "Payroll", p.getId(), "Processed salary for " + emp.getEmployeeCode());
        return p;
    }

    @Override
    @Transactional
    public Payroll approvePayroll(Long id) {
        Payroll p = payrollRepo.findById(id).orElseThrow(() -> AppException.notFound("Payroll not found"));
        tenant.assertSchoolMatch(p.getSchoolId());
        p.setStatus("PAID");
        p.setApprovedBy(tenant.current().getId());
        p.setPaidAt(Instant.now());
        return payrollRepo.save(p);
    }

    @Override
    public byte[] payslipPdf(Long payrollId) {
        Payroll p = payrollRepo.findById(payrollId).orElseThrow(() -> AppException.notFound("Payroll not found"));
        tenant.assertSchoolMatch(p.getSchoolId());
        Employee emp = empRepo.findById(p.getEmployeeId()).orElseThrow();
        UserPrincipal up = tenant.current();
        if ("TEACHER".equals(up.getRoleCode()) && !Objects.equals(emp.getUserId(), up.getId())) {
            throw AppException.forbidden("Employees may only download their own payslips");
        }
        Payslip slip = payslipRepo.findByPayrollId(payrollId)
                .orElseGet(() -> payslipRepo.save(Payslip.builder().payrollId(payrollId)
                        .payslipNumber("PSL-" + p.getPayYear() + p.getPayMonth() + "-" + emp.getId()).build()));
        School school = schoolRepo.findById(p.getSchoolId()).orElse(null);
        return PdfReportUtil.generatePayslip(school, emp, p, slip);
    }
}
