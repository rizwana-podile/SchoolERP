package com.scholario.repository;

import com.scholario.entity.Department;
import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends SchoolScopedRepository<Department, Long> {
    List<Department> findBySchoolIdOrderByNameAsc(Long schoolId);
    Optional<Department> findBySchoolIdAndCode(Long schoolId, String code);
}
