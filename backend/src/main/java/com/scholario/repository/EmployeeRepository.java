package com.scholario.repository;

import com.scholario.entity.Employee;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends SchoolScopedRepository<Employee, Long> {
    List<Employee> findBySchoolIdOrderByFullNameAsc(Long schoolId);
    List<Employee> findBySchoolIdAndStaffTypeOrderByFullNameAsc(Long schoolId, String staffType);
    Optional<Employee> findByUserId(Long userId);
    Optional<Employee> findBySchoolIdAndEmployeeCode(Long schoolId, String employeeCode);
}
