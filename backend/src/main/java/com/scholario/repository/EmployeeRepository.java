package com.scholario.repository;

import com.scholario.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findBySchoolIdOrderByFullNameAsc(Long schoolId);
    Optional<Employee> findByUserId(Long userId);
    long countBySchoolId(Long schoolId);
}
