package com.scholario.service;

import com.scholario.dto.ScholarioDtos.PayrollProcessRequest;
import com.scholario.entity.*;
import java.time.LocalDate;
import java.util.List;

public interface HrPayrollService {
    List<Employee> listEmployees();
    Employee createEmployee(Employee e);
    List<EmployeeAttendance> listEmployeeAttendance(LocalDate date);
    EmployeeAttendance markEmployeeAttendance(EmployeeAttendance ea);
    List<LeaveRequest> listLeaves();
    LeaveRequest requestLeave(LeaveRequest lr);
    LeaveRequest approveLeave(Long id, String status);
    List<SalaryStructure> listSalaryStructures();
    SalaryStructure upsertSalaryStructure(SalaryStructure ss);
    List<Payroll> listPayrolls();
    Payroll processPayroll(PayrollProcessRequest req);
    Payroll approvePayroll(Long id);
    byte[] payslipPdf(Long payrollId);
}
