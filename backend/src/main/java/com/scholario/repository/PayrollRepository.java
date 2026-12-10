package com.scholario.repository;

import com.scholario.entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {
    List<Payroll> findBySchoolIdOrderByPayYearDescPayMonthDesc(Long schoolId);
    List<Payroll> findByEmployeeIdOrderByPayYearDescPayMonthDesc(Long employeeId);
    Optional<Payroll> findByEmployeeIdAndPayMonthAndPayYear(Long employeeId, int payMonth, int payYear);
}
