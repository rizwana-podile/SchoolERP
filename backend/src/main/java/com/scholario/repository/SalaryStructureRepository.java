package com.scholario.repository;

import com.scholario.entity.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, Long> {
    List<SalaryStructure> findBySchoolId(Long schoolId);
    Optional<SalaryStructure> findByEmployeeId(Long employeeId);
}
